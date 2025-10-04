package com.internshipfinder.application.controller;

import com.internshipfinder.application.model.Application;
import com.internshipfinder.application.repository.ApplicationRepository;
import com.internshipfinder.common.enums.ApplicationStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
@Tag(name = "Applications", description = "Application Tracking APIs")
@CrossOrigin(origins = "*")
public class ApplicationController {
    
    @Autowired
    private ApplicationRepository applicationRepository;
    
    @PostMapping
    @Operation(summary = "Track a new application")
    public ResponseEntity<Application> trackApplication(@RequestBody Application application) {
        // Set default status if not provided
        if (application.getStatus() == null) {
            application.setStatus(ApplicationStatus.APPLIED);
        }
        
        Application saved = applicationRepository.save(application);
        return ResponseEntity.ok(saved);
    }
    
    @GetMapping("/my-applications")
    @Operation(summary = "Get user's applications")
    public ResponseEntity<Map<String, Object>> getMyApplications(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Application> applications = applicationRepository.findByUserIdOrderByAppliedDateDesc(userId, pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("applications", applications.getContent());
        response.put("totalElements", applications.getTotalElements());
        response.put("totalPages", applications.getTotalPages());
        response.put("currentPage", page);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search user's applications")
    public ResponseEntity<Map<String, Object>> searchApplications(
            @RequestParam Long userId,
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Application> applications = applicationRepository.searchUserApplications(userId, keyword, pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("applications", applications.getContent());
        response.put("totalElements", applications.getTotalElements());
        response.put("totalPages", applications.getTotalPages());
        response.put("keyword", keyword);
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/status")
    @Operation(summary = "Update application status")
    public ResponseEntity<Application> updateStatus(
            @PathVariable Long id,
            @RequestParam ApplicationStatus status) {
        
        return applicationRepository.findById(id)
            .map(application -> {
                application.setStatus(status);
                return ResponseEntity.ok(applicationRepository.save(application));
            })
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{id}/notes")
    @Operation(summary = "Update application notes")
    public ResponseEntity<Application> updateNotes(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        
        String notes = request.get("notes");
        
        return applicationRepository.findById(id)
            .map(application -> {
                application.setNotes(notes);
                return ResponseEntity.ok(applicationRepository.save(application));
            })
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/stats")
    @Operation(summary = "Get application statistics")
    public ResponseEntity<Map<String, Object>> getStats(@RequestParam Long userId) {
        List<Object[]> stats = applicationRepository.getApplicationStatsByUser(userId);
        
        Map<String, Object> response = new HashMap<>();
        Map<String, Long> statusCounts = new HashMap<>();
        
        for (Object[] stat : stats) {
            ApplicationStatus status = (ApplicationStatus) stat[0];
            Long count = (Long) stat[1];
            statusCounts.put(status.toString(), count);
        }
        
        response.put("statusCounts", statusCounts);
        response.put("totalApplications", applicationRepository.findByUserIdOrderByAppliedDateDesc(userId).size());
        
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete application")
    public ResponseEntity<Void> deleteApplication(@PathVariable Long id) {
        if (applicationRepository.existsById(id)) {
            applicationRepository.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}