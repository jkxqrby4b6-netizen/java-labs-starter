package edu.course.lab07;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
public class DataAnalytics {
    public List<ProjectTask> filterByStatus(List<ProjectTask> tasks, TaskStatus status) {
        return tasks.stream().filter((ProjectTask t) -> t.getStatus() == status).toList();
    }
     public List<String> sortedCategories(List<ProjectTask> tasks) {
        return tasks.stream().map((ProjectTask t) -> t.getCategory().trim().toUpperCase()).distinct().sorted(Comparator.naturalOrder()).toList();
    }
    public Map<String, Long> countForCategory(List<ProjectTask> tasks) {
        return tasks.stream().collect(Collectors.groupingBy((ProjectTask t) -> t.getCategory().trim().toUpperCase(),Collectors.counting()));   
    }
    public Optional<ProjectTask> maxTask(List<ProjectTask> tasks) {
    return tasks.stream().max(Comparator.comparingInt((ProjectTask t) -> t.getEffortHours()));
    }
    public List<ProjectTask> effortThenTitle(List<ProjectTask> tasks) {
    return tasks.stream().sorted(Comparator.comparingInt((ProjectTask t) -> t.getEffortHours()).thenComparing((ProjectTask t) -> t.getTitle(), Comparator.naturalOrder())).toList();
}
}
