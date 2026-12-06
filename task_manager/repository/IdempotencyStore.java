package airtribe.projects.task_manager.repository;

import airtribe.projects.task_manager.api.ApiResponse;

import java.util.HashMap;
import java.util.Map;

// Singleton: one shared place that remembers which keys have already been used.
public class IdempotencyStore {

    private static IdempotencyStore instance;

    private final Map<String, IdempotencyRecord> records = new HashMap<>();

    private IdempotencyStore() {
    }

    public static IdempotencyStore getInstance() {
        if (instance == null) {
            instance = new IdempotencyStore();
        }
        return instance;
    }

    // Returns null if the key has not been used yet.
    public IdempotencyRecord find(String key) {
        return records.get(key);
    }

    public void save(String key, String fingerprint, ApiResponse response) {
        records.put(key, new IdempotencyRecord(fingerprint, response));
    }

    // Used by the demo and the tests to start clean.
    public void clear() {
        records.clear();
    }
}
