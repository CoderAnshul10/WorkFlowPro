package com.workflowpro.service;

import com.workflowpro.dto.request.CommentRequest;
import com.workflowpro.dto.response.CommentResponse;
import com.workflowpro.entity.Comment;
import com.workflowpro.entity.Role;
import com.workflowpro.entity.Task;
import com.workflowpro.entity.User;
import com.workflowpro.exception.AccessDeniedException;
import com.workflowpro.exception.ResourceNotFoundException;
import com.workflowpro.repository.CommentRepository;
import com.workflowpro.repository.TaskRepository;
import com.workflowpro.repository.UserRepository;
import com.workflowpro.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private UserRepository userRepository;

    @Transactional
    public CommentResponse addComment(Long taskId, CommentRequest req, UserPrincipal currentUser) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));

        // make sure user can actually comment on this task
        if (!canComment(task, currentUser)) {
            throw new AccessDeniedException("You don't have permission to comment on this task");
        }

        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));

        Comment comment = new Comment(req.getContent(), task, user);
        return CommentResponse.fromEntity(commentRepository.save(comment));
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> getCommentsForTask(Long taskId, UserPrincipal currentUser) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));

        if (!canComment(task, currentUser)) {
            throw new AccessDeniedException("You don't have permission to view comments on this task");
        }

        // oldest first so conversation flows naturally
        return commentRepository.findByTaskIdOrderByCreatedAtAsc(taskId).stream()
                .map(CommentResponse::fromEntity)
                .collect(Collectors.toList());
    }

    // same permission logic as task access - creator, assignee, or admin
    private boolean canComment(Task task, UserPrincipal user) {
        if (user.getRole() == Role.ADMIN) return true;
        if (task.getCreatedBy().getId().equals(user.getId())) return true;
        return task.getAssignedTo() != null && task.getAssignedTo().getId().equals(user.getId());
    }
}
