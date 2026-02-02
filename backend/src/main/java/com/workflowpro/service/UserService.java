package com.workflowpro.service;

import com.workflowpro.dto.response.UserResponse;
import com.workflowpro.entity.Role;
import com.workflowpro.entity.User;
import com.workflowpro.exception.ResourceNotFoundException;
import com.workflowpro.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // basic user fetch - used by other services
    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }

    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    // for admin user list - might want to add pagination later
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getUsersByRole(Role role) {
        return userRepository.findByRole(role).stream()
                .map(UserResponse::fromEntity)
                .collect(Collectors.toList());
    }

    // shortcut for getting employees dropdown
    @Transactional(readOnly = true)
    public List<UserResponse> getAllEmployees() {
        return getUsersByRole(Role.EMPLOYEE);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserResponseById(Long id) {
        return UserResponse.fromEntity(getUserById(id));
    }

    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return userRepository.existsById(id);
    }
}
