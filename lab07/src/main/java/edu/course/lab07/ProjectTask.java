package edu.course.lab07;
import java.util.Objects;
public class ProjectTask {
    private final TaskStatus status;
    private final String category;
    private final String title;
    private final int effortHours;
    public ProjectTask(TaskStatus status, String category, String title, int effortHours) {
        this.status = status;
        this.category = category;
        this.title = title;
        this.effortHours = effortHours;
    }
    public TaskStatus getStatus() {
        return status;
    }
    public String getCategory() {
        return category;
    }
    public String getTitle() {
        return title;
    }
    public int getEffortHours() {
        return effortHours;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProjectTask other)) {
            return false;
        }
        return effortHours == other.effortHours
                && Objects.equals(status, other.status)
                && Objects.equals(category, other.category)
                && Objects.equals(title, other.title);
    }
    @Override
    public int hashCode() {
        return Objects.hash(status, category, title, effortHours);
    }
}
