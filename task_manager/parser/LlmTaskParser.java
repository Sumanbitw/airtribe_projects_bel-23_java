package airtribe.projects.task_manager.parser;

import airtribe.projects.task_manager.exception.BadGatewayException;
import airtribe.projects.task_manager.model.ParsedTask;

import java.util.Map;

public class LlmTaskParser implements TaskParser {

    private final LlmClient llmClient;

    public LlmTaskParser(LlmClient llmClient) {
        this.llmClient = llmClient;
    }

    @Override
    public ParsedTask parse(String text, String today) {
        String prompt = "You turn a sentence into a task. Today's date is " + today + ".\n"
                + "Return ONLY a JSON object with these keys: "
                + "title, description, dueDate (YYYY-MM-DD or null), recurrence (for example MONTHLY, or null).\n"
                + "Do not add any other text.\n"
                + "Sentence: " + text;

        String response;
        try {
            response = llmClient.complete(prompt);
        } catch (RuntimeException e) {
            throw new BadGatewayException("LLM call failed: " + e.getMessage());
        }
        if (response == null) {
            throw new BadGatewayException("LLM returned no response");
        }

        // Models sometimes wrap JSON in extra text, so keep only what is between the outer braces.
        int start = response.indexOf('{');
        int end = response.lastIndexOf('}');
        if (start < 0 || end < start) {
            throw new BadGatewayException("LLM response is not JSON");
        }

        Map<String, Object> json;
        try {
            json = SimpleJson.parseObject(response.substring(start, end + 1));
        } catch (IllegalArgumentException e) {
            throw new BadGatewayException("LLM response is malformed JSON");
        }

        return new ParsedTask(
                readText(json, "title"),
                readText(json, "description"),
                readText(json, "dueDate"),
                readText(json, "recurrence"));
    }

    // A missing or null value is fine here (validation decides later); a non-String value is a wrong type.
    private String readText(Map<String, Object> json, String key) {
        Object value = json.get(key);
        if (value == null) {
            return null;
        }
        if (!(value instanceof String)) {
            throw new BadGatewayException("LLM field '" + key + "' must be a string");
        }
        return (String) value;
    }
}
