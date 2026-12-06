package airtribe.projects.task_manager.app;

import airtribe.projects.task_manager.api.ApiResponse;
import airtribe.projects.task_manager.api.ErrorResponseFactory;
import airtribe.projects.task_manager.api.TaskApi;
import airtribe.projects.task_manager.event.AuditTrailListener;
import airtribe.projects.task_manager.event.ConsoleLogListener;
import airtribe.projects.task_manager.exception.ApiException;
import airtribe.projects.task_manager.model.Priority;
import airtribe.projects.task_manager.model.Task;
import airtribe.projects.task_manager.model.TaskRequest;
import airtribe.projects.task_manager.parser.LlmClient;
import airtribe.projects.task_manager.parser.LlmTaskParser;
import airtribe.projects.task_manager.parser.ParserFactory;
import airtribe.projects.task_manager.parser.TaskParser;
import airtribe.projects.task_manager.repository.IdempotencyStore;
import airtribe.projects.task_manager.repository.InMemoryTaskRepository;
import airtribe.projects.task_manager.service.BreakdownStrategy;
import airtribe.projects.task_manager.service.LlmBreakdownStrategy;
import airtribe.projects.task_manager.service.RuleBasedBreakdownStrategy;
import airtribe.projects.task_manager.service.SortByDueDate;
import airtribe.projects.task_manager.service.SortByPriority;
import airtribe.projects.task_manager.service.SortByTitle;
import airtribe.projects.task_manager.service.TaskQuery;
import airtribe.projects.task_manager.service.TaskService;

public class Main {

    private static TaskService service;
    private static TaskApi api;

    public static void main(String[] args) {
        System.out.println("Task Manager started");
        demoCrud();
        demoValidation();
        demoAiCreation();
        demoSubtasks();
        demoIdempotency();
        demoQuery();
        demoEvents();
    }

    // Starts every demo from an empty repository with a fresh service and api.
    private static void setUp(TaskParser parser) {
        setUp(parser, new RuleBasedBreakdownStrategy());
    }

    private static void setUp(TaskParser parser, BreakdownStrategy breakdownStrategy) {
        InMemoryTaskRepository repository = InMemoryTaskRepository.getInstance();
        repository.clear();
        IdempotencyStore.getInstance().clear();
        service = new TaskService(repository, parser, breakdownStrategy);
        api = new TaskApi(service);
    }

    private static void printRepository(String label) {
        System.out.println(label + ":");
        for (Task task : InMemoryTaskRepository.getInstance().findAll()) {
            System.out.println("   " + task);
        }
    }

    private static void show(String label, ApiResponse response) {
        System.out.println(label + " -> " + response.toJson());
    }

    private static void title(String text) {
        System.out.println();
        System.out.println("===== " + text + " =====");
    }

    private static void demoCrud() {
        title("Step 2: CRUD");
        setUp(ParserFactory.create(ParserFactory.MODE_RULE, null));

        show("Create task", api.createTask(new TaskRequest("Buy milk", "Two litres", "false", "2026-12-25", "LOW")));
        show("Create task", api.createTask(new TaskRequest("Write report", "Quarterly report", "false", null, "HIGH")));
        show("Get task 1", api.getTask(1));
        show("List all", api.listTasks());
        show("Update task 1", api.updateTask(1, new TaskRequest("Buy oat milk", "Three litres", "false", "2026-12-26", "MEDIUM")));
        show("Complete task 2", api.completeTask(2));
        show("Delete task 1", api.deleteTask(1));
        show("List all", api.listTasks());
        show("Get deleted task 1", api.getTask(1));
    }

