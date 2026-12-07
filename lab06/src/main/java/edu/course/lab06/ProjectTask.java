package edu.course.lab06;

import java.util.Objects;

public final class ProjectTask {
    private final String id;
    private final String title;
    private final String category;
    private final TaskStatus status;
    private final int estimatedHours;

    public ProjectTask(
            String id,
            String title,
            String category,
            TaskStatus status,
            int estimatedHours
    ) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.title = Objects.requireNonNull(title, "title must not be null");
        this.category = Objects.requireNonNull(category, "category must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        if (estimatedHours < 0) {
            throw new IllegalArgumentException("estimatedHours must not be negative");
        }
        this.estimatedHours = estimatedHours;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public int getEstimatedHours() {
        return estimatedHours;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProjectTask)) {
            return false;
        }
        ProjectTask other = (ProjectTask) o;
        return estimatedHours == other.estimatedHours
                && id.equals(other.id)
                && title.equals(other.title)
                && category.equals(other.category)
                && status == other.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, category, status, estimatedHours);
    }
}