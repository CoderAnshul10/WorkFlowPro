package com.workflowpro.dto.response;

import com.workflowpro.entity.Task;
import com.workflowpro.entity.TaskPriority;
import com.workflowpro.entity.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO for task response.
 */
public class TaskResponse {

    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private TaskPriority priority;
    private LocalDate dueDate;
    private boolean overdue;
    private UserSummary createdBy;
    private UserSummary assignedTo;
    private List<CommentResponse> comments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Inner class for user summary (simplified user info)
    public static class UserSummary {
        private Long id;
        private String fullName;
        private String email;

        public UserSummary() {}

        public UserSummary(Long id, String fullName, String email) {
            this.id = id;
            this.fullName = fullName;
            this.email = email;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }

    // Constructors
    public TaskResponse() {}

    // Factory method to create from Task entity
    public static TaskResponse fromEntity(Task task) {
        TaskResponse response = new TaskResponse();
        response.setId(task.getId());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setStatus(task.getStatus());
        response.setPriority(task.getPriority());
        response.setDueDate(task.getDueDate());
        response.setOverdue(task.isOverdue());
        response.setCreatedAt(task.getCreatedAt());
        response.setUpdatedAt(task.getUpdatedAt());

        if (task.getCreatedBy() != null) {
            response.setCreatedBy(new UserSummary(
                task.getCreatedBy().getId(),
                task.getCreatedBy().getFullName(),
                task.getCreatedBy().getEmail()
            ));
        }

        if (task.getAssignedTo() != null) {
            response.setAssignedTo(new UserSummary(
                task.getAssignedTo().getId(),
                task.getAssignedTo().getFullName(),
                task.getAssignedTo().getEmail()
            ));
        }

        return response;
    }

    // Factory method with comments
    public static TaskResponse fromEntityWithComments(Task task) {
        TaskResponse response = fromEntity(task);
        if (task.getComments() != null) {
            response.setComments(
                task.getComments().stream()
                    .map(CommentResponse::fromEntity)
                    .collect(Collectors.toList())
            );
        }
        return response;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public boolean isOverdue() {
        return overdue;
    }

    public void setOverdue(boolean overdue) {
        this.overdue = overdue;
    }

    public UserSummary getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserSummary createdBy) {
        this.createdBy = createdBy;
    }

    public UserSummary getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(UserSummary assignedTo) {
        this.assignedTo = assignedTo;
    }

    public List<CommentResponse> getComments() {
        return comments;
    }

    public void setComments(List<CommentResponse> comments) {
        this.comments = comments;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
