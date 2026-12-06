package airtribe.projects.task_manager.api;

import airtribe.projects.task_manager.exception.ApiException;
import airtribe.projects.task_manager.exception.FieldError;
import airtribe.projects.task_manager.parser.SimpleJson;

import java.util.List;

// Factory: the one place where an error response is built, so every error has the same shape.
public class ErrorResponseFactory {

    public static ApiResponse fromApiException(ApiException e) {
        return build(e.getStatusCode(), e.getErrorCode(), e.getMessage(), e.getDetails());
    }

    public static ApiResponse internalError() {
        return build(500, "INTERNAL_ERROR", "Unexpected error", null);
    }

    private static ApiResponse build(int status, String code, String message, List<FieldError> details) {
        StringBuilder json = new StringBuilder();
        json.append("{\"error\":{");
        json.append("\"code\":").append(SimpleJson.quote(code)).append(",");
        json.append("\"message\":").append(SimpleJson.quote(message == null ? "" : message)).append(",");
        json.append("\"details\":[");
        if (details != null) {
            for (int i = 0; i < details.size(); i++) {
                if (i > 0) {
                    json.append(",");
                }
                json.append("{\"field\":").append(SimpleJson.quote(details.get(i).getField()));
                json.append(",\"issue\":").append(SimpleJson.quote(details.get(i).getIssue())).append("}");
            }
        }
        json.append("]}}");
        return new ApiResponse(status, json.toString());
    }
}
