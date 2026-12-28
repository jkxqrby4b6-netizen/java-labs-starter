package edu.course.lab03;

public class TaskPrioritizer {
    private final PriorityPolicy priorityPolicy;

    public TaskPrioritizer(PriorityPolicy priorityPolicy) {
        this.priorityPolicy = priorityPolicy;
    }

    public ProjectTask chooseHigherPriority(ProjectTask first, ProjectTask second) {
        int firstScore = priorityPolicy.calculatePriority(first);
        int secondScore = priorityPolicy.calculatePriority(second);
        if (firstScore >= secondScore) {
            return first;
        }
        return second;
    }
}
