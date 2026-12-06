package airtribe.projects.task_manager.app;

import airtribe.projects.task_manager.api.ApiResponse;
import airtribe.projects.task_manager.api.ErrorResponseFactory;
import airtribe.projects.task_manager.api.TaskApi;
import airtribe.projects.task_manager.event.AuditTrailListener;
import airtribe.projects.task_manager.event.TaskEventListener;
import airtribe.projects.task_manager.exception.ApiException;
import airtribe.projects.task_manager.exception.ServiceUnavailableException;
import airtribe.projects.task_manager.model.Priority;
import airtribe.projects.task_manager.model.Task;
import airtribe.projects.task_manager.model.TaskRequest;
import airtribe.projects.task_manager.parser.LlmTaskParser;
import airtribe.projects.task_manager.parser.ParserFactory;
import airtribe.projects.task_manager.parser.RuleBasedTaskParser;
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

import java.time.LocalDate;
import java.util.List;

// Plain Java tests: run with `sh run.sh test`. No JUnit, no network, no API key needed.
public class TestRunner {

    private static int passed = 0;
    private static int failed = 0;

    private static TaskService service;
    private static TaskApi api;
    private static InMemoryTaskRepository repository = InMemoryTaskRepository.getInstance();

    private static final String GOOD_TASK_JSON =
            "{\"title\":\"Pay rent\",\"description\":\"Pay monthly rent\",\"dueDate\":\"2027-01-01\",\"recurrence\":\"MONTHLY\"}";
    private static final String GOOD_SUBTASKS = "Pack bags|Pack clothes\nBuy tickets|Buy train tickets\nBook hotel|Reserve a room";

    public static void main(String[] args) {
        runGroup("CRUD", 1);
        runGroup("Validation", 2);
        runGroup("AI creation", 3);
        runGroup("Subtasks and breakdown", 4);
        runGroup("Idempotency", 5);
        runGroup("Queries", 6);
        runGroup("Events", 7);
        runGroup("Edge cases added after review", 8);

        System.out.println();
        System.out.println("===== Test summary =====");
        System.out.println("Total: " + (passed + failed) + ", Passed: " + passed + ", Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runGroup(String name, int group) {
        System.out.println();
        System.out.println("--- " + name + " ---");
        try {
            if (group == 1) {
                testCrud();
            } else if (group == 2) {
                testValidation();
            } else if (group == 3) {
                testAiCreation();
            } else if (group == 4) {
                testSubtasks();
            } else if (group == 5) {
                testIdempotency();
            } else if (group == 6) {
                testQueries();
            } else if (group == 7) {
                testEvents();
            } else {
                testReviewAdditions();
            }
        } catch (Exception e) {
            check(name + " group finished without an unexpected exception (" + e + ")", false);
        }
    }

    // ---------- helpers ----------

    private static void check(String description, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS: " + description);
        } else {
            failed++;
            System.out.println("FAIL: " + description);
        }
    }

    private static void setUp(TaskParser parser, BreakdownStrategy strategy) {
        repository.clear();
        IdempotencyStore.getInstance().clear();
        service = new TaskService(repository, parser, strategy);
        api = new TaskApi(service);
    }

    private static void setUp() {
        setUp(new RuleBasedTaskParser(), new RuleBasedBreakdownStrategy());
    }

    private static TaskRequest request(String title, String description) {
        return new TaskRequest(title, description, "false", null, null);
    }

    private static boolean has(ApiResponse response, String text) {
        return response.getBody().contains(text);
    }

    private static String ids(List<Task> tasks) {
        String result = "";
        for (Task task : tasks) {
            result = result + task.getId() + ",";
        }
        return result;
    }

    private static boolean isValidationError(ApiResponse response, String field) {
        return response.getStatusCode() == 400 && has(response, "\"code\":\"VALIDATION_ERROR\"")
                && has(response, "\"field\":\"" + field + "\"");
    }

    // ---------- CRUD ----------

    private static void testCrud() {
        setUp();
        ApiResponse created = api.createTask(new TaskRequest("Buy milk", "Two litres", "false", "2026-12-25", "LOW"));
        check("create task returns 201", created.getStatusCode() == 201);
        check("created task has id 1 and the given title", has(created, "\"id\":1") && has(created, "\"title\":\"Buy milk\""));

        ApiResponse found = api.getTask(1);
        check("get task returns 200 with the task", found.getStatusCode() == 200 && has(found, "Buy milk"));

        api.createTask(request("Write report", "Report"));
        ApiResponse list = api.listTasks();
        check("list returns both tasks", list.getStatusCode() == 200 && has(list, "Buy milk") && has(list, "Write report"));

        ApiResponse updated = api.updateTask(1, new TaskRequest("Buy oat milk", "Three litres", "false", null, "HIGH"));
        check("update returns 200 with new values", updated.getStatusCode() == 200
                && has(updated, "Buy oat milk") && has(updated, "\"priority\":\"HIGH\""));
        check("update keeps the same id", has(updated, "\"id\":1"));

        ApiResponse completed = api.completeTask(2);
        check("complete returns 200 and completed=true", completed.getStatusCode() == 200 && has(completed, "\"completed\":true"));

        ApiResponse deleted = api.deleteTask(1);
        check("delete returns 200", deleted.getStatusCode() == 200);
        check("deleted task can no longer be found", api.getTask(1).getStatusCode() == 404);

        check("get unknown id returns 404", api.getTask(99).getStatusCode() == 404);
        check("update unknown id returns 404", api.updateTask(99, request("A", "B")).getStatusCode() == 404);
        check("complete unknown id returns 404", api.completeTask(99).getStatusCode() == 404);
        check("delete unknown id returns 404", api.deleteTask(99).getStatusCode() == 404);
        ApiResponse notFound = api.getTask(99);
        check("404 uses the standard error structure", has(notFound, "\"code\":\"NOT_FOUND\"") && has(notFound, "\"details\":[]"));
    }

    // ---------- Validation ----------

    private static void testValidation() {
        setUp();
        check("empty title rejected", isValidationError(api.createTask(request("", "d")), "title"));
        check("blank title rejected", isValidationError(api.createTask(request("   ", "d")), "title"));
        check("empty description rejected", isValidationError(api.createTask(request("t", "")), "description"));
        check("invalid completed value rejected",
                isValidationError(api.createTask(new TaskRequest("t", "d", "yes", null, null)), "completed"));
        check("invalid priority rejected",
                isValidationError(api.createTask(new TaskRequest("t", "d", "false", null, "URGENT")), "priority"));
        check("impossible date 2026-02-30 rejected",
                isValidationError(api.createTask(new TaskRequest("t", "d", "false", "2026-02-30", null)), "dueDate"));
        check("invalid date format rejected",
                isValidationError(api.createTask(new TaskRequest("t", "d", "false", "30-02-2026", null)), "dueDate"));
        check("leap day 2024-02-29 accepted",
                api.createTask(new TaskRequest("t", "d", "false", "2024-02-29", null)).getStatusCode() == 201);
        check("2026-02-29 rejected (not a leap year)",
                isValidationError(api.createTask(new TaskRequest("t", "d", "false", "2026-02-29", null)), "dueDate"));

        ApiResponse many = api.createTask(new TaskRequest("", "", "maybe", "bad", "NOW"));
        check("multiple errors are reported together", many.getStatusCode() == 400
                && has(many, "\"field\":\"title\"") && has(many, "\"field\":\"description\"")
                && has(many, "\"field\":\"completed\"") && has(many, "\"field\":\"dueDate\"")
                && has(many, "\"field\":\"priority\""));
        check("only the one valid task was saved", repository.findAll().size() == 1);
    }

    // ---------- AI creation ----------

    private static void testAiCreation() {
        String text = "Remind me to pay rent on the 1st of every month.";

        FakeLlmClient fake = new FakeLlmClient(GOOD_TASK_JSON);
        setUp(new LlmTaskParser(fake), new RuleBasedBreakdownStrategy());
        ApiResponse good = api.createTaskFromText(text);
        check("valid fake LLM response creates a task (201)", good.getStatusCode() == 201
                && has(good, "\"title\":\"Pay rent\"") && has(good, "\"dueDate\":\"2027-01-01\"") && has(good, "\"recurrence\":\"MONTHLY\""));

        setUp();
        ApiResponse rule = api.createTaskFromText(text);
        check("rule-based creation works without API key", rule.getStatusCode() == 201
                && has(rule, "\"title\":\"Pay rent\"") && has(rule, "\"recurrence\":\"MONTHLY\""));
        String tomorrow = LocalDate.now().plusDays(1).toString();
        check("rule-based 'tomorrow' gives tomorrow's date",
                has(api.createTaskFromText("Call dentist tomorrow"), "\"dueDate\":\"" + tomorrow + "\""));

        setUp(new LlmTaskParser(new FaultyLlmClient("{\"title\":\"\",\"description\":\"d\",\"dueDate\":null,\"recurrence\":null}")),
                new RuleBasedBreakdownStrategy());
        check("empty AI title gives 502", api.createTaskFromText(text).getStatusCode() == 502);
        check("nothing saved after empty AI title", repository.findAll().isEmpty());

        setUp(new LlmTaskParser(new FaultyLlmClient("{\"title\":\"t\",\"description\":\"d\",\"dueDate\":\"2026-02-30\",\"recurrence\":null}")),
                new RuleBasedBreakdownStrategy());
        check("invalid AI date gives 502", api.createTaskFromText(text).getStatusCode() == 502);
        check("nothing saved after invalid AI date", repository.findAll().isEmpty());

        setUp(new LlmTaskParser(new FaultyLlmClient("this is not json at all")), new RuleBasedBreakdownStrategy());
        check("malformed model output gives 502", api.createTaskFromText(text).getStatusCode() == 502);
        check("nothing saved after malformed output", repository.findAll().isEmpty());

        setUp(new LlmTaskParser(new FaultyLlmClient()), new RuleBasedBreakdownStrategy());
        check("model exception gives 502", api.createTaskFromText(text).getStatusCode() == 502);
        check("nothing saved after model exception", repository.findAll().isEmpty());

        try {
            ParserFactory.create(ParserFactory.MODE_LLM, fake, null);
            check("LLM mode without API key throws", false);
        } catch (ApiException e) {
            ApiResponse response = ErrorResponseFactory.fromApiException(e);
            check("LLM mode without API key gives 503 in the standard format", response.getStatusCode() == 503
                    && has(response, "\"code\":\"SERVICE_UNAVAILABLE\""));
        }
        check("RULE mode needs no API key", ParserFactory.create(ParserFactory.MODE_RULE, null, null) instanceof RuleBasedTaskParser);
        check("LLM mode with a key returns LlmTaskParser",
                ParserFactory.create(ParserFactory.MODE_LLM, fake, "some-key") instanceof LlmTaskParser);
    }

    // ---------- Subtasks and breakdown ----------

    private static void testSubtasks() {
        setUp();
        api.createTask(request("Plan trip", "Holiday"));
        ApiResponse sub = api.createSubtask(1, request("Book flights", "Cheap ones"));
        check("create subtask returns 201 with parentId", sub.getStatusCode() == 201 && has(sub, "\"parentId\":1"));
        api.createSubtask(1, request("Book hotel", "Near beach"));
        ApiResponse list = api.listSubtasks(1);
        check("list subtasks returns both", list.getStatusCode() == 200 && has(list, "Book flights") && has(list, "Book hotel"));
        check("unknown parent gives 404", api.createSubtask(99, request("x", "y")).getStatusCode() == 404);
        check("subtask of a subtask gives 400", isValidationError(api.createSubtask(2, request("x", "y")), "parentId"));
        check("breakdown of a subtask gives 400", isValidationError(api.breakDownTask(2), "id"));

        setUp();
        api.createTask(request("Buy milk, eggs and bread", "Groceries"));
        ApiResponse rules = api.breakDownTask(1);
        check("rule-based breakdown creates 3 subtasks", rules.getStatusCode() == 201 && service.listSubtasks(1).size() == 3);

        setUp(new RuleBasedTaskParser(), new LlmBreakdownStrategy(new FakeLlmClient(GOOD_SUBTASKS)));
        api.createTask(request("Plan trip", "Holiday"));
        ApiResponse llm = api.breakDownTask(1);
        check("LLM breakdown creates 3 subtasks", llm.getStatusCode() == 201 && service.listSubtasks(1).size() == 3);

        setUp(new RuleBasedTaskParser(), new LlmBreakdownStrategy(new FakeLlmClient("Pack bags|Pack clothes\n|No title\nBook hotel|Room")));
        api.createTask(request("Plan trip", "Holiday"));
        check("invalid generated subtask gives 502", api.breakDownTask(1).getStatusCode() == 502);
        check("no subtasks saved when one is invalid", repository.findAll().size() == 1);

        setUp();
        api.createTask(request("Parent", "p"));
        api.createTask(request("Other", "o"));
        api.createSubtask(1, request("Child A", "a"));
        api.createSubtask(1, request("Child B", "b"));
        api.deleteTask(1);
        check("deleting a parent deletes its subtasks", repository.findAll().size() == 1 && repository.findById(2) != null);
    }

