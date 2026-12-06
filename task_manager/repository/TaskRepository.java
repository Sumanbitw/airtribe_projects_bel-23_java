package airtribe.projects.task_manager.repository;

import airtribe.projects.task_manager.model.Task;

import java.util.List;

public interface TaskRepository {

    // Saves the task. A task with id 0 is new and gets a fresh id. Returns the stored task.
    Task save(Task task);

    // Returns null when there is no task with this id.
    Task findById(int id);

    List<Task> findAll();

    void delete(int id);
}
