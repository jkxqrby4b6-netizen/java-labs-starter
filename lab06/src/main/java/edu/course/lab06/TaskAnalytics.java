package edu.course.lab06;
//import java.lang.management.PlatformManagedObject;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
public final class TaskAnalytics {
    private TaskAnalytics() {
    }
    public static Map<TaskStatus, List<ProjectTask>> groupByStatus(List<ProjectTask> tasks) {
        Objects.requireNonNull(tasks, "tasks must not be null");
        Map<TaskStatus, List<ProjectTask>> grouped = new LinkedHashMap<>();
        for (ProjectTask task : tasks) {
            Objects.requireNonNull(task, "task must not be null");
            TaskStatus status = task.getStatus();
            List<ProjectTask> bucket = grouped.get(status);
            if (bucket == null) {
                bucket = new ArrayList<>();
                grouped.put(status, bucket);
            }
            bucket.add(task);
        }
        return grouped;
    }
     public static Map<String, List<ProjectTask>> groupByCategory(List<ProjectTask> tasks) {
        Objects.requireNonNull(tasks, "tasks must not be null");
        Map<String, List<ProjectTask>> grouped = new LinkedHashMap<>();
        for (ProjectTask task : tasks) {
            Objects.requireNonNull(task, "task must not be null");
            String category = task.getCategory();
            List<ProjectTask> bucket = grouped.get(category);
            if (bucket == null) {
                bucket = new ArrayList<>();
                grouped.put(category, bucket);
            }
            bucket.add(task);
        }
        return grouped;
    }
    public static List<ProjectTask> uniqueTasks(List<ProjectTask> tasks) {
        Objects.requireNonNull(tasks, "tasks must not be null");
        Set<ProjectTask> used = new LinkedHashSet<ProjectTask>();
        List<ProjectTask> unique = new ArrayList<>();
        for (ProjectTask task : tasks) {
            if (used.add(task)) {
                unique.add(task);
            }
        }
        return unique;
    }
    public static List<ProjectTask> sortTasks(List<ProjectTask> tasks, Comparator<ProjectTask> comparator) {
        Objects.requireNonNull(tasks, "tasks must not be null");
        Objects.requireNonNull(comparator, "Comparator must not be null");
        List<ProjectTask> sorted = new ArrayList<>();
        for (ProjectTask task : tasks) {
            sorted.add(task);
        }
        sorted.sort(comparator);
        return sorted;
    }
}
        
    