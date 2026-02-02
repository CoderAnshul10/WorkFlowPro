package com.workflowpro.repository;

import com.workflowpro.entity.Task;
import com.workflowpro.entity.TaskPriority;
import com.workflowpro.entity.TaskStatus;
import com.workflowpro.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for Task entity.
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    /**
     * Find all tasks assigned to a specific user.
     */
    List<Task> findByAssignedTo(User user);

    /**
     * Find all tasks assigned to a user by their ID.
     */
    List<Task> findByAssignedToId(Long userId);

    /**
     * Find all tasks created by a specific user (manager).
     */
    List<Task> findByCreatedBy(User user);

    /**
     * Find all tasks created by a user by their ID.
     */
    List<Task> findByCreatedById(Long userId);

    /**
     * Find tasks by status.
     */
    List<Task> findByStatus(TaskStatus status);

    /**
     * Find tasks by priority.
     */
    List<Task> findByPriority(TaskPriority priority);

    /**
     * Find tasks by status and priority.
     */
    List<Task> findByStatusAndPriority(TaskStatus status, TaskPriority priority);

    /**
     * Find tasks assigned to a user with a specific status.
     */
    List<Task> findByAssignedToAndStatus(User user, TaskStatus status);

    /**
     * Find overdue tasks (due date before today and not completed).
     */
    @Query("SELECT t FROM Task t WHERE t.dueDate < :today AND t.status != 'COMPLETED'")
    List<Task> findOverdueTasks(@Param("today") LocalDate today);

    /**
     * Find overdue tasks for a specific employee.
     */
    @Query("SELECT t FROM Task t WHERE t.assignedTo = :user AND t.dueDate < :today AND t.status != 'COMPLETED'")
    List<Task> findOverdueTasksByUser(@Param("user") User user, @Param("today") LocalDate today);

    /**
     * Count tasks by status.
     */
    long countByStatus(TaskStatus status);

    /**
     * Count tasks by status for a specific assignee.
     */
    long countByAssignedToAndStatus(User user, TaskStatus status);

    /**
     * Count all tasks assigned to a user.
     */
    long countByAssignedTo(User user);

    /**
     * Find tasks for manager's team (created by manager).
     */
    @Query("SELECT t FROM Task t WHERE t.createdBy.id = :managerId ORDER BY t.createdAt DESC")
    List<Task> findTasksByManager(@Param("managerId") Long managerId);
}
