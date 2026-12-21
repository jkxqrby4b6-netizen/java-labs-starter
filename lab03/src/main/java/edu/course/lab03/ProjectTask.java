package edu.course.lab03;
class ProjectTask {
    
    private String id;
    private String title;
    private TaskStatus status;
    private int estimatedHours;

    public ProjectTask(String taskId, String taskTitle, int estimatedCompletionHours) {
        if((taskId == "") || (taskTitle == "")) {
            throw new IllegalArgumentException("Specify task Identificator and Title");
        }
        else {
            this.id = taskId;
            this.title = taskTitle;
        }
        if(estimatedCompletionHours < 0) {
            throw new IllegalArgumentException("Task completion time cannot be negative");
        }
        if(estimatedCompletionHours == 0) {
            this.estimatedHours = 24;
        }
        else {
            this.estimatedHours = estimatedCompletionHours;
        }
        this.status = TaskStatus.CREATED;
    }
    public String changeStatus(TaskStatus newStatus) {
        this.status = newStatus;
        String message;
        if (this.status != TaskStatus.DONE) {
        message = "Changed task status to: " + newStatus;
        }
        else {
            message = "Task is done!";
        }
        return message;
    }
    public TaskStatus getStatus() {
        return this.status;
    }
    public int getEstHours() {
        return this.estimatedHours;
    }
    public boolean getCompletion() {
        if (this.status == TaskStatus.DONE) {
            return true;
        }
        else {
            return false;
        }
    }
}
