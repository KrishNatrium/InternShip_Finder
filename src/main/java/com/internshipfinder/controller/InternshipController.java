package com.internshipfinder.controller;

import com.internshipfinder.dto.InternshipDto;
import com.internshipfinder.model.Internship;
import com.internshipfinder.model.InternshipStatus;
import com.internshipfinder.model.User;
import com.internshipfinder.service.InternshipService;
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
@RequestMapping("/api/internships")
@Tag(name = "Internships", description = "Internship management APIs")
@CrossOrigin(origins = "*", maxAge = 3600)
public class InternshipController {
    
    @Autowired
    private InternshipService internshipService;
    
    @PostMapping
    @PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
    @Operation(summary = "Create internship", description = "Create a new internship posting")
    public ResponseEntity<?> createInternship(@Valid @RequestBody InternshipDto internshipDto,
                                            Authentication authentication) {
        try {
            User company = (User) authentication.getPrincipal();
            Internship internship = internshipService.createInternship(internshipDto, company);
            return ResponseEntity.ok(Map.of(
                "message", "Internship created successfully!",
                "internshipId", internship.getId()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", "Error creating internship", "error", e.getMessage()));
        }
    }
    
    @GetMapping("/public")
    @Operation(summary = "Get active internships", description = "Get all active internships (public access)")
    public ResponseEntity<Page<Internship>> getActiveInternships(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Internship> internships = internshipService.getActiveInternships(pageable);
        return ResponseEntity.ok(internships);
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search internships", description = "Search internships by keyword")
    public ResponseEntity<Page<Internship>> searchInternships(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Internship> internships = internshipService.searchInternships(keyword, pageable);
        return ResponseEntity.ok(internships);
    }
    
    @GetMapping("/filter")
    @Operation(summary = "Filter internships", description = "Filter internships by various criteria")
    public ResponseEntity<Page<Internship>> filterInternships(
            @RequestParam(required = false) Boolean isRemote,
            @RequestParam(required = false) Boolean isPaid,
            @RequestParam(required = false) String tags,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Internship> internships = internshipService.getInternshipsWithFilters(
            isRemote, isPaid, tags, pageable);
        return ResponseEntity.ok(internships);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get internship by ID", description = "Get internship details by ID")
    public ResponseEntity<?> getInternshipById(@PathVariable Long id) {
        Optional<Internship> internship = internshipService.getInternshipById(id);
        if (internship.isPresent()) {
            return ResponseEntity.ok(internship.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/my-internships")
    @PreAuthorize("hasRole('COMPANY')")
    @Operation(summary = "Get company's internships", description = "Get internships posted by the company")
    public ResponseEntity<Page<Internship>> getMyInternships(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        User company = (User) authentication.getPrincipal();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Internship> internships = internshipService.getInternshipsByCompany(company.getId(), pageable);
        return ResponseEntity.ok(internships);
    }
    
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update internship status", description = "Update internship status (Admin only)")
    public ResponseEntity<?> updateInternshipStatus(@PathVariable Long id,
                                                   @RequestParam InternshipStatus status) {
        try {
            Internship internship = internshipService.updateInternshipStatus(id, status);
            return ResponseEntity.ok(Map.of(
                "message", "Internship status updated successfully",
                "internship", internship
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", "Error updating internship status", "error", e.getMessage()));
        }
    }
}