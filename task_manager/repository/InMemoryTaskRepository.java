package airtribe.projects.task_manager.repository;

import airtribe.projects.task_manager.model.Task;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Singleton: the whole application shares one in-memory store.
public class InMemoryTaskRepository implements TaskRepository {

    private static InMemoryTaskRepository instance;

    // TreeMap keeps tasks ordered by id, so findAll() always has a predictable order.
    private final Map<Integer, Task> tasks = new TreeMap<>();
    private int nextId = 1;

    private InMemoryTaskRepository() {
    }

    public static InMemoryTaskRepository getInstance() {
        if (instance == null) {
            instance = new InMemoryTaskRepository();
        }
        return instance;
    }

    @Override
    public Task save(Task task) {
        Task toStore = task;
        if (task.getId() == 0) {
            toStore = task.toBuilder().id(nextId).build();
            nextId++;
        }
        tasks.put(toStore.getId(), toStore);
        return toStore;
    }

    @Override
    public Task findById(int id) {
        return tasks.get(id);
    }

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(tasks.values());
    }

    @Override
    public void delete(int id) {
        tasks.remove(id);
    }

    // Used by the demo and the tests to start from an empty store.
    public void clear() {
        tasks.clear();
        nextId = 1;
    }
}
