package airtribe.projects.task_manager.parser;

// Stand-in for the instructor-provided LlmClient (which was not available).
// Send a prompt, get the model's text back. Implementations may throw a RuntimeException on failure or timeout.
public interface LlmClient {

    String complete(String prompt);
}
