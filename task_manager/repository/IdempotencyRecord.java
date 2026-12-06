package airtribe.projects.task_manager.repository;

import airtribe.projects.task_manager.api.ApiResponse;

// What we remember for one idempotency key.
public class IdempotencyRecord {

    private final String fingerprint;
    private final ApiResponse response;

    public IdempotencyRecord(String fingerprint, ApiResponse response) {
        this.fingerprint = fingerprint;
        this.response = response;
    }

    public String getFingerprint() {
        return fingerprint;
    }

    public ApiResponse getResponse() {
        return response;
    }
}