    private static void demoValidation() {
        title("Step 3: Validation and errors");
        setUp(ParserFactory.create(ParserFactory.MODE_RULE, null));

        show("Valid request", api.createTask(new TaskRequest("Pay bill", "Electricity", "false", "2024-02-29", "MEDIUM")));
        show("Empty title", api.createTask(new TaskRequest("", "Electricity", "false", null, null)));
        show("Blank title", api.createTask(new TaskRequest("   ", "Electricity", "false", null, null)));
        show("Null description", api.createTask(new TaskRequest("Pay bill", null, "false", null, null)));
        show("Bad completed", api.createTask(new TaskRequest("Pay bill", "Electricity", "maybe", null, null)));
        show("Bad priority", api.createTask(new TaskRequest("Pay bill", "Electricity", "false", null, "URGENT")));
        show("Impossible date", api.createTask(new TaskRequest("Pay bill", "Electricity", "false", "2026-02-30", null)));
        show("Not a leap year", api.createTask(new TaskRequest("Pay bill", "Electricity", "false", "2026-02-29", null)));
        show("Bad date format", api.createTask(new TaskRequest("Pay bill", "Electricity", "false", "25/12/2026", null)));
        show("Many errors", api.createTask(new TaskRequest("", " ", "yes", "2026-13-01", "NOW")));
        show("Unknown id (get)", api.getTask(99));
        show("Unknown id (update)", api.updateTask(99, new TaskRequest("A", "B", "false", null, null)));
        show("Unknown id (complete)", api.completeTask(99));
        show("Unknown id (delete)", api.deleteTask(99));
        show("Tasks saved", api.listTasks());
    }

    private static void demoAiCreation() {
        title("Step 4: AI-native creation");
        String text = "Remind me to pay rent on the 1st of every month.";

        // 1. Rule-based parser: works offline.
        setUp(ParserFactory.create(ParserFactory.MODE_RULE, null));
        show("Rule-based", api.createTaskFromText(text));
        show("Rule-based (tomorrow)", api.createTaskFromText("Call the dentist tomorrow"));

        // 2. Fake LLM client returning a good answer.
        LlmClient good = new FakeLlmClient(
                "{\"title\":\"Pay rent\",\"description\":\"Pay monthly rent\",\"dueDate\":\"2027-01-01\",\"recurrence\":\"MONTHLY\"}");
        setUp(new LlmTaskParser(good));
        show("Fake LLM (valid)", api.createTaskFromText(text));

        // 3. Bad model output: always 502 and nothing is saved.
        String[] badOutputs = {
                "{\"title\":\"\",\"description\":\"x\",\"dueDate\":null,\"recurrence\":null}",
                "{\"title\":\"Pay rent\",\"description\":\"x\",\"dueDate\":\"2026-02-30\",\"recurrence\":null}",
                "{\"title\":42,\"description\":\"x\",\"dueDate\":null,\"recurrence\":null}",
                "Sorry, I cannot help with that"
        };
        String[] labels = {"Empty title", "Invalid date", "Wrong field type", "Malformed output"};
        for (int i = 0; i < badOutputs.length; i++) {
            setUp(new LlmTaskParser(new FaultyLlmClient(badOutputs[i])));
            show("Fake LLM (" + labels[i] + ")", api.createTaskFromText(text));
            System.out.println("   tasks saved: " + service.getAllTasks().size());
        }
        setUp(new LlmTaskParser(new FaultyLlmClient()));
        show("Fake LLM (exception)", api.createTaskFromText(text));
        System.out.println("   tasks saved: " + service.getAllTasks().size());

        // 4. Real LLM mode without an API key: 503 in the standard error format.
        try {
            ParserFactory.create(ParserFactory.MODE_LLM, good, null);
        } catch (ApiException e) {
            show("LLM mode, no API key", ErrorResponseFactory.fromApiException(e));
        }

        // Uses the real LLM_API_KEY environment variable. The instructor's LlmClient is not part of
        // this project, so even with a key set there is no client to call and we get a 503.
        try {
            ParserFactory.create(ParserFactory.MODE_LLM, null);
        } catch (ApiException e) {
            show("LLM mode, env key, no LlmClient", ErrorResponseFactory.fromApiException(e));
        }
    }

