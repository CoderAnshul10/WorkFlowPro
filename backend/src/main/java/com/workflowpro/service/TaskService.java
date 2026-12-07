package com.workflowpro.service;

import com.workflowpro.dto.request.TaskRequest;
import com.workflowpro.dto.request.TaskStatusRequest;
import com.workflowpro.dto.response.TaskResponse;
import com.workflowpro.dto.response.TaskStatsResponse;
import com.workflowpro.entity.*;
import com.workflowpro.exception.AccessDeniedException;
import com.workflowpro.exception.BadRequestException;
import com.workflowpro.exception.ResourceNotFoundException;
import com.workflowpro.repository.TaskRepository;
import com.workflowpro.repository.UserRepository;
import com.workflowpro.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Handles all the task-related business logic.
 * This is where the permission checking happens - had to think through
 * all the edge cases like who can see what, who can edit, etc.
 */

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    // only managers can create tasks
    @Transactional
    public TaskResponse createTask(TaskRequest req, UserPrincipal currentUser) {
        if (currentUser.getRole() != Role.MANAGER) {
            throw new AccessDeniedException("Only managers can create tasks");
        }

        User creator = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));

        Task task = new Task();
        task.setTitle(req.getTitle());
        task.setDescription(req.getDescription());
        task.setPriority(req.getPriority() != null ? req.getPriority() : TaskPriority.MEDIUM); // default to medium
        task.setDueDate(req.getDueDate());
        task.setStatus(TaskStatus.TODO); // always starts as TODO
        task.setCreatedBy(creator);

        // assign to employee if specified
        if (req.getAssignedToId() != null) {
            User assignee = userRepository.findById(req.getAssignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", req.getAssignedToId()));
            // make sure we're not assigning to another manager
            if (assignee.getRole() != Role.EMPLOYEE) {
                throw new BadRequestException("Tasks can only be assigned to employees");
            }
            task.setAssignedTo(assignee);
        }

        return TaskResponse.fromEntity(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long taskId, UserPrincipal currentUser) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));

        // check permissions
        if (!canAccessTask(task, currentUser)) {
            throw new AccessDeniedException("You don't have permission to view this task");
        }

        return TaskResponse.fromEntityWithComments(task);
    }

    // get tasks filtered by role - admin sees all, manager sees their tasks, employee sees assigned
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasks(UserPrincipal currentUser, TaskStatus status, TaskPriority priority) {
        List<Task> tasks = switch (currentUser.getRole()) {
            case ADMIN -> taskRepository.findAll();
            case MANAGER -> taskRepository.findByCreatedById(currentUser.getId());
            case EMPLOYEE -> taskRepository.findByAssignedToId(currentUser.getId());
        };

        // apply optional filters
        return tasks.stream()
                .filter(t -> status == null || t.getStatus() == status)
                .filter(t -> priority == null || t.getPriority() == priority)
                .map(TaskResponse::fromEntity)
                .collect(Collectors.toList());
    }

    // only creator can edit task details
    @Transactional
    public TaskResponse updateTask(Long taskId, TaskRequest req, UserPrincipal currentUser) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));

        if (!task.getCreatedBy().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Only the task creator can update this task");
        }

        // partial update - only set fields that are provided
        if (req.getTitle() != null) task.setTitle(req.getTitle());
        if (req.getDescription() != null) task.setDescription(req.getDescription());
        if (req.getPriority() != null) task.setPriority(req.getPriority());
        if (req.getDueDate() != null) task.setDueDate(req.getDueDate());

        if (req.getAssignedToId() != null) {
            User assignee = userRepository.findById(req.getAssignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", req.getAssignedToId()));
            if (assignee.getRole() != Role.EMPLOYEE) {
                throw new BadRequestException("Tasks can only be assigned to employees");
            }
            task.setAssignedTo(assignee);
        }

        return TaskResponse.fromEntity(taskRepository.save(task));
    }

    // creator, assignee, or admin can change status
    @Transactional
    public TaskResponse updateTaskStatus(Long taskId, TaskStatusRequest req, UserPrincipal currentUser) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));

        boolean isCreator = task.getCreatedBy().getId().equals(currentUser.getId());
        boolean isAssignee = task.getAssignedTo() != null && task.getAssignedTo().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;

        if (!isCreator && !isAssignee && !isAdmin) {
            throw new AccessDeniedException("You don't have permission to update this task status");
        }

        validateStatusTransition(task.getStatus(), req.getStatus());
        task.setStatus(req.getStatus());
        return TaskResponse.fromEntity(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(Long taskId, UserPrincipal currentUser) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));

        // only creator or admin can delete
        boolean canDelete = task.getCreatedBy().getId().equals(currentUser.getId()) 
                         || currentUser.getRole() == Role.ADMIN;

        if (!canDelete) {
            throw new AccessDeniedException("You don't have permission to delete this task");
        }

        taskRepository.delete(task);
    }

    // for managers to view an employee's workload
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByEmployee(Long employeeId, UserPrincipal currentUser) {
        if (currentUser.getRole() == Role.EMPLOYEE) {
            throw new AccessDeniedException("Employees cannot view other users' tasks");
        }

        if (!userRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException("User", "id", employeeId);
        }

        return taskRepository.findByAssignedToId(employeeId).stream()
                .map(TaskResponse::fromEntity)
                .collect(Collectors.toList());
    }

    // dashboard stats for managers/admins
    @Transactional(readOnly = true)
    public TaskStatsResponse getTaskStats(UserPrincipal currentUser) {
        if (currentUser.getRole() == Role.ADMIN) {
            // admin sees everything
            return new TaskStatsResponse(
                    taskRepository.count(),
                    taskRepository.countByStatus(TaskStatus.TODO),
                    taskRepository.countByStatus(TaskStatus.IN_PROGRESS),
                    taskRepository.countByStatus(TaskStatus.COMPLETED),
                    taskRepository.findOverdueTasks(LocalDate.now()).size()
            );
        } else if (currentUser.getRole() == Role.MANAGER) {
            // manager only sees their own tasks
            List<Task> myTasks = taskRepository.findByCreatedById(currentUser.getId());
            return new TaskStatsResponse(
                    myTasks.size(),
                    myTasks.stream().filter(t -> t.getStatus() == TaskStatus.TODO).count(),
                    myTasks.stream().filter(t -> t.getStatus() == TaskStatus.IN_PROGRESS).count(),
                    myTasks.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count(),
                    myTasks.stream().filter(Task::isOverdue).count()
            );
        }
        throw new AccessDeniedException("Employees cannot view task statistics");
    }

    // employee dashboard stats
    @Transactional(readOnly = true)
    public TaskStatsResponse getMyTasksSummary(UserPrincipal currentUser) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));

        return new TaskStatsResponse(
                taskRepository.countByAssignedTo(user),
                taskRepository.countByAssignedToAndStatus(user, TaskStatus.TODO),
                taskRepository.countByAssignedToAndStatus(user, TaskStatus.IN_PROGRESS),
                taskRepository.countByAssignedToAndStatus(user, TaskStatus.COMPLETED),
                taskRepository.findOverdueTasksByUser(user, LocalDate.now()).size()
        );
    }

    // --- helper methods ---

    private boolean canAccessTask(Task task, UserPrincipal user) {
        if (user.getRole() == Role.ADMIN) return true; // admin can see everything
        if (task.getCreatedBy().getId().equals(user.getId())) return true;
        return task.getAssignedTo() != null && task.getAssignedTo().getId().equals(user.getId());
    }

    // enforce proper status flow: TODO -> IN_PROGRESS -> COMPLETED
    private void validateStatusTransition(TaskStatus current, TaskStatus next) {
        if (current == next) return; // no change is fine
        
        if (current == TaskStatus.COMPLETED) {
            throw new BadRequestException("Cannot change status of a completed task");
        }
        // don't allow skipping IN_PROGRESS
        if (current == TaskStatus.TODO && next == TaskStatus.COMPLETED) {
            throw new BadRequestException("Cannot skip from TODO to COMPLETED. Must go through IN_PROGRESS first.");
        }
    }
}
