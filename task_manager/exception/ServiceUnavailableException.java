package airtribe.projects.task_manager.exception;

// 503: a needed service is not configured or reachable (e.g. missing LLM_API_KEY).
public class ServiceUnavailableException extends ApiException {

    public ServiceUnavailableException(String message) {
        super(503, "SERVICE_UNAVAILABLE", message);
    }
}