    private static void demoSubtasks() {
        title("Step 5: Subtasks and breakdown");
        TaskParser rules = ParserFactory.create(ParserFactory.MODE_RULE, null);
        setUp(rules);

        show("Create parent", api.createTask(new TaskRequest("Plan trip", "Plan the holiday", "false", null, "HIGH")));
        show("Create subtask", api.createSubtask(1, new TaskRequest("Book flights", "Find cheap flights", "false", null, null)));
        show("Subtask of a subtask", api.createSubtask(2, new TaskRequest("Pick seats", "Window seat", "false", null, null)));
        show("Unknown parent", api.createSubtask(99, new TaskRequest("Pick seats", "Window seat", "false", null, null)));
        show("Invalid subtask", api.createSubtask(1, new TaskRequest("", "x", "false", null, null)));
        show("List subtasks of 1", api.listSubtasks(1));
        show("Break down a subtask", api.breakDownTask(2));

        show("Create task to split", api.createTask(new TaskRequest("Buy milk, eggs and bread", "Groceries", "false", null, null)));
        show("Rule-based breakdown of 3", api.breakDownTask(3));

        // LLM strategy with a fake client.
        LlmClient goodClient = new FakeLlmClient("Pack bags|Pack clothes\nBuy tickets|Buy train tickets\nBook hotel|Reserve a room");
        setUp(rules, new LlmBreakdownStrategy(goodClient));
        api.createTask(new TaskRequest("Plan trip", "Plan the holiday", "false", null, null));
        show("LLM breakdown of 1", api.breakDownTask(1));

        // One invalid generated subtask: 502 and none are saved.
        LlmClient oneBad = new FakeLlmClient("Pack bags|Pack clothes\n|Missing title\nBook hotel|Reserve a room");
        setUp(rules, new LlmBreakdownStrategy(oneBad));
        api.createTask(new TaskRequest("Plan trip", "Plan the holiday", "false", null, null));
        show("LLM breakdown with a bad item", api.breakDownTask(1));
        System.out.println("   tasks saved: " + service.getAllTasks().size());

        // Cascading delete.
        setUp(rules);
        api.createTask(new TaskRequest("Plan trip", "Plan the holiday", "false", null, null));
        api.createTask(new TaskRequest("Other task", "Not related", "false", null, null));
        api.createSubtask(1, new TaskRequest("Book flights", "Find flights", "false", null, null));
        api.createSubtask(1, new TaskRequest("Book hotel", "Find hotel", "false", null, null));
        printRepository("Before deleting parent 1");
        show("Delete parent 1", api.deleteTask(1));
        printRepository("After deleting parent 1");
    }

    private static void demoIdempotency() {
        title("Step 6: Idempotency");
        TaskRequest request = new TaskRequest("Pay rent", "Monthly rent", "false", null, null);

        // Manual creation: same key twice -> one task.
        setUp(ParserFactory.create(ParserFactory.MODE_RULE, null));
        show("First call (key k1)", api.createTask(request, "k1"));
        show("Retry (key k1)", api.createTask(request, "k1"));
        printRepository("Repository after two calls with the same key");
        show("Same key, different request", api.createTask(
                new TaskRequest("Different", "Other", "false", null, null), "k1"));

        // Failed request is not stored, so a corrected retry with the same key works.
        show("Invalid request (key k2)", api.createTask(new TaskRequest("", "x", "false", null, null), "k2"));
        show("Corrected retry (key k2)", api.createTask(request, "k2"));

        // AI creation: the fake client is called only once.
        FakeLlmClient fake = new FakeLlmClient(
                "{\"title\":\"Pay rent\",\"description\":\"Pay monthly rent\",\"dueDate\":\"2027-01-01\",\"recurrence\":\"MONTHLY\"}");
        setUp(new LlmTaskParser(fake));
        api.createTaskFromText("Remind me to pay rent on the 1st of every month.", "ai-1");
        api.createTaskFromText("Remind me to pay rent on the 1st of every month.", "ai-1");
        System.out.println("Fake LLM calls: " + fake.getCallCount() + " (expected 1)");
        printRepository("Repository after two AI calls with the same key");

        // Breakdown: repeating does not duplicate subtasks.
        setUp(ParserFactory.create(ParserFactory.MODE_RULE, null));
        api.createTask(new TaskRequest("Buy milk, eggs and bread", "Groceries", "false", null, null));
        api.breakDownTask(1, "bd-1");
        api.breakDownTask(1, "bd-1");
        printRepository("Repository after two breakdowns with the same key");
    }

