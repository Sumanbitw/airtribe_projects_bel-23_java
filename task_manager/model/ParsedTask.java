package airtribe.projects.task_manager.model;

// What a parser extracted from free text. Not trusted until it has been validated.
public class ParsedTask {

    private final String title;
    private final String description;
    private final String dueDate;
    private final String recurrence;   // optional, may be null

    public ParsedTask(String title, String description, String dueDate, String recurrence) {
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.recurrence = recurrence;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getDueDate() {
        return dueDate;
    }

    public String getRecurrence() {
        return recurrence;
    }
}
