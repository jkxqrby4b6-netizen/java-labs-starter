package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataAnalyticsTest {

    private final DataAnalytics analytics = new DataAnalytics();

    @Test
    void handlesEmptyList() {
        List<ProjectTask> empty = new ArrayList<>();

        assertEquals(List.of(), analytics.filterByStatus(empty, TaskStatus.OPEN));
        assertEquals(List.of(), analytics.sortedCategories(empty));
        assertEquals(Map.of(), analytics.countForCategory(empty));
        assertEquals(List.of(), analytics.effortThenTitle(empty));
    }

    @Test
    void returnsEmptyOptionalWhenMaxTaskIsMissing() {
        List<ProjectTask> empty = new ArrayList<>();

        Optional<ProjectTask> max = analytics.maxTask(empty);
        assertTrue(max.isEmpty());
    }

    @Test
    void handlesSingleElementList() {
        ProjectTask only = new ProjectTask(TaskStatus.OPEN, " backend ", "Add healthcheck", 4);
        List<ProjectTask> single = new ArrayList<>(List.of(only));

        assertEquals(List.of(only), analytics.filterByStatus(single, TaskStatus.OPEN));
        assertEquals(List.of("BACKEND"), analytics.sortedCategories(single));
        assertEquals(Map.of("BACKEND", 1L), analytics.countForCategory(single));
        assertEquals(Optional.of(only), analytics.maxTask(single));
        assertEquals(List.of(only), analytics.effortThenTitle(single));
    }

    @Test
    void handlesMultipleStatusesAndCategoriesInFixedOrder() {
        ProjectTask t1 = new ProjectTask(TaskStatus.OPEN, "backend", "Auth API", 8);
        ProjectTask t2 = new ProjectTask(TaskStatus.DONE, " Backend ", "DB migration", 12);
        ProjectTask t3 = new ProjectTask(TaskStatus.IN_PROGRESS, "frontend", "Login form", 5);
        ProjectTask t4 = new ProjectTask(TaskStatus.OPEN, "devops", "CI pipeline", 6);
        List<ProjectTask> tasks = new ArrayList<>(List.of(t1, t2, t3, t4));

        assertEquals(List.of(t1, t4), analytics.filterByStatus(tasks, TaskStatus.OPEN));
        assertEquals(List.of("BACKEND", "DEVOPS", "FRONTEND"), analytics.sortedCategories(tasks));
        assertEquals(Map.of("BACKEND", 2L, "DEVOPS", 1L, "FRONTEND", 1L), analytics.countForCategory(tasks));
        assertEquals(Optional.of(t2), analytics.maxTask(tasks));
    }

    @Test
    void sortsByEffortAndBreaksTiesByTitle() {
        ProjectTask t1 = new ProjectTask(TaskStatus.OPEN, "backend", "Zebra endpoint", 5);
        ProjectTask t2 = new ProjectTask(TaskStatus.OPEN, "backend", "Alpha endpoint", 5);
        ProjectTask t3 = new ProjectTask(TaskStatus.DONE, "devops", "Docker build", 2);
        List<ProjectTask> tasks = new ArrayList<>(List.of(t1, t2, t3));

        assertEquals(List.of(t3, t2, t1), analytics.effortThenTitle(tasks));
    }

    @Test
    void keepsInputListUnchangedAfterAllOperations() {
        ProjectTask t1 = new ProjectTask(TaskStatus.OPEN, "frontend", "Search bar", 6);
        ProjectTask t2 = new ProjectTask(TaskStatus.DONE, "backend", "Cache layer", 3);
        List<ProjectTask> tasks = new ArrayList<>(List.of(t1, t2));
        List<ProjectTask> copyBefore = new ArrayList<>(tasks);

        analytics.filterByStatus(tasks, TaskStatus.OPEN);
        analytics.sortedCategories(tasks);
        analytics.countForCategory(tasks);
        analytics.maxTask(tasks);
        analytics.effortThenTitle(tasks);

        assertEquals(copyBefore, tasks);
    }
}
