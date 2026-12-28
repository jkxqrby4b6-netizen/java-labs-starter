package edu.course.lab03;

public class StatusPriorityPolicy implements PriorityPolicy {
    @Override
    public int calculatePriority(ProjectTask task) {
        String status = task.getStatus();
        if (status.equals("BLOCKED")) {
            return 100;
        }
        if (status.equals("IN_PROGRESS")) {
            return 70;
        }
        if (status.equals("TODO")) {
            return 40;
        }
        return 0;
    }
}
