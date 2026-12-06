package airtribe.projects.task_manager.service;

import airtribe.projects.task_manager.exception.BadGatewayException;
import airtribe.projects.task_manager.model.Task;
import airtribe.projects.task_manager.model.TaskRequest;
import airtribe.projects.task_manager.parser.LlmClient;

import java.util.ArrayList;
import java.util.List;

public class LlmBreakdownStrategy implements BreakdownStrategy {

    private final LlmClient llmClient;

    public LlmBreakdownStrategy(LlmClient llmClient) {
        this.llmClient = llmClient;
    }

    @Override
    public List<TaskRequest> breakDown(Task task) {
        String prompt = "Break the following task into 3 to 5 small subtasks.\n"
                + "Reply with one subtask per line in exactly this format: title|description\n"
                + "No numbering, no bullets, no extra text.\n"
                + "Task title: " + task.getTitle() + "\n"
                + "Task description: " + task.getDescription();

        String response;
        try {
            response = llmClient.complete(prompt);
        } catch (RuntimeException e) {
            throw new BadGatewayException("LLM call failed: " + e.getMessage());
        }
        if (response == null) {
            throw new BadGatewayException("LLM returned no response");
        }

        List<TaskRequest> subtasks = new ArrayList<>();
        String[] lines = response.split("\n");
        for (String line : lines) {
            if (line.trim().isEmpty()) {
                continue;
            }
            int separator = line.indexOf('|');
            if (separator < 0) {
                throw new BadGatewayException("LLM line is not in title|description format");
            }
            String title = line.substring(0, separator).trim();
            String description = line.substring(separator + 1).trim();
            subtasks.add(new TaskRequest(title, description, "false", null, null));
        }
        if (subtasks.isEmpty()) {
            throw new BadGatewayException("LLM returned no subtasks");
        }
        return subtasks;
    }
}
