package airtribe.projects.task_manager.api;

import airtribe.projects.task_manager.exception.ApiException;
import airtribe.projects.task_manager.exception.ConflictException;
import airtribe.projects.task_manager.model.Task;
import airtribe.projects.task_manager.model.TaskRequest;
import airtribe.projects.task_manager.parser.SimpleJson;
import airtribe.projects.task_manager.repository.IdempotencyRecord;
import airtribe.projects.task_manager.repository.IdempotencyStore;
import airtribe.projects.task_manager.service.TaskQuery;
import airtribe.projects.task_manager.service.TaskService;

import java.util.List;

// Stands in for the HTTP layer: every method returns an ApiResponse (status code + JSON body).
public class TaskApi {

    private final TaskService service;
    private final IdempotencyStore idempotencyStore = IdempotencyStore.getInstance();

    public TaskApi(TaskService service) {
        this.service = service;
    }

    public ApiResponse createTask(TaskRequest request) {
        return createTask(request, null);
    }

    public ApiResponse createTask(TaskRequest request, String idempotencyKey) {
        try {
            String fingerprint = "createTask|" + request.getTitle() + "|" + request.getDescription()
                    + "|" + request.getCompleted() + "|" + request.getDueDate() + "|" + request.getPriority();
            ApiResponse stored = findStoredResponse(idempotencyKey, fingerprint);
            if (stored != null) {
                return stored;
            }
            ApiResponse response = new ApiResponse(201, taskToJson(service.createTask(request)));
            rememberResponse(idempotencyKey, fingerprint, response);
            return response;
        } catch (Exception e) {
            return errorResponse(e);
        }
    }

    public ApiResponse createTaskFromText(String text) {
        return createTaskFromText(text, null);
    }

    public ApiResponse createTaskFromText(String text, String idempotencyKey) {
        try {
            String fingerprint = "createTaskFromText|" + text;
            ApiResponse stored = findStoredResponse(idempotencyKey, fingerprint);
            if (stored != null) {
                return stored;
            }
            ApiResponse response = new ApiResponse(201, taskToJson(service.createTaskFromText(text)));
            rememberResponse(idempotencyKey, fingerprint, response);
            return response;
        } catch (Exception e) {
            return errorResponse(e);
        }
    }

    public ApiResponse createSubtask(int parentId, TaskRequest request) {
        try {
            return new ApiResponse(201, taskToJson(service.createSubtask(parentId, request)));
        } catch (Exception e) {
            return errorResponse(e);
        }
    }

    public ApiResponse listSubtasks(int parentId) {
        try {
            return new ApiResponse(200, tasksToJson(service.listSubtasks(parentId)));
        } catch (Exception e) {
            return errorResponse(e);
        }
    }

    public ApiResponse breakDownTask(int id) {
        return breakDownTask(id, null);
    }

    public ApiResponse breakDownTask(int id, String idempotencyKey) {
        try {
            String fingerprint = "breakDownTask|" + id;
            ApiResponse stored = findStoredResponse(idempotencyKey, fingerprint);
            if (stored != null) {
                return stored;
            }
            ApiResponse response = new ApiResponse(201, tasksToJson(service.breakDownTask(id)));
            rememberResponse(idempotencyKey, fingerprint, response);
            return response;
        } catch (Exception e) {
            return errorResponse(e);
        }
    }

    public ApiResponse queryTasks(TaskQuery query) {
        try {
            return new ApiResponse(200, tasksToJson(service.queryTasks(query)));
        } catch (Exception e) {
            return errorResponse(e);
        }
    }

    public ApiResponse getTask(int id) {
        try {
            return new ApiResponse(200, taskToJson(service.getTask(id)));
        } catch (Exception e) {
            return errorResponse(e);
        }
    }

    public ApiResponse listTasks() {
        try {
            return new ApiResponse(200, tasksToJson(service.getAllTasks()));
        } catch (Exception e) {
            return errorResponse(e);
        }
    }

    public ApiResponse updateTask(int id, TaskRequest request) {
        try {
            return new ApiResponse(200, taskToJson(service.updateTask(id, request)));
        } catch (Exception e) {
            return errorResponse(e);
        }
    }

    public ApiResponse completeTask(int id) {
        try {
            return new ApiResponse(200, taskToJson(service.completeTask(id)));
        } catch (Exception e) {
            return errorResponse(e);
        }
    }

    public ApiResponse deleteTask(int id) {
        try {
            service.deleteTask(id);
            return new ApiResponse(200, "{\"message\":\"Task " + id + " deleted\"}");
        } catch (Exception e) {
            return errorResponse(e);
        }
    }

    private boolean hasKey(String idempotencyKey) {
        return idempotencyKey != null && !idempotencyKey.trim().isEmpty();
    }

    // Must run BEFORE the service is called. Returns the saved response for a repeated request,
    // null if the work still has to be done, and throws 422 if the key was used for a different request.
    private ApiResponse findStoredResponse(String idempotencyKey, String fingerprint) {
        if (!hasKey(idempotencyKey)) {
            return null;
        }
        IdempotencyRecord record = idempotencyStore.find(idempotencyKey);
        if (record == null) {
            return null;
        }
        if (!record.getFingerprint().equals(fingerprint)) {
            throw new ConflictException("Idempotency key was already used for a different request");
        }
        return record.getResponse();
    }

    // Only called after success, so failed requests are never stored.
    private void rememberResponse(String idempotencyKey, String fingerprint, ApiResponse response) {
        if (hasKey(idempotencyKey)) {
            idempotencyStore.save(idempotencyKey, fingerprint, response);
        }
    }

    // ApiExceptions keep their own status; anything unexpected becomes a 500.
    private ApiResponse errorResponse(Exception e) {
        if (e instanceof ApiException) {
            return ErrorResponseFactory.fromApiException((ApiException) e);
        }
        return ErrorResponseFactory.internalError();
    }

    private String taskToJson(Task task) {
        StringBuilder json = new StringBuilder();
        json.append("{\"id\":").append(task.getId());
        json.append(",\"title\":").append(SimpleJson.quote(task.getTitle()));
        json.append(",\"description\":").append(SimpleJson.quote(task.getDescription()));
        json.append(",\"completed\":").append(task.isCompleted());
        json.append(",\"dueDate\":").append(SimpleJson.quote(task.getDueDate()));
        json.append(",\"priority\":");
        if (task.getPriority() == null) {
            json.append("null");
        } else {
            json.append(SimpleJson.quote(task.getPriority().name()));
        }
        json.append(",\"parentId\":").append(task.getParentId());
        json.append(",\"recurrence\":").append(SimpleJson.quote(task.getRecurrence()));
        json.append("}");
        return json.toString();
    }

    private String tasksToJson(List<Task> tasks) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < tasks.size(); i++) {
            if (i > 0) {
                json.append(",");
            }
            json.append(taskToJson(tasks.get(i)));
        }
        json.append("]");
        return json.toString();
    }
}
