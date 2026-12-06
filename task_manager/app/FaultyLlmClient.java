package airtribe.projects.task_manager.app;

import airtribe.projects.task_manager.parser.LlmClient;

// Simulates a broken model: either returns bad output or throws like a timeout.
public class FaultyLlmClient implements LlmClient {

    private final String badOutput;
    private final boolean shouldThrow;

    // Throws an exception on every call.
    public FaultyLlmClient() {
        this.badOutput = null;
        this.shouldThrow = true;
    }

    // Returns the given (invalid) output on every call.
    public FaultyLlmClient(String badOutput) {
        this.badOutput = badOutput;
        this.shouldThrow = false;
    }

    @Override
    public String complete(String prompt) {
        if (shouldThrow) {
            throw new RuntimeException("model timed out");
        }
        return badOutput;
    }
}