    private static void demoQuery() {
        title("Step 7: Query");
        setUp(ParserFactory.create(ParserFactory.MODE_RULE, null));
        api.createTask(new TaskRequest("Write report", "Quarterly report for the boss", "false", "2026-12-20", "HIGH"));
        api.createTask(new TaskRequest("Buy milk", "Groceries", "true", "2026-12-10", "LOW"));
        api.createTask(new TaskRequest("Report bug", "Fix login report page", "false", "2026-12-15", "HIGH"));
        api.createTask(new TaskRequest("Call mom", "Weekend call", "false", null, "MEDIUM"));
        api.createTask(new TaskRequest("Book report room", "Meeting room", "false", "2026-12-12", "HIGH"));
        api.createTask(new TaskRequest("Plan party", "Birthday", "false", "2026-12-30", null));

        show("Not completed", api.queryTasks(new TaskQuery.Builder().completed(false).build()));
        show("HIGH priority", api.queryTasks(new TaskQuery.Builder().priority(Priority.HIGH).build()));
        show("Search 'report'", api.queryTasks(new TaskQuery.Builder().search("report").build()));
        show("Sort by title", api.queryTasks(new TaskQuery.Builder().sortBy(new SortByTitle()).build()));
        show("Sort by due date", api.queryTasks(new TaskQuery.Builder().sortBy(new SortByDueDate()).build()));
        show("Sort by priority", api.queryTasks(new TaskQuery.Builder().sortBy(new SortByPriority()).build()));

        // Everything together: not completed + HIGH + search "report", sorted by due date, 2 per page.
        TaskQuery.Builder combined = new TaskQuery.Builder()
                .completed(false)
                .priority(Priority.HIGH)
                .search("report")
                .sortBy(new SortByDueDate())
                .pageSize(2);
        show("Combined, page 1", api.queryTasks(combined.page(1).build()));
        show("Combined, page 2", api.queryTasks(combined.page(2).build()));
        show("Combined, page 3 (beyond last)", api.queryTasks(combined.page(3).build()));
        show("Invalid page 0", api.queryTasks(new TaskQuery.Builder().page(0).pageSize(2).build()));
        show("Invalid pageSize -5", api.queryTasks(new TaskQuery.Builder().page(1).pageSize(-5).build()));
    }

    private static void demoEvents() {
        title("Step 8: Events");
        setUp(ParserFactory.create(ParserFactory.MODE_RULE, null));
        ConsoleLogListener logListener = new ConsoleLogListener();
        AuditTrailListener auditListener = new AuditTrailListener();
        service.addListener(logListener);
        service.addListener(auditListener);

        System.out.println("Both listeners registered:");
        api.createTask(new TaskRequest("Write report", "Quarterly report", "false", null, null));
        api.updateTask(1, new TaskRequest("Write final report", "Quarterly report", "false", null, null));
        api.completeTask(1);
        api.createSubtask(1, new TaskRequest("Proofread", "Check typos", "false", null, null));
        api.deleteTask(1);
        System.out.println("Audit counts: " + auditListener.getCounts());

        service.removeListener(logListener);
        System.out.println("Console listener removed (only the audit trail still receives events):");
        api.createTask(new TaskRequest("Another task", "No log line expected", "false", null, null));
        System.out.println("Audit counts: " + auditListener.getCounts());
    }
}
