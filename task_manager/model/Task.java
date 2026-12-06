package airtribe.projects.task_manager.model;

// Immutable: to "update" a task we build a new Task (see toBuilder()).
public class Task {

    private final int id;
    private final String title;
    private final String description;
    private final boolean completed;
    private final String dueDate;      // YYYY-MM-DD, null if not set
    private final Priority priority;   // null if not set
    private final Integer parentId;    // null for a top-level task
    private final String recurrence;   // e.g. "MONTHLY", null if not set

    private Task(Builder builder) {
        this.id = builder.id;
        this.title = builder.title;
        this.description = builder.description;
        this.completed = builder.completed;
        this.dueDate = builder.dueDate;
        this.priority = builder.priority;
        this.parentId = builder.parentId;
        this.recurrence = builder.recurrence;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public boolean isCompleted() {
        return completed;
    }

    public String getDueDate() {
        return dueDate;
    }

    public Priority getPriority() {
        return priority;
    }

    public Integer getParentId() {
        return parentId;
    }

    public String getRecurrence() {
        return recurrence;
    }

    // Returns a builder pre-filled with this task's values, so we can change one field.
    public Builder toBuilder() {
        return new Builder(title, description, completed)
                .id(id)
                .dueDate(dueDate)
                .priority(priority)
                .parentId(parentId)
                .recurrence(recurrence);
    }

    @Override
    public String toString() {
        return "Task{id=" + id
                + ", title='" + title + "'"
                + ", completed=" + completed
                + ", dueDate=" + dueDate
                + ", priority=" + priority
                + ", parentId=" + parentId
                + ", recurrence=" + recurrence + "}";
    }

    public static class Builder {
        // required
        private final String title;
        private final String description;
        private final boolean completed;
        // optional (id 0 means "not saved yet")
        private int id = 0;
        private String dueDate = null;
        private Priority priority = null;
        private Integer parentId = null;
        private String recurrence = null;

        public Builder(String title, String description, boolean completed) {
            this.title = title;
            this.description = description;
            this.completed = completed;
        }

        public Builder id(int id) {
            this.id = id;
            return this;
        }

        public Builder dueDate(String dueDate) {
            this.dueDate = dueDate;
            return this;
        }

        public Builder priority(Priority priority) {
            this.priority = priority;
            return this;
        }

        public Builder parentId(Integer parentId) {
            this.parentId = parentId;
            return this;
        }

        public Builder recurrence(String recurrence) {
            this.recurrence = recurrence;
            return this;
        }

        public Task build() {
            return new Task(this);
        }
    }
}
