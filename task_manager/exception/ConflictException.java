package airtribe.projects.task_manager.exception;

// 422: the request is understood but conflicts with earlier state (e.g. reused idempotency key).
public class ConflictException extends ApiException {

    public ConflictException(String message) {
        super(422, "CONFLICT", message);
    }
}
