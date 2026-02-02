package com.workflowpro.dto.request;

import com.workflowpro.entity.TaskStatus;
import jakarta.validation.constraints.NotNull;

/**
 * DTO for updating task status.
 */
public class TaskStatusRequest {

    @NotNull(message = "Status is required")
    private TaskStatus status;

    // Constructors
    public TaskStatusRequest() {}

    public TaskStatusRequest(TaskStatus status) {
        this.status = status;
    }

    // Getters and Setters
    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
