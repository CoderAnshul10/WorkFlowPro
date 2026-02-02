package com.workflowpro.entity;

/**
 * Enum representing task status in the lifecycle.
 * Tasks progress through: TODO -> IN_PROGRESS -> COMPLETED
 */
public enum TaskStatus {
    /**
     * Task has been created but work hasn't started
     */
    TODO,
    
    /**
     * Task is currently being worked on
     */
    IN_PROGRESS,
    
    /**
     * Task has been completed
     */
    COMPLETED
}
