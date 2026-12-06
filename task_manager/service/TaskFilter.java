package airtribe.projects.task_manager.service;

import airtribe.projects.task_manager.model.Task;

public interface TaskFilter {

    boolean matches(Task task);
}
