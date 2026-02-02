package com.workflowpro.entity;

/**
 * Enum representing user roles in the system.
 * Each role has different permissions and access levels.
 */
public enum Role {
    /**
     * Admin - Full system access, can manage users and view all data
     */
    ADMIN,
    
    /**
     * Manager - Can create tasks, assign to employees, track progress
     */
    MANAGER,
    
    /**
     * Employee - Can view assigned tasks, update status, add comments
     */
    EMPLOYEE
}
