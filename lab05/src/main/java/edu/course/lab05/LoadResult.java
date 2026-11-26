package edu.course.lab05;
public final class LoadResult {
    private final ProjectTask[] tasks;
    private final ValidationError[] errors;
    public LoadResult(ProjectTask[] tasks, ValidationError[] errors) {
        this.tasks = tasks;
        this.errors = errors;
    }
    public ProjectTask[] getTasks() {
        return tasks;
    }
    public ValidationError[] getErrors() {
        return errors;
    }
}