package com.workflowpro.controller;

import com.workflowpro.dto.request.CommentRequest;
import com.workflowpro.dto.request.TaskRequest;
import com.workflowpro.dto.request.TaskStatusRequest;
import com.workflowpro.dto.response.CommentResponse;
import com.workflowpro.dto.response.TaskResponse;
import com.workflowpro.entity.TaskPriority;
import com.workflowpro.entity.TaskStatus;
import com.workflowpro.security.UserPrincipal;
import com.workflowpro.service.CommentService;
import com.workflowpro.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Task API endpoints.
 * Most of the permission logic is in TaskService - this just handles HTTP stuff.
 */
@RestController
@RequestMapping("/api/tasks")
@Tag(name = "Tasks", description = "Task management APIs")
@SecurityRequirement(name = "bearerAuth")
public class TaskController {

    @Autowired private TaskService taskService;
    @Autowired private CommentService commentService;

    // Create task - managers only
    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Create task")
    public ResponseEntity<TaskResponse> createTask(
            @Valid @RequestBody TaskRequest req,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createTask(req, currentUser));
    }

    // everyone can fetch their own tasks
    @GetMapping
    @Operation(summary = "Get tasks")
    public ResponseEntity<List<TaskResponse>> getTasks(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority) {
        return ResponseEntity.ok(taskService.getTasks(currentUser, status, priority));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get task by ID")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(taskService.getTaskById(id, currentUser));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Update task")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest req,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(taskService.updateTask(id, req, currentUser));
    }

    // anyone with access can update status
    @PatchMapping("/{id}/status")
    @Operation(summary = "Update task status")
    public ResponseEntity<TaskResponse> updateTaskStatus(
            @PathVariable Long id,
            @Valid @RequestBody TaskStatusRequest req,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(taskService.updateTaskStatus(id, req, currentUser));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Delete task")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal currentUser) {
        taskService.deleteTask(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    // for managers checking employee workloads
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Get tasks by employee")
    public ResponseEntity<List<TaskResponse>> getTasksByEmployee(
            @PathVariable Long employeeId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(taskService.getTasksByEmployee(employeeId, currentUser));
    }

    // comments
    @PostMapping("/{taskId}/comments")
    @Operation(summary = "Add comment")
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable Long taskId,
            @Valid @RequestBody CommentRequest req,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED).body(commentService.addComment(taskId, req, currentUser));
    }

    @GetMapping("/{taskId}/comments")
    @Operation(summary = "Get comments")
    public ResponseEntity<List<CommentResponse>> getComments(
            @PathVariable Long taskId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(commentService.getCommentsForTask(taskId, currentUser));
    }
}
