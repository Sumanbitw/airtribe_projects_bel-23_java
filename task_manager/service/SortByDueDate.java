package airtribe.projects.task_manager.service;

import airtribe.projects.task_manager.model.Task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// Earliest due date first; tasks without a due date go last.
// YYYY-MM-DD strings sort correctly as plain text.
public class SortByDueDate implements SortStrategy {

    @Override
    public List<Task> sort(List<Task> tasks) {
        List<Task> sorted = new ArrayList<>(tasks);
        Collections.sort(sorted, new Comparator<Task>() {
            @Override
            public int compare(Task a, Task b) {
                if (a.getDueDate() == null && b.getDueDate() == null) {
                    return 0;
                }
                if (a.getDueDate() == null) {
                    return 1;
                }
                if (b.getDueDate() == null) {
                    return -1;
                }
                return a.getDueDate().compareTo(b.getDueDate());
            }
        });
        return sorted;
    }
}
