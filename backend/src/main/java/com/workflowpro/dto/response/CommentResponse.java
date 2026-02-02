package com.workflowpro.dto.response;

import com.workflowpro.entity.Comment;

import java.time.LocalDateTime;

/**
 * DTO for comment response.
 */
public class CommentResponse {

    private Long id;
    private String content;
    private AuthorInfo author;
    private LocalDateTime createdAt;

    // Inner class for author info
    public static class AuthorInfo {
        private Long id;
        private String fullName;

        public AuthorInfo() {}

        public AuthorInfo(Long id, String fullName) {
            this.id = id;
            this.fullName = fullName;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
    }

    // Constructors
    public CommentResponse() {}

    public CommentResponse(Long id, String content, AuthorInfo author, LocalDateTime createdAt) {
        this.id = id;
        this.content = content;
        this.author = author;
        this.createdAt = createdAt;
    }

    // Factory method to create from Comment entity
    public static CommentResponse fromEntity(Comment comment) {
        return new CommentResponse(
            comment.getId(),
            comment.getContent(),
            new AuthorInfo(
                comment.getUser().getId(),
                comment.getUser().getFullName()
            ),
            comment.getCreatedAt()
        );
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public AuthorInfo getAuthor() {
        return author;
    }

    public void setAuthor(AuthorInfo author) {
        this.author = author;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
