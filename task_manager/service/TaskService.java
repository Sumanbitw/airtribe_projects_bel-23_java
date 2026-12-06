package airtribe.projects.task_manager.service;

import airtribe.projects.task_manager.event.TaskEventListener;
import airtribe.projects.task_manager.exception.BadGatewayException;
import airtribe.projects.task_manager.exception.FieldError;
import airtribe.projects.task_manager.exception.NotFoundException;
import airtribe.projects.task_manager.exception.ValidationException;
import airtribe.projects.task_manager.model.ParsedTask;
import airtribe.projects.task_manager.model.Priority;
import airtribe.projects.task_manager.model.Task;
import airtribe.projects.task_manager.model.TaskRequest;
import airtribe.projects.task_manager.parser.TaskParser;
import airtribe.projects.task_manager.repository.TaskRepository;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class TaskService {

    private final TaskRepository repository;
    private final TaskParser parser;
    private final BreakdownStrategy breakdownStrategy;
    private final List<TaskEventListener> listeners = new ArrayList<>();

    // Dependencies are injected, so the service only knows interfaces.
    public TaskService(TaskRepository repository, TaskParser parser, BreakdownStrategy breakdownStrategy) {
        this.repository = repository;
        this.parser = parser;
        this.breakdownStrategy = breakdownStrategy;
    }

    public void addListener(TaskEventListener listener) {
        listeners.add(listener);
    }

    public void removeListener(TaskEventListener listener) {
        listeners.remove(listener);
    }

    // Loops over a copy so a listener may remove itself while being notified.
    private void notifyListeners(String eventType, Task task) {
        for (TaskEventListener listener : new ArrayList<>(listeners)) {
            listener.onEvent(eventType, task);
        }
    }

    public Task createTask(TaskRequest request) {
        validate(request);
        Task task = buildTask(request).build();
        Task saved = repository.save(task);
        notifyListeners(TaskEventListener.CREATED, saved);
        return saved;
    }

    // The parser output is NOT trusted: it goes through the same validation as manual input.
    // Any problem means the model gave bad data, so the error is 502 and nothing is saved.
    public Task createTaskFromText(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new ValidationException("text", "must not be empty");
        }

        ParsedTask parsed = parser.parse(text, LocalDate.now().toString());
        if (parsed == null) {
            throw new BadGatewayException("Parser returned no task");
        }

        TaskRequest request = new TaskRequest(
                parsed.getTitle(), parsed.getDescription(), "false", parsed.getDueDate(), null);
        try {
            validate(request);
        } catch (ValidationException e) {
            throw new BadGatewayException("Parsed task is invalid", e.getDetails());
        }

        Task task = buildTask(request).recurrence(parsed.getRecurrence()).build();
        Task saved = repository.save(task);
        notifyListeners(TaskEventListener.CREATED, saved);
        return saved;
    }

    public Task getTask(int id) {
        Task task = repository.findById(id);
        if (task == null) {
            throw new NotFoundException("Task with id " + id + " not found");
        }
        return task;
    }

    public List<Task> getAllTasks() {
        return repository.findAll();
    }

    // Builds a NEW Task with the same id, parent and recurrence, then replaces the old one.
    public Task updateTask(int id, TaskRequest request) {
        Task existing = getTask(id);
        validate(request);
        Task updated = buildTask(request)
                .id(existing.getId())
                .parentId(existing.getParentId())
                .recurrence(existing.getRecurrence())
                .build();
        Task saved = repository.save(updated);
        notifyListeners(TaskEventListener.UPDATED, saved);
        return saved;
    }

    public Task completeTask(int id) {
        Task existing = getTask(id);
        Task completed = new Task.Builder(existing.getTitle(), existing.getDescription(), true)
                .id(existing.getId())
                .dueDate(existing.getDueDate())
                .priority(existing.getPriority())
                .parentId(existing.getParentId())
                .recurrence(existing.getRecurrence())
                .build();
        Task saved = repository.save(completed);
        notifyListeners(TaskEventListener.COMPLETED, saved);
        return saved;
    }

    // Deleting a parent also deletes its subtasks.
    public void deleteTask(int id) {
        Task task = getTask(id);
        for (Task child : listSubtasks(id)) {
            repository.delete(child.getId());
            notifyListeners(TaskEventListener.DELETED, child);
        }
        repository.delete(id);
        notifyListeners(TaskEventListener.DELETED, task);
    }

    public Task createSubtask(int parentId, TaskRequest request) {
        Task parent = getTask(parentId);
        checkCanHaveSubtasks(parent, "parentId", "a subtask cannot have its own subtasks");
        validate(request);
        Task subtask = buildTask(request).parentId(parentId).build();
        Task saved = repository.save(subtask);
        notifyListeners(TaskEventListener.CREATED, saved);
        return saved;
    }

    public List<Task> listSubtasks(int parentId) {
        getTask(parentId);
        List<Task> subtasks = new ArrayList<>();
        for (Task task : repository.findAll()) {
            if (task.getParentId() != null && task.getParentId() == parentId) {
                subtasks.add(task);
            }
        }
        return subtasks;
    }

    // Validates ALL generated subtasks first, so either every subtask is saved or none is.
    public List<Task> breakDownTask(int id) {
        Task task = getTask(id);
        checkCanHaveSubtasks(task, "id", "a subtask cannot be broken down further");

        List<TaskRequest> generated = breakdownStrategy.breakDown(task);
        if (generated == null || generated.isEmpty()) {
            throw new BadGatewayException("No subtasks were generated");
        }
        for (int i = 0; i < generated.size(); i++) {
            try {
                validate(generated.get(i));
            } catch (ValidationException e) {
                throw new BadGatewayException("Generated subtask " + (i + 1) + " is invalid", e.getDetails());
            }
        }

        List<Task> saved = new ArrayList<>();
        for (TaskRequest request : generated) {
            Task subtask = repository.save(buildTask(request).parentId(id).build());
            saved.add(subtask);
            notifyListeners(TaskEventListener.CREATED, subtask);
        }
        return saved;
    }

    // Order: filters -> search -> sort -> pagination.
    public List<Task> queryTasks(TaskQuery query) {
        Integer page = query.getPage();
        Integer pageSize = query.getPageSize();
        if ((page != null && page < 1) || (pageSize != null && pageSize < 1)) {
            throw new ValidationException("page", "page and pageSize must be at least 1");
        }

        List<Task> result = repository.findAll();
        for (TaskFilter filter : query.getFilters()) {
            result = applyFilter(result, filter);
        }
        if (query.getSearchFilter() != null) {
            result = applyFilter(result, query.getSearchFilter());
        }
        if (query.getSortStrategy() != null) {
            result = query.getSortStrategy().sort(result);
        }
        if (page != null || pageSize != null) {
            result = paginate(result, page == null ? 1 : page, pageSize == null ? 10 : pageSize);
        }
        return result;
    }

    private List<Task> applyFilter(List<Task> tasks, TaskFilter filter) {
        List<Task> matching = new ArrayList<>();
        for (Task task : tasks) {
            if (filter.matches(task)) {
                matching.add(task);
            }
        }
        return matching;
    }

    // A page past the end gives an empty list.
    private List<Task> paginate(List<Task> tasks, int page, int pageSize) {
        long start = (long) (page - 1) * pageSize;
        if (start >= tasks.size()) {
            return new ArrayList<>();
        }
        long end = Math.min(start + pageSize, tasks.size());
        return new ArrayList<>(tasks.subList((int) start, (int) end));
    }

    // Only top-level tasks can have subtasks (one level of nesting).
    private void checkCanHaveSubtasks(Task task, String field, String issue) {
        if (task.getParentId() != null) {
            throw new ValidationException(field, issue);
        }
    }

    // Checks every field and reports ALL problems at once.
    private void validate(TaskRequest request) {
        List<FieldError> errors = new ArrayList<>();

        checkNotBlank("title", request.getTitle(), errors);
        checkNotBlank("description", request.getDescription(), errors);

        String completed = request.getCompleted();
        if (!"true".equals(completed) && !"false".equals(completed)) {
            errors.add(new FieldError("completed", "must be \"true\" or \"false\""));
        }

        if (request.getDueDate() != null) {
            checkDueDate(request.getDueDate(), errors);
        }

        if (request.getPriority() != null && !isPriority(request.getPriority())) {
            errors.add(new FieldError("priority", "must be LOW, MEDIUM or HIGH"));
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    private void checkNotBlank(String field, String value, List<FieldError> errors) {
        if (value == null) {
            errors.add(new FieldError(field, "must not be null"));
        } else if (value.isEmpty()) {
            errors.add(new FieldError(field, "must not be empty"));
        } else if (value.trim().isEmpty()) {
            errors.add(new FieldError(field, "must not be blank"));
        }
    }

    private void checkDueDate(String dueDate, List<FieldError> errors) {
        if (!dueDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
            errors.add(new FieldError("dueDate", "must be in YYYY-MM-DD format"));
            return;
        }
        try {
            // LocalDate.parse rejects 2026-02-30 and knows leap years (2024-02-29 is fine, 2026-02-29 is not).
            LocalDate.parse(dueDate);
        } catch (DateTimeParseException e) {
            errors.add(new FieldError("dueDate", "must be a real calendar date"));
        }
    }

    private boolean isPriority(String value) {
        for (Priority priority : Priority.values()) {
            if (priority.name().equals(value)) {
                return true;
            }
        }
        return false;
    }

    // Converts the raw String request into a Task builder. Call validate() first.
    private Task.Builder buildTask(TaskRequest request) {
        Priority priority = null;
        if (request.getPriority() != null) {
            priority = Priority.valueOf(request.getPriority());
        }
        return new Task.Builder(
                request.getTitle(),
                request.getDescription(),
                Boolean.parseBoolean(request.getCompleted()))
                .dueDate(request.getDueDate())
                .priority(priority);
    }
}
