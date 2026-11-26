package edu.course.lab05;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
public class TaskFileLoader {
    public LoadResult load(Path path) {
        ProjectTask[] tasks = new ProjectTask[0];
        ValidationError[] errors = new ValidationError[0];
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                if (lineNumber == 1 && line.trim().equals("id;title;category;estimatedHours;status")) {
                    continue;
                }
                String[] parts = line.split(";", -1);
                if (parts.length != 5) {
                    errors = appendError(
                            errors,
                            new ValidationError(
                                    lineNumber,
                                    "line",
                                    "Expected 5 columns, got " + parts.length
                            )
                    );
                    continue;
                }
                String id = parts[0].trim();
                if (id.isEmpty()) {
                    errors = appendError(
                            errors,
                            new ValidationError(lineNumber, "id", "id must not be blank")
                    );
                    continue;
                }
                String title = parts[1].trim();
                if (title.isEmpty()) {
                    errors = appendError(
                            errors,
                            new ValidationError(lineNumber, "title", "title must not be blank")
                    );
                    continue;
                }
                String category = parts[2].trim();
                if (category.isEmpty()) {
                    errors = appendError(
                            errors,
                            new ValidationError(lineNumber, "category", "category must not be blank")
                    );
                    continue;
                }
                String hoursRaw = parts[3].trim();
                int estimatedHours;
                try {
                    estimatedHours = Integer.parseInt(hoursRaw);
                } catch (NumberFormatException ex) {
                    errors = appendError(
                            errors,
                            new ValidationError(
                                    lineNumber,
                                    "estimatedHours",
                                    "Invalid integer: " + hoursRaw
                            )
                    );
                    continue;
                }
                if (estimatedHours <= 0) {
                    errors = appendError(
                            errors,
                            new ValidationError(
                                    lineNumber,
                                    "estimatedHours",
                                    "estimatedHours must be positive"
                            )
                    );
                    continue;
                }
                String statusRaw = parts[4].trim();
                TaskStatus status;
                try {
                    status = TaskStatus.valueOf(statusRaw);
                } catch (IllegalArgumentException ex) {
                    errors = appendError(
                            errors,
                            new ValidationError(
                                    lineNumber,
                                    "status",
                                    "Unknown status: " + statusRaw
                            )
                    );
                    continue;
                }
                ProjectTask task = new ProjectTask(id, title, category, estimatedHours, status);
                tasks = appendTask(tasks, task);
            }
        } catch (IOException ex) {
            throw new DataLoadingException("Cannot read file: " + path, ex);
        }

        return new LoadResult(tasks, errors);
    }
    private ProjectTask[] appendTask(ProjectTask[] current, ProjectTask newTask) {
        ProjectTask[] updated = new ProjectTask[current.length + 1];
        for (int i = 0; i < current.length; i++) {
            updated[i] = current[i];
        }
        updated[current.length] = newTask;
        return updated;
    }
    private ValidationError[] appendError(ValidationError[] current, ValidationError newError) {
        ValidationError[] updated = new ValidationError[current.length + 1];
        for (int i = 0; i < current.length; i++) {
            updated[i] = current[i];
        }
        updated[current.length] = newError;
        return updated;
    }
}