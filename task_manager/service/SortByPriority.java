package airtribe.projects.task_manager.service;

import airtribe.projects.task_manager.model.Priority;
import airtribe.projects.task_manager.model.Task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// HIGH first, then MEDIUM, then LOW; tasks without a priority go last.
public class SortByPriority implements SortStrategy {

    @Override
    public List<Task> sort(List<Task> tasks) {
        List<Task> sorted = new ArrayList<>(tasks);
        Collections.sort(sorted, new Comparator<Task>() {
            @Override
            public int compare(Task a, Task b) {
                return Integer.compare(rank(b.getPriority()), rank(a.getPriority()));
            }
        });
        return sorted;
    }

    // Bigger number = more important. No priority is the lowest.
    private int rank(Priority priority) {
        if (priority == null) {
            return -1;
        }
        return priority.ordinal();
    }
}
