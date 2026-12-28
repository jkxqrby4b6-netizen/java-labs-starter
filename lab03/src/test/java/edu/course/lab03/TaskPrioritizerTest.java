package edu.course.lab03;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TaskPrioritizerTest {

    @Test
    void effortPolicyCountsScore() {
        EffortPriorityPolicy policy = new EffortPriorityPolicy();
        ProjectTask task1 = new ProjectTask("Баг", 2, "TODO", 5);
        ProjectTask task2 = new ProjectTask("Большая задача", 30, "TODO", 5);

        assertEquals(98, policy.calculatePriority(task1));
        assertEquals(70, policy.calculatePriority(task2));
    }

    @Test
    void statusPolicyCountsScore() {
        StatusPriorityPolicy policy = new StatusPriorityPolicy();
        ProjectTask task1 = new ProjectTask("Блокер", 10, "BLOCKED", 5);
        ProjectTask task2 = new ProjectTask("В плане", 10, "TODO", 5);

        assertEquals(100, policy.calculatePriority(task1));
        assertEquals(40, policy.calculatePriority(task2));
    }

    @Test
    void deadlinePolicyCountsScore() {
        DeadlinePriorityPolicy policy = new DeadlinePriorityPolicy();
        ProjectTask urgent = new ProjectTask("Срочно", 5, "TODO", 0);
        ProjectTask later = new ProjectTask("Потом", 5, "TODO", 7);

        assertEquals(100, policy.calculatePriority(urgent));
        assertEquals(30, policy.calculatePriority(later));
    }

    @Test
    void prioritizerChangesResultWithNewPolicy() {
        ProjectTask quick = new ProjectTask("Быстрая", 2, "TODO", 8);
        ProjectTask blocked = new ProjectTask("Блокер", 20, "BLOCKED", 1);

        TaskPrioritizer byEffort = new TaskPrioritizer(new EffortPriorityPolicy());
        TaskPrioritizer byStatus = new TaskPrioritizer(new StatusPriorityPolicy());

        assertEquals(quick, byEffort.chooseHigherPriority(quick, blocked));
        assertEquals(blocked, byStatus.chooseHigherPriority(quick, blocked));
    }
}
