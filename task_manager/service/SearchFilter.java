package airtribe.projects.task_manager.service;

import airtribe.projects.task_manager.model.Task;

// Matches when the text appears in the title or the description (ignoring case).
public class SearchFilter implements TaskFilter {

    private final String text;

    public SearchFilter(String text) {
        this.text = text.toLowerCase();
    }

    @Override
    public boolean matches(Task task) {
        return task.getTitle().toLowerCase().contains(text)
                || task.getDescription().toLowerCase().contains(text);
    }
}
