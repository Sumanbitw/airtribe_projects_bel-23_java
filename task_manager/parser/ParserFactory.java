package airtribe.projects.task_manager.parser;

import airtribe.projects.task_manager.exception.ServiceUnavailableException;
import airtribe.projects.task_manager.exception.ValidationException;

// Factory: decides which TaskParser to use, so callers never write "new LlmTaskParser(...)" themselves.
public class ParserFactory {

    public static final String MODE_RULE = "RULE";
    public static final String MODE_LLM = "LLM";

    public static TaskParser create(String mode, LlmClient llmClient) {
        return create(mode, llmClient, System.getenv("LLM_API_KEY"));
    }

    // The apiKey is a parameter here so tests can try "missing key" without touching the environment.
    public static TaskParser create(String mode, LlmClient llmClient, String apiKey) {
        if (MODE_RULE.equals(mode)) {
            return new RuleBasedTaskParser();
        }
        if (MODE_LLM.equals(mode)) {
            if (apiKey == null || apiKey.trim().isEmpty()) {
                throw new ServiceUnavailableException("LLM_API_KEY is not set");
            }
            if (llmClient == null) {
                throw new ServiceUnavailableException("No LlmClient is configured");
            }
            return new LlmTaskParser(llmClient);
        }
        throw new ValidationException("mode", "must be RULE or LLM");
    }
}
