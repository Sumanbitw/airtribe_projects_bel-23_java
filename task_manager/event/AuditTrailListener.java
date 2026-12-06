package airtribe.projects.task_manager.event;

import airtribe.projects.task_manager.model.Task;

import java.util.HashMap;
import java.util.Map;

// Counts how many events of each type have happened.
public class AuditTrailListener implements TaskEventListener {

    private final Map<String, Integer> counts = new HashMap<>();

    @Override
    public void onEvent(String eventType, Task task) {
        Integer current = counts.get(eventType);
        if (current == null) {
            current = 0;
        }
        counts.put(eventType, current + 1);
    }

    public int getCount(String eventType) {
        Integer count = counts.get(eventType);
        if (count == null) {
            return 0;
        }
        return count;
    }

    public Map<String, Integer> getCounts() {
        return new HashMap<>(counts);
    }
}