    // ---------- Idempotency ----------

    private static void testIdempotency() {
        setUp();
        TaskRequest rent = request("Pay rent", "Monthly");
        ApiResponse first = api.createTask(rent, "key-1");
        ApiResponse second = api.createTask(rent, "key-1");
        check("same key and same request returns the same response", first.toJson().equals(second.toJson()));
        check("only one task created", repository.findAll().size() == 1);

        ApiResponse conflict = api.createTask(request("Different", "Request"), "key-1");
        check("same key and different request gives 422", conflict.getStatusCode() == 422 && has(conflict, "\"code\":\"CONFLICT\""));

        ApiResponse failed = api.createTask(request("", "x"), "key-2");
        check("invalid request fails with 400", failed.getStatusCode() == 400);
        ApiResponse retried = api.createTask(rent, "key-2");
        check("corrected retry with the same key succeeds", retried.getStatusCode() == 201);

        FakeLlmClient fake = new FakeLlmClient(GOOD_TASK_JSON);
        setUp(new LlmTaskParser(fake), new RuleBasedBreakdownStrategy());
        api.createTaskFromText("Remind me to pay rent", "ai-key");
        api.createTaskFromText("Remind me to pay rent", "ai-key");
        check("repeated AI creation calls the fake client only once", fake.getCallCount() == 1);
        check("repeated AI creation saves one task", repository.findAll().size() == 1);

        setUp();
        api.createTask(request("Buy milk, eggs and bread", "Groceries"));
        api.breakDownTask(1, "bd-key");
        api.breakDownTask(1, "bd-key");
        check("repeated breakdown does not duplicate subtasks", service.listSubtasks(1).size() == 3 && repository.findAll().size() == 4);
    }

    // ---------- Queries ----------

    private static void loadQueryData() {
        setUp();
        api.createTask(new TaskRequest("Write report", "Quarterly numbers", "false", "2026-12-20", "HIGH"));  // 1
        api.createTask(new TaskRequest("Buy milk", "Groceries for report night", "true", "2026-12-10", "LOW"));  // 2
        api.createTask(new TaskRequest("Fix bug", "Login page", "false", "2026-12-15", "HIGH"));  // 3
        api.createTask(new TaskRequest("Call mom", "Weekend", "false", null, "MEDIUM"));  // 4
        api.createTask(new TaskRequest("Plan party", "Birthday", "false", "2026-12-30", null));  // 5
    }

    private static void testQueries() {
        loadQueryData();
        check("filter completed=true", ids(service.queryTasks(new TaskQuery.Builder().completed(true).build())).equals("2,"));
        check("filter priority=HIGH", ids(service.queryTasks(new TaskQuery.Builder().priority(Priority.HIGH).build())).equals("1,3,"));
        check("search in title", ids(service.queryTasks(new TaskQuery.Builder().search("milk").build())).equals("2,"));
        check("search in description", ids(service.queryTasks(new TaskQuery.Builder().search("login").build())).equals("3,"));
        check("sort by title", ids(service.queryTasks(new TaskQuery.Builder().sortBy(new SortByTitle()).build())).equals("2,4,3,5,1,"));
        check("sort by due date (no date last)",
                ids(service.queryTasks(new TaskQuery.Builder().sortBy(new SortByDueDate()).build())).equals("2,3,1,5,4,"));
        check("sort by priority (HIGH first, none last)",
                ids(service.queryTasks(new TaskQuery.Builder().sortBy(new SortByPriority()).build())).equals("1,3,4,2,5,"));
        check("pagination page 1 of size 2", ids(service.queryTasks(new TaskQuery.Builder().page(1).pageSize(2).build())).equals("1,2,"));
        check("pagination page 3 of size 2", ids(service.queryTasks(new TaskQuery.Builder().page(3).pageSize(2).build())).equals("5,"));

        TaskQuery.Builder combined = new TaskQuery.Builder().completed(false).priority(Priority.HIGH)
                .sortBy(new SortByDueDate()).pageSize(1);
        check("combined query page 1", ids(service.queryTasks(combined.page(1).build())).equals("3,"));
        check("combined query page 2", ids(service.queryTasks(combined.page(2).build())).equals("1,"));
        check("page beyond the last page is empty", service.queryTasks(combined.page(3).build()).isEmpty());
    }

    // ---------- Events ----------

