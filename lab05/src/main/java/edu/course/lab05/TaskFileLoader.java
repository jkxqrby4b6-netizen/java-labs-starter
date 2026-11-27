package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class TaskFileLoader {

    private static final String EXPECTED_HEADER = "id;title;category;estimatedHours;status";
    private static final int EXPECTED_COLUMNS = 5;

    public LoadResult load(Path path) {
        List<String> lines;
        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataLoadingException("Cannot read file: " + path, e);
        }

        if (lines.isEmpty() || !EXPECTED_HEADER.equals(lines.get(0).trim())) {
            throw new IllegalArgumentException("Invalid or missing header");
        }

        List<ProjectTask> items = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String line = lines.get(i);

            if (line.isBlank()) {
                continue;
            }

            List<String> fields;
            try {
                fields = parseLine(line);
            } catch (IllegalArgumentException e) {
                errors.add(new ValidationError(lineNumber, "line", e.getMessage()));
                continue;
            }

            if (fields.size() != EXPECTED_COLUMNS) {
                errors.add(new ValidationError(
                        lineNumber,
                        "columns",
                        "Expected " + EXPECTED_COLUMNS + " columns, got " + fields.size()
                ));
                continue;
            }

            ProjectTask task = parseTask(fields, lineNumber, errors);
            if (task != null) {
                items.add(task);
            }
        }

        return new LoadResult(items, errors);
    }

    private List<String> parseLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        boolean justClosedQuote = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);

            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                        justClosedQuote = true;
                    }
                } else {
                    current.append(ch);
                }
            } else {
                if (ch == ';') {
                    result.add(current.toString());
                    current.setLength(0);
                    justClosedQuote = false;
                } else if (ch == '"') {
                    if (current.length() > 0 || justClosedQuote) {
                        throw new IllegalArgumentException("Unexpected quote inside unquoted field");
                    }
                    inQuotes = true;
                } else {
                    if (justClosedQuote) {
                        throw new IllegalArgumentException("Unexpected characters after closing quote");
                    }
                    current.append(ch);
                }
            }
        }

        if (inQuotes) {
            throw new IllegalArgumentException("Unclosed quote in line");
        }

        result.add(current.toString());
        return result;
    }

    private ProjectTask parseTask(List<String> fields, int lineNumber, List<ValidationError> errors) {
        String id = fields.get(0).trim();
        String title = fields.get(1).trim();
        String category = fields.get(2).trim();
        String hoursRaw = fields.get(3).trim();
        String statusRaw = fields.get(4).trim();

        if (id.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "id", "id must not be empty"));
            return null;
        }
        if (title.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "title", "title must not be empty"));
            return null;
        }
        if (category.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "category", "category must not be empty"));
            return null;
        }

        int estimatedHours;
        try {
            estimatedHours = Integer.parseInt(hoursRaw);
        } catch (NumberFormatException e) {
            errors.add(new ValidationError(lineNumber, "estimatedHours", "Invalid integer: " + hoursRaw));
            return null;
        }

        if (estimatedHours <= 0) {
            errors.add(new ValidationError(lineNumber, "estimatedHours", "Must be positive: " + estimatedHours));
            return null;
        }

        TaskStatus status;
        try {
            status = TaskStatus.valueOf(statusRaw);
        } catch (IllegalArgumentException e) {
            errors.add(new ValidationError(lineNumber, "status", "Unknown status: " + statusRaw));
            return null;
        }

        try {
            return new ProjectTask(id, title, category, estimatedHours, status);
        } catch (IllegalArgumentException e) {
            errors.add(new ValidationError(lineNumber, "record", e.getMessage()));
            return null;
        }
    }
}