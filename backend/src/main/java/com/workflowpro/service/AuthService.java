package com.workflowpro.service;

import com.workflowpro.dto.request.LoginRequest;
import com.workflowpro.dto.request.RegisterRequest;
import com.workflowpro.dto.response.AuthResponse;
import com.workflowpro.entity.User;
import com.workflowpro.exception.BadRequestException;
import com.workflowpro.repository.UserRepository;
import com.workflowpro.security.JwtTokenProvider;
import com.workflowpro.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Transactional
    public User register(RegisterRequest request) {
        // check if email taken
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already exists: " + request.getEmail());
        }

        User user = new User();
        user.setEmail(request.getEmail().toLowerCase()); // always store lowercase
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setRole(request.getRole());

        return userRepository.save(user);
    }

    public AuthResponse login(LoginRequest request) {
        // spring security handles the actual auth
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail().toLowerCase(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(auth);
        
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        String jwt = tokenProvider.generateToken(auth);

        return new AuthResponse(
                jwt,
                principal.getId(),
                principal.getEmail(),
                principal.getFullName(),
                principal.getRole().name()
        );
    }

    // might use this later for token refresh
    public UserPrincipal getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal) {
            return (UserPrincipal) auth.getPrincipal();
        }
        throw new BadRequestException("No authenticated user found");
    }
}
