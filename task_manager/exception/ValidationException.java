package airtribe.projects.task_manager.exception;

import java.util.ArrayList;
import java.util.List;

// 400: carries one FieldError per invalid field.
public class ValidationException extends ApiException {

    public ValidationException(List<FieldError> errors) {
        super(400, "VALIDATION_ERROR", "Validation failed", errors);
    }

    public ValidationException(String field, String issue) {
        super(400, "VALIDATION_ERROR", "Validation failed", singleError(field, issue));
    }

    private static List<FieldError> singleError(String field, String issue) {
        List<FieldError> errors = new ArrayList<>();
        errors.add(new FieldError(field, issue));
        return errors;
    }
}
