package com.internshipfinder.controller;

import com.internshipfinder.dto.ApplicationDto;
import com.internshipfinder.model.Application;
import com.internshipfinder.model.ApplicationStatus;
import com.internshipfinder.model.User;
import com.internshipfinder.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/applications")
@Tag(name = "Applications", description = "Application management APIs")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ApplicationController {
    
    @Autowired
    private ApplicationService applicationService;
    
    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Apply for internship", description = "Submit application for an internship")
    public ResponseEntity<?> applyForInternship(@Valid @RequestBody ApplicationDto applicationDto,
                                              Authentication authentication) {
        try {
            User student = (User) authentication.getPrincipal();
            Application application = applicationService.createApplication(applicationDto, student);
            return ResponseEntity.ok(Map.of(
                "message", "Application submitted successfully!",
                "applicationId", application.getId()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", "Error submitting application", "error", e.getMessage()));
        }
    }
    
    @GetMapping("/my-applications")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Get student's applications", description = "Get all applications by the student")
    public ResponseEntity<Page<Application>> getMyApplications(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        User student = (User) authentication.getPrincipal();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Application> applications = applicationService.getApplicationsByStudent(student.getId(), pageable);
        return ResponseEntity.ok(applications);
    }
    
    @GetMapping("/internship/{internshipId}")
    @PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
    @Operation(summary = "Get applications for internship", description = "Get all applications for a specific internship")
    public ResponseEntity<Page<Application>> getApplicationsForInternship(
            @PathVariable Long internshipId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Application> applications = applicationService.getApplicationsByInternship(internshipId, pageable);
        return ResponseEntity.ok(applications);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get application by ID", description = "Get application details by ID")
    public ResponseEntity<?> getApplicationById(@PathVariable Long id) {
        Optional<Application> application = applicationService.getApplicationById(id);
        if (application.isPresent()) {
            return ResponseEntity.ok(application.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
    @Operation(summary = "Update application status", description = "Update application status")
    public ResponseEntity<?> updateApplicationStatus(@PathVariable Long id,
                                                    @RequestParam ApplicationStatus status,
                                                    Authentication authentication) {
        try {
            User user = (User) authentication.getPrincipal();
            Application application = applicationService.updateApplicationStatus(id, status, user);
            return ResponseEntity.ok(Map.of(
                "message", "Application status updated successfully",
                "application", application
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", "Error updating application status", "error", e.getMessage()));
        }
    }
    
    @PutMapping("/{id}/notes")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Update application notes", description = "Update application notes by student")
    public ResponseEntity<?> updateApplicationNotes(@PathVariable Long id,
                                                   @RequestBody Map<String, String> request,
                                                   Authentication authentication) {
        try {
            User student = (User) authentication.getPrincipal();
            String notes = request.get("notes");
            Application application = applicationService.updateApplicationNotes(id, notes, student);
            return ResponseEntity.ok(Map.of(
                "message", "Application notes updated successfully",
                "application", application
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", "Error updating application notes", "error", e.getMessage()));
        }
    }
}