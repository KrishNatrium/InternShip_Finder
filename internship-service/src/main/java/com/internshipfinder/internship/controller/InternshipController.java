package com.internshipfinder.internship.controller;

import com.internshipfinder.internship.model.Internship;
import com.internshipfinder.internship.repository.InternshipRepository;
import com.internshipfinder.internship.service.ScrapingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/internships")
@Tag(name = "Internships", description = "Internship Search and Discovery APIs")
@CrossOrigin(origins = "*")
public class InternshipController {
    
    @Autowired
    private InternshipRepository internshipRepository;
    
    @Autowired
    private ScrapingService scrapingService;
    
    @GetMapping("/search")
    @Operation(summary = "Search internships by keyword")
    public ResponseEntity<Map<String, Object>> searchInternships(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("postedDate").descending());
        Page<Internship> internships;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            internships = internshipRepository.searchByKeyword(keyword.trim(), pageable);
        } else {
            internships = internshipRepository.findRecentInternships(pageable);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("internships", internships.getContent());
        response.put("totalElements", internships.getTotalElements());
        response.put("totalPages", internships.getTotalPages());
        response.put("currentPage", page);
        response.put("size", size);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/filter")
    @Operation(summary = "Filter internships with multiple criteria")
    public ResponseEntity<Map<String, Object>> filterInternships(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Boolean isRemote,
            @RequestParam(required = false) String source,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("postedDate").descending());
        Page<Internship> internships = internshipRepository.findWithFilters(
            keyword, location, isRemote, source, pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("internships", internships.getContent());
        response.put("totalElements", internships.getTotalElements());
        response.put("totalPages", internships.getTotalPages());
        response.put("currentPage", page);
        response.put("filters", Map.of(
            "keyword", keyword,
            "location", location,
            "isRemote", isRemote,
            "source", source
        ));
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/recent")
    @Operation(summary = "Get recent internships")
    public ResponseEntity<Map<String, Object>> getRecentInternships(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("postedDate").descending());
        Page<Internship> internships = internshipRepository.findRecentInternships(pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("internships", internships.getContent());
        response.put("totalElements", internships.getTotalElements());
        response.put("totalPages", internships.getTotalPages());
        response.put("currentPage", page);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get internship details")
    public ResponseEntity<Internship> getInternshipById(@PathVariable Long id) {
        return internshipRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/sources")
    @Operation(summary = "Get available sources")
    public ResponseEntity<List<String>> getAvailableSources() {
        List<String> sources = List.of("Indeed", "Glassdoor", "University Portal", "LinkedIn", "AngelList");
        return ResponseEntity.ok(sources);
    }
    
    @Autowired
    private WebScrapingService webScrapingService;
    
    @PostMapping("/refresh")
    @Operation(summary = "Manually trigger scraping (for testing)")
    public ResponseEntity<Map<String, String>> refreshInternships() {
        try {
            webScrapingService.triggerScraping();
            return ResponseEntity.ok(Map.of("message", "Web scraping triggered successfully"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("message", "Scraping failed: " + e.getMessage()));
        }
    }
    
    @GetMapping("/stats")
    @Operation(summary = "Get internship statistics")
    public ResponseEntity<Map<String, Object>> getStats() {
        long totalInternships = internshipRepository.count();
        long activeInternships = internshipRepository.findByIsActiveTrue().size();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalInternships", totalInternships);
        stats.put("activeInternships", activeInternships);
        stats.put("sources", getAvailableSources().getBody());
        
        return ResponseEntity.ok(stats);
    }
}