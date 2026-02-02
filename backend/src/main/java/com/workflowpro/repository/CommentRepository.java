package com.workflowpro.repository;

import com.workflowpro.entity.Comment;
import com.workflowpro.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Comment entity.
 */
@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    /**
     * Find all comments for a specific task, ordered by creation time.
     */
    List<Comment> findByTaskOrderByCreatedAtAsc(Task task);

    /**
     * Find all comments for a task by task ID.
     */
    List<Comment> findByTaskIdOrderByCreatedAtAsc(Long taskId);

    /**
     * Count comments for a task.
     */
    long countByTaskId(Long taskId);
}
