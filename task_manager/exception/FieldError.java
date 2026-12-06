package airtribe.projects.task_manager.exception;

// One entry of the "details" list in an error response.
public class FieldError {

    private final String field;
    private final String issue;

    public FieldError(String field, String issue) {
        this.field = field;
        this.issue = issue;
    }

    public String getField() {
        return field;
    }

    public String getIssue() {
        return issue;
    }
}
