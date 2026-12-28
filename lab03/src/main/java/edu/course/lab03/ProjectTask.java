package edu.course.lab03;

public class ProjectTask {
    private final String title;
    private final int effortHours;
    private final String status;
    private final int daysLeft;

    public ProjectTask(String title, int effortHours, String status, int daysLeft) {
        this.title = title;
        this.effortHours = effortHours;
        this.status = status;
        this.daysLeft = daysLeft;
    }

    public String getTitle() {
        return title;
    }

    public int getEffortHours() {
        return effortHours;
    }

    public String getStatus() {
        return status;
    }

    public int getDaysLeft() {
        return daysLeft;
    }
}
