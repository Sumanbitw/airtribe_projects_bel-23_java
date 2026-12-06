package airtribe.projects.task_manager.exception;

import java.util.List;

// 502: an upstream component (the LLM) failed or returned unusable output.
public class BadGatewayException extends ApiException {

    public BadGatewayException(String message) {
        super(502, "BAD_GATEWAY", message);
    }

    public BadGatewayException(String message, List<FieldError> details) {
        super(502, "BAD_GATEWAY", message, details);
    }
}
