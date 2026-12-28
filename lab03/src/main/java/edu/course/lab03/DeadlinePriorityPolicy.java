package edu.course.lab03;

public class DeadlinePriorityPolicy implements PriorityPolicy {
    @Override
    public int calculatePriority(ProjectTask task) {
        int days = task.getDaysLeft();
        if (days <= 0) {
            return 100;
        }
        int score = 100 - days * 10;
        if (score < 0) {
            return 0;
        }
        return score;
    }
}
