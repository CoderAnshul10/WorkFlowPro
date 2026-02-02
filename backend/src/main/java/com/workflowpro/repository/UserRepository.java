package com.workflowpro.repository;

import com.workflowpro.entity.Role;
import com.workflowpro.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity.
 * Spring Data JPA will automatically implement these methods.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find a user by their email address.
     * Used for authentication.
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if a user with the given email exists.
     * Used during registration to prevent duplicates.
     */
    boolean existsByEmail(String email);

    /**
     * Find all users with a specific role.
     * Used by managers to get list of employees.
     */
    List<User> findByRole(Role role);

    /**
     * Find all users except those with ADMIN role.
     * Used for user management.
     */
    List<User> findByRoleNot(Role role);
}
