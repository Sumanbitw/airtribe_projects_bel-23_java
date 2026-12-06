package airtribe.projects.task_manager.service;

import airtribe.projects.task_manager.model.Priority;
import airtribe.projects.task_manager.model.Task;

public class PriorityFilter implements TaskFilter {

    private final Priority priority;

    public PriorityFilter(Priority priority) {
        this.priority = priority;
    }

    @Override
    public boolean matches(Task task) {
        return task.getPriority() == priority;
    }
}
