package edu.course.lab03;

public class EffortPriorityPolicy implements PriorityPolicy {
    @Override
    public int calculatePriority(ProjectTask task) {
        int score = 100 - task.getEffortHours();
        if (score < 0) {
            return 0;
        }
        return score;
    }
}
