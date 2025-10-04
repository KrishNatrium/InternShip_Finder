package com.internshipfinder.auth.service;

import com.internshipfinder.auth.dto.LoginRequest;
import com.internshipfinder.auth.dto.RegisterRequest;
import com.internshipfinder.auth.model.User;
import com.internshipfinder.auth.repository.UserRepository;
import com.internshipfinder.common.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    public Map<String, Object> register(RegisterRequest request) {
        // Check if user already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("User already exists");
        }
        
        // Create new user
        User user = new User();
        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPassword(request.getPassword()); // In production, hash this!
        user.setRole(request.getRole() != null ? request.getRole() : com.internshipfinder.common.enums.Role.STUDENT);
        user.setGithubUrl(request.getGithubUrl());
        user.setLinkedinUrl(request.getLinkedinUrl());
        user.setPortfolioUrl(request.getPortfolioUrl());
        user.setIsActive(true);
        user.setIsVerified(true);
        
        User savedUser = userRepository.save(user);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "User registered successfully");
        response.put("email", savedUser.getEmail());
        response.put("role", savedUser.getRole().toString());
        response.put("firstName", savedUser.getFirstName());
        response.put("lastName", savedUser.getLastName());
        return response;
    }
    
    public Map<String, Object> authenticate(LoginRequest request) {
        Optional<User> userOpt = userRepository.findByEmailAndIsActiveTrue(request.getEmail());
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // In production, use proper password hashing comparison
            if (user.getPassword().equals(request.getPassword())) {
                String token = jwtUtil.generateToken(user.getEmail(), user.getRole().toString());
                
                Map<String, Object> response = new HashMap<>();
                response.put("message", "Login successful");
                response.put("email", user.getEmail());
                response.put("role", user.getRole().toString());
                response.put("firstName", user.getFirstName());
                response.put("lastName", user.getLastName());
                response.put("token", token);
                return response;
            }
        }
        throw new RuntimeException("Invalid credentials");
    }
    
    public void createUser(User user) {
        userRepository.save(user);
    }
}