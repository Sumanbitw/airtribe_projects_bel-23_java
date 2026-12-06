package airtribe.projects.task_manager.service;

import airtribe.projects.task_manager.model.Task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// A to Z, ignoring case.
public class SortByTitle implements SortStrategy {

    @Override
    public List<Task> sort(List<Task> tasks) {
        List<Task> sorted = new ArrayList<>(tasks);
        Collections.sort(sorted, new Comparator<Task>() {
            @Override
            public int compare(Task a, Task b) {
                return a.getTitle().compareToIgnoreCase(b.getTitle());
            }
        });
        return sorted;
    }
}