    private static void testEvents() {
        setUp();
        AuditTrailListener audit = new AuditTrailListener();
        service.addListener(audit);
        api.createTask(request("Task", "d"));
        check("creation notifies CREATED", audit.getCount(TaskEventListener.CREATED) == 1);
        api.updateTask(1, request("Task v2", "d"));
        check("update notifies UPDATED", audit.getCount(TaskEventListener.UPDATED) == 1);
        api.completeTask(1);
        check("completion notifies COMPLETED", audit.getCount(TaskEventListener.COMPLETED) == 1);
        api.deleteTask(1);
        check("deletion notifies DELETED", audit.getCount(TaskEventListener.DELETED) == 1);

        service.removeListener(audit);
        api.createTask(request("After removal", "d"));
        check("removed listener receives nothing more", audit.getCount(TaskEventListener.CREATED) == 1);
    }

    // ---------- Edge cases added after reviewing the first version of the tests ----------

    private static void testReviewAdditions() {
        // CRUD / model
        setUp();
        api.createTask(request("Original", "d"));
        Task before = repository.findById(1);
        api.updateTask(1, request("Changed", "d"));
        check("update builds a new Task and leaves the old object unchanged",
                before.getTitle().equals("Original") && repository.findById(1).getTitle().equals("Changed"));
        check("invalid update gives 400 and keeps the stored task",
                api.updateTask(1, request("", "d")).getStatusCode() == 400 && repository.findById(1).getTitle().equals("Changed"));
        api.deleteTask(1);
        api.createTask(request("Next", "d"));
        check("ids are not reused after a delete", repository.findAll().get(0).getId() == 2);
        api.createSubtask(2, request("Child", "c"));
        api.updateTask(3, request("Child v2", "c"));
        check("updating a subtask keeps its parentId", repository.findById(3).getParentId() == 2);

        // Validation
        check("null title rejected", isValidationError(api.createTask(new TaskRequest(null, "d", "false", null, null)), "title"));
        check("null completed rejected", isValidationError(api.createTask(new TaskRequest("t", "d", null, null, null)), "completed"));
        check("'TRUE' is not a valid completed value",
                isValidationError(api.createTask(new TaskRequest("t", "d", "TRUE", null, null)), "completed"));
        check("dueDate and priority are optional",
                api.createTask(new TaskRequest("t", "d", "false", null, null)).getStatusCode() == 201);
        check("lower-case priority rejected",
                isValidationError(api.createTask(new TaskRequest("t", "d", "false", null, "high")), "priority"));

        // AI creation
        setUp(new LlmTaskParser(new FaultyLlmClient("{\"title\":42,\"description\":\"d\",\"dueDate\":null}")), new RuleBasedBreakdownStrategy());
        check("wrong field type from the model gives 502", api.createTaskFromText("anything").getStatusCode() == 502);
        check("nothing saved after wrong field type", repository.findAll().isEmpty());
        setUp(new LlmTaskParser(new FakeLlmClient("Sure! Here you go: " + GOOD_TASK_JSON + " Hope it helps")), new RuleBasedBreakdownStrategy());
        check("JSON surrounded by extra text is still read", api.createTaskFromText("anything").getStatusCode() == 201);
        setUp();
        check("blank text gives 400", isValidationError(api.createTaskFromText("   "), "text"));
        check("null text gives 400", isValidationError(api.createTaskFromText(null), "text"));
        try {
            ParserFactory.create(ParserFactory.MODE_LLM, new FakeLlmClient("x"), "   ");
            check("blank API key is rejected", false);
        } catch (ServiceUnavailableException e) {
            check("blank API key is rejected with 503", e.getStatusCode() == 503);
        }
        try {
            ParserFactory.create(ParserFactory.MODE_LLM, null, "some-key");
            check("missing LlmClient is rejected", false);
        } catch (ServiceUnavailableException e) {
            check("API key but no LlmClient is rejected with 503", e.getStatusCode() == 503);
        }
        check("unknown parser mode is rejected", throwsApiException("SOMETHING_ELSE"));

        // Subtasks and breakdown
        setUp();
        check("breakdown of unknown id gives 404", api.breakDownTask(99).getStatusCode() == 404);
        check("list subtasks of unknown parent gives 404", api.listSubtasks(99).getStatusCode() == 404);
        api.createTask(request("Parent", "p"));
        api.createSubtask(1, request("Child", "c"));
        api.deleteTask(2);
        check("deleting a subtask keeps the parent", repository.findById(1) != null && repository.findAll().size() == 1);

        setUp(new RuleBasedTaskParser(), new LlmBreakdownStrategy(new FaultyLlmClient()));
        api.createTask(request("Plan trip", "Holiday"));
        check("LLM exception during breakdown gives 502", api.breakDownTask(1).getStatusCode() == 502);
        check("nothing saved after breakdown exception", repository.findAll().size() == 1);
        setUp(new RuleBasedTaskParser(), new LlmBreakdownStrategy(new FakeLlmClient("Pack bags|Pack clothes\nthis line has no separator")));
        api.createTask(request("Plan trip", "Holiday"));
        check("malformed breakdown line gives 502", api.breakDownTask(1).getStatusCode() == 502);
        check("no subtasks saved after malformed line", repository.findAll().size() == 1);
        setUp(new RuleBasedTaskParser(), new LlmBreakdownStrategy(new FakeLlmClient("   \n  ")));
        api.createTask(request("Plan trip", "Holiday"));
        check("empty breakdown response gives 502", api.breakDownTask(1).getStatusCode() == 502);

        // Idempotency
        setUp();
        api.createTask(request("A", "a"), "shared-key");
        check("a key reused for a different operation gives 422",
                api.breakDownTask(1, "shared-key").getStatusCode() == 422);
        api.createTask(request("B", "b"));
        api.createTask(request("B", "b"));
        check("without a key every call creates a task", repository.findAll().size() == 3);
        api.createTask(request("C", "c"), "");
        api.createTask(request("C", "c"), "  ");
        check("a blank key is treated as no key", repository.findAll().size() == 5);

        FakeLlmClient badClient = new FakeLlmClient("not json");
        setUp(new LlmTaskParser(badClient), new RuleBasedBreakdownStrategy());
        api.createTaskFromText("some text", "fail-key");
        api.createTaskFromText("some text", "fail-key");
        check("a failed AI request is not stored, so the retry calls the model again", badClient.getCallCount() == 2);

        // Queries
        loadQueryData();
        check("filter completed=false", ids(service.queryTasks(new TaskQuery.Builder().completed(false).build())).equals("1,3,4,5,"));
        check("search ignores case", ids(service.queryTasks(new TaskQuery.Builder().search("MILK").build())).equals("2,"));
        check("search with no match is empty", service.queryTasks(new TaskQuery.Builder().search("zzz").build()).isEmpty());
        check("blank search is ignored", service.queryTasks(new TaskQuery.Builder().search("  ").build()).size() == 5);
        check("empty query returns everything", ids(service.queryTasks(new TaskQuery.Builder().build())).equals("1,2,3,4,5,"));
        check("page 0 gives 400", api.queryTasks(new TaskQuery.Builder().page(0).pageSize(2).build()).getStatusCode() == 400);
        check("negative pageSize gives 400", api.queryTasks(new TaskQuery.Builder().page(1).pageSize(-1).build()).getStatusCode() == 400);
        check("page only uses a default page size", ids(service.queryTasks(new TaskQuery.Builder().page(1).build())).equals("1,2,3,4,5,"));
        check("a huge page number is simply empty",
                service.queryTasks(new TaskQuery.Builder().page(Integer.MAX_VALUE).pageSize(Integer.MAX_VALUE).build()).isEmpty());
        check("sorting does not change the stored order", ids(repository.findAll()).equals("1,2,3,4,5,"));

        // Events
        setUp();
        AuditTrailListener audit = new AuditTrailListener();
        AuditTrailListener second = new AuditTrailListener();
        service.addListener(audit);
        service.addListener(second);
        api.createTask(request("", "invalid"));
        api.getTask(99);
        api.deleteTask(99);
        check("failed operations send no events", audit.getCounts().isEmpty());
        api.createTask(request("Parent", "p"));
        check("every registered listener is notified", audit.getCount(TaskEventListener.CREATED) == 1
                && second.getCount(TaskEventListener.CREATED) == 1);
        api.createTask(request("Buy milk, eggs and bread", "g"));
        api.breakDownTask(2);
        check("breakdown sends one CREATED per subtask", audit.getCount(TaskEventListener.CREATED) == 2 + 3);
        api.deleteTask(2);
        check("cascading delete sends DELETED for the parent and each child", audit.getCount(TaskEventListener.DELETED) == 4);
    }

    private static boolean throwsApiException(String mode) {
        try {
            ParserFactory.create(mode, null, "key");
            return false;
        } catch (ApiException e) {
            return e.getStatusCode() == 400;
        }
    }
}
