package com.internshipfinder.controller;

import com.internshipfinder.model.InternshipStatus;
import com.internshipfinder.model.Role;
import com.internshipfinder.model.User;
import com.internshipfinder.repository.ApplicationRepository;
import com.internshipfinder.repository.InternshipRepository;
import com.internshipfinder.repository.UserRepository;
import com.internshipfinder.service.InternshipService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin", description = "Admin management APIs")
@PreAuthorize("hasRole('ADMIN')")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AdminController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private InternshipRepository internshipRepository;
    
    @Autowired
    private ApplicationRepository applicationRepository;
    
    @Autowired
    private InternshipService internshipService;
    
    @GetMapping("/dashboard")
    @Operation(summary = "Get admin dashboard stats", description = "Get statistics for admin dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // User statistics
        stats.put("totalUsers", userRepository.count());
        stats.put("totalStudents", userRepository.findByRole(Role.STUDENT).size());
        stats.put("totalCompanies", userRepository.findByRole(Role.COMPANY).size());
        
        // Internship statistics
        stats.put("totalInternships", internshipRepository.count());
        stats.put("pendingInternships", internshipRepository.countByStatus(InternshipStatus.PENDING));
        stats.put("approvedInternships", internshipRepository.countByStatus(InternshipStatus.APPROVED));
        stats.put("rejectedInternships", internshipRepository.countByStatus(InternshipStatus.REJECTED));
        stats.put("flaggedInternships", internshipRepository.countByStatus(InternshipStatus.FLAGGED));
        
        // Application statistics
        stats.put("totalApplications", applicationRepository.count());
        
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/users")
    @Operation(summary = "Get all users", description = "Get paginated list of all users")
    public ResponseEntity<Page<User>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Role role) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<User> users;
        
        if (role != null) {
            users = userRepository.findByRoleAndIsActive(role, true, pageable);
        } else {
            users = userRepository.findAll(pageable);
        }
        
        return ResponseEntity.ok(users);
    }
    
    @GetMapping("/internships/pending")
    @Operation(summary = "Get pending internships", description = "Get all pending internships for approval")
    public ResponseEntity<Page<com.internshipfinder.model.Internship>> getPendingInternships(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<com.internshipfinder.model.Internship> internships = 
            internshipService.getInternshipsByStatus(InternshipStatus.PENDING, pageable);
        return ResponseEntity.ok(internships);
    }
    
    @PutMapping("/users/{userId}/toggle-status")
    @Operation(summary = "Toggle user status", description = "Activate or deactivate a user account")
    public ResponseEntity<?> toggleUserStatus(@PathVariable Long userId) {
        try {
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            User user = userOpt.get();
            user.setIsActive(!user.getIsActive());
            userRepository.save(user);
            
            return ResponseEntity.ok(Map.of(
                "message", "User status updated successfully",
                "userId", userId,
                "isActive", user.getIsActive()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", "Error updating user status", "error", e.getMessage()));
        }
    }
    
    @PutMapping("/users/{userId}/verify")
    @Operation(summary = "Verify user", description = "Mark user as verified")
    public ResponseEntity<?> verifyUser(@PathVariable Long userId) {
        try {
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            User user = userOpt.get();
            user.setIsVerified(true);
            userRepository.save(user);
            
            return ResponseEntity.ok(Map.of(
                "message", "User verified successfully",
                "userId", userId
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", "Error verifying user", "error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/internships/{internshipId}")
    @Operation(summary = "Delete internship", description = "Delete an internship posting")
    public ResponseEntity<?> deleteInternship(@PathVariable Long internshipId) {
        try {
            internshipService.deleteInternship(internshipId);
            return ResponseEntity.ok(Map.of(
                "message", "Internship deleted successfully",
                "internshipId", internshipId
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", "Error deleting internship", "error", e.getMessage()));
        }
    }
}