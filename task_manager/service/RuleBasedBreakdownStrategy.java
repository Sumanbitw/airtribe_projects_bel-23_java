package airtribe.projects.task_manager.service;

import airtribe.projects.task_manager.model.Task;
import airtribe.projects.task_manager.model.TaskRequest;

import java.util.ArrayList;
import java.util.List;

// Offline strategy: "Buy milk, eggs and bread" -> "Buy milk", "eggs", "bread".
public class RuleBasedBreakdownStrategy implements BreakdownStrategy {

    @Override
    public List<TaskRequest> breakDown(Task task) {
        List<TaskRequest> subtasks = new ArrayList<>();
        String[] parts = task.getTitle().split("(?i),|\\s+and\\s+");
        for (String part : parts) {
            String title = part.trim();
            if (!title.isEmpty()) {
                subtasks.add(new TaskRequest(title, "Part of: " + task.getTitle(), "false", null, null));
            }
        }
        return subtasks;
    }
}
