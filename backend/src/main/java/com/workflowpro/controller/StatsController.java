package com.workflowpro.controller;

import com.workflowpro.dto.response.TaskStatsResponse;
import com.workflowpro.security.UserPrincipal;
import com.workflowpro.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
@Tag(name = "Statistics", description = "Dashboard and statistics APIs")
@SecurityRequirement(name = "bearerAuth")
public class StatsController {

    @Autowired
    private TaskService taskService;

    @GetMapping("/tasks")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Get task statistics")
    public ResponseEntity<TaskStatsResponse> getTaskStats(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(taskService.getTaskStats(currentUser));
    }

    @GetMapping("/my-tasks")
    @Operation(summary = "Get my tasks summary")
    public ResponseEntity<TaskStatsResponse> getMyTasksSummary(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(taskService.getMyTasksSummary(currentUser));
    }
}
