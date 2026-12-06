package airtribe.projects.task_manager.app;

import airtribe.projects.task_manager.parser.LlmClient;

// Returns a fixed response and counts calls, so tests run without internet or an API key.
public class FakeLlmClient implements LlmClient {

    private final String response;
    private int callCount = 0;

    public FakeLlmClient(String response) {
        this.response = response;
    }

    @Override
    public String complete(String prompt) {
        callCount++;
        return response;
    }

    public int getCallCount() {
        return callCount;
    }
}
