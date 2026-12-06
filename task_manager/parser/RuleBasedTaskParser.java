package airtribe.projects.task_manager.parser;

import airtribe.projects.task_manager.model.ParsedTask;

import java.time.LocalDate;
import java.util.regex.Pattern;

// Offline parser. Only understands: "tomorrow", "every month" and "1st".
public class RuleBasedTaskParser implements TaskParser {

    @Override
    public ParsedTask parse(String text, String today) {
        LocalDate todayDate = LocalDate.parse(today);
        String lower = text.toLowerCase();

        String dueDate = null;
        if (lower.contains("tomorrow")) {
            dueDate = todayDate.plusDays(1).toString();
        } else if (lower.contains("1st")) {
            // Simple choice: the next 1st after today (the 1st of next month).
            dueDate = todayDate.withDayOfMonth(1).plusMonths(1).toString();
        }

        String recurrence = null;
        if (lower.contains("every month")) {
            recurrence = "MONTHLY";
        }

        // The title is the sentence without the date words and without a leading "remind me to".
        String title = text;
        String[] datePhrases = {"on the 1st of every month", "every month", "tomorrow", "on the 1st"};
        for (String phrase : datePhrases) {
            title = title.replaceAll("(?i)" + Pattern.quote(phrase), "");
        }
        title = title.replaceAll("\\s+", " ").trim();
        title = title.replaceFirst("(?i)^remind me to\\s+", "");
        title = title.replaceAll("[\\s.!,]+$", "");
        if (!title.isEmpty()) {
            title = title.substring(0, 1).toUpperCase() + title.substring(1);
        }

        return new ParsedTask(title, text.trim(), dueDate, recurrence);
    }
}
