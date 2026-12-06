package airtribe.projects.task_manager.api;

// Stand-in for the instructor-provided ApiResponse (which was not available).
public class ApiResponse {

    private final int statusCode;
    private final String body;   // already a JSON string

    public ApiResponse(int statusCode, String body) {
        this.statusCode = statusCode;
        this.body = body;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getBody() {
        return body;
    }

    public String toJson() {
        return "{\"status\":" + statusCode + ",\"body\":" + body + "}";
    }
}
