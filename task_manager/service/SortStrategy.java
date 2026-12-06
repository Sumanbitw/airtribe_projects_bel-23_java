package airtribe.projects.task_manager.service;

import airtribe.projects.task_manager.model.Task;

import java.util.List;

public interface SortStrategy {

    // Returns a new sorted list; the input list is not changed.
    List<Task> sort(List<Task> tasks);
}
