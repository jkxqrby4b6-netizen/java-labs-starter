package edu.course.lab06;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TaskAnalyticsTest {

    private List<ProjectTask> sampleTasks() {
        List<ProjectTask> tasks = new ArrayList<>();
        tasks.add(new ProjectTask("T-2", "UI layout", "Frontend", TaskStatus.TODO, 4));
        tasks.add(new ProjectTask("T-1", "Auth API", "Backend", TaskStatus.IN_PROGRESS, 6));
        tasks.add(new ProjectTask("T-3", "Buttons", "Frontend", TaskStatus.TODO, 2));
        tasks.add(new ProjectTask("T-4", "DB index", "Backend", TaskStatus.DONE, 6));
        return tasks;
    }

    @Test
    void groupByStatusShouldGroupTasksAndPreserveOrder() {
        List<ProjectTask> tasks = sampleTasks();

        Map<TaskStatus, List<ProjectTask>> grouped = TaskAnalytics.groupByStatus(tasks);

        assertEquals(3, grouped.size());
        assertEquals(2, grouped.get(TaskStatus.TODO).size());
        assertEquals("T-2", grouped.get(TaskStatus.TODO).get(0).getId());
        assertEquals("T-3", grouped.get(TaskStatus.TODO).get(1).getId());
        assertEquals(1, grouped.get(TaskStatus.IN_PROGRESS).size());
        assertEquals(1, grouped.get(TaskStatus.DONE).size());
    }

    @Test
    void groupByCategoryShouldGroupTasksByCategory() {
        List<ProjectTask> tasks = sampleTasks();

        Map<String, List<ProjectTask>> grouped = TaskAnalytics.groupByCategory(tasks);

        assertEquals(2, grouped.size());
        assertEquals(2, grouped.get("Frontend").size());
        assertEquals(2, grouped.get("Backend").size());
    }

    @Test
    void uniqueTasksShouldRemoveDuplicatesAndKeepFirstOccurrenceOrder() {
        ProjectTask t1 = new ProjectTask("T-1", "Auth API", "Backend", TaskStatus.IN_PROGRESS, 6);
        ProjectTask t1Duplicate = new ProjectTask("T-1", "Auth API", "Backend", TaskStatus.IN_PROGRESS, 6);
        ProjectTask t2 = new ProjectTask("T-2", "UI layout", "Frontend", TaskStatus.TODO, 4);

        List<ProjectTask> input = new ArrayList<>();
        input.add(t1);
        input.add(t2);
        input.add(t1Duplicate);

        List<ProjectTask> result = TaskAnalytics.uniqueTasks(input);

        assertEquals(2, result.size());
        assertEquals(t1, result.get(0));
        assertEquals(t2, result.get(1));
    }

    @Test
    void sortTasksByHoursThenIdShouldSortWithoutMutatingOriginalList() {
        List<ProjectTask> original = sampleTasks();
        List<ProjectTask> snapshotBefore = new ArrayList<>(original);

        Comparator<ProjectTask> byHoursThenId = new Comparator<ProjectTask>() {
            @Override
            public int compare(ProjectTask a, ProjectTask b) {
                int byHours = Integer.compare(a.getEstimatedHours(), b.getEstimatedHours());
                if (byHours != 0) {
                    return byHours;
                }
                return a.getId().compareTo(b.getId());
            }
        };

        List<ProjectTask> sorted = TaskAnalytics.sortTasks(original, byHoursThenId);

        assertNotSame(original, sorted);
        assertEquals(snapshotBefore, original);
        assertEquals("T-3", sorted.get(0).getId());
        assertEquals("T-2", sorted.get(1).getId());
        assertEquals("T-1", sorted.get(2).getId());
        assertEquals("T-4", sorted.get(3).getId());
    }

    @Test
    void methodsShouldHandleEmptyListAndRejectNulls() {
        List<ProjectTask> empty = new ArrayList<>();
        assertTrue(TaskAnalytics.groupByStatus(empty).isEmpty());
        assertTrue(TaskAnalytics.groupByCategory(empty).isEmpty());
        assertTrue(TaskAnalytics.uniqueTasks(empty).isEmpty());

        Comparator<ProjectTask> byId = new Comparator<ProjectTask>() {
            @Override
            public int compare(ProjectTask a, ProjectTask b) {
                return a.getId().compareTo(b.getId());
            }
        };
        assertTrue(TaskAnalytics.sortTasks(empty, byId).isEmpty());

        assertThrows(NullPointerException.class, () -> TaskAnalytics.groupByStatus(null));
        assertThrows(NullPointerException.class, () -> TaskAnalytics.groupByCategory(null));
        assertThrows(NullPointerException.class, () -> TaskAnalytics.uniqueTasks(null));
        assertThrows(NullPointerException.class, () -> TaskAnalytics.sortTasks(null, byId));
        assertThrows(NullPointerException.class, () -> TaskAnalytics.sortTasks(empty, null));
    }
}