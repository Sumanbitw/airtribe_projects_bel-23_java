package airtribe.projects.task_manager.service;

import airtribe.projects.task_manager.model.Task;
import airtribe.projects.task_manager.model.TaskRequest;

import java.util.List;

public interface BreakdownStrategy {

    // Suggests subtasks for the given task. The results are validated by TaskService before saving.
    List<TaskRequest> breakDown(Task task);
}
