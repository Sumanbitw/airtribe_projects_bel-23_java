package airtribe.projects.task_manager.parser;

import airtribe.projects.task_manager.model.ParsedTask;

public interface TaskParser {

    // today is formatted YYYY-MM-DD so words like "tomorrow" can be resolved.
    ParsedTask parse(String text, String today);
}
