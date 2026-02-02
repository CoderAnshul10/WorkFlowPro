package com.workflowpro.dto.response;

/**
 * DTO for task statistics response.
 */
public class TaskStatsResponse {

    private long totalTasks;
    private long todoCount;
    private long inProgressCount;
    private long completedCount;
    private long overdueCount;

    // Constructors
    public TaskStatsResponse() {}

    public TaskStatsResponse(long totalTasks, long todoCount, long inProgressCount, 
                            long completedCount, long overdueCount) {
        this.totalTasks = totalTasks;
        this.todoCount = todoCount;
        this.inProgressCount = inProgressCount;
        this.completedCount = completedCount;
        this.overdueCount = overdueCount;
    }

    // Getters and Setters
    public long getTotalTasks() {
        return totalTasks;
    }

    public void setTotalTasks(long totalTasks) {
        this.totalTasks = totalTasks;
    }

    public long getTodoCount() {
        return todoCount;
    }

    public void setTodoCount(long todoCount) {
        this.todoCount = todoCount;
    }

    public long getInProgressCount() {
        return inProgressCount;
    }

    public void setInProgressCount(long inProgressCount) {
        this.inProgressCount = inProgressCount;
    }

    public long getCompletedCount() {
        return completedCount;
    }

    public void setCompletedCount(long completedCount) {
        this.completedCount = completedCount;
    }

    public long getOverdueCount() {
        return overdueCount;
    }

    public void setOverdueCount(long overdueCount) {
        this.overdueCount = overdueCount;
    }
}
