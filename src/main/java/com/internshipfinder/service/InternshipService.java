package com.internshipfinder.service;

import com.internshipfinder.dto.InternshipDto;
import com.internshipfinder.model.Internship;
import com.internshipfinder.model.InternshipStatus;
import com.internshipfinder.model.User;
import com.internshipfinder.repository.InternshipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@Service
public class InternshipService {
    
    @Autowired
    private InternshipRepository internshipRepository;
    
    public Internship createInternship(InternshipDto internshipDto, User company) {
        Internship internship = new Internship();
        internship.setTitle(internshipDto.getTitle());
        internship.setDescription(internshipDto.getDescription());
        internship.setCompanyName(internshipDto.getCompanyName());
        internship.setLocation(internshipDto.getLocation());
        internship.setIsRemote(internshipDto.getIsRemote());
        internship.setIsPaid(internshipDto.getIsPaid());
        internship.setStipend(internshipDto.getStipend());
        internship.setDurationWeeks(internshipDto.getDurationWeeks());
        internship.setApplicationDeadline(internshipDto.getApplicationDeadline());
        internship.setStartDate(internshipDto.getStartDate());
        internship.setExternalUrl(internshipDto.getExternalUrl());
        internship.setSourcePlatform(internshipDto.getSourcePlatform());
        internship.setRequiredSkills(internshipDto.getRequiredSkills());
        internship.setTags(internshipDto.getTags());
        internship.setCompany(company);
        
        return internshipRepository.save(internship);
    }
    
    public Page<Internship> getActiveInternships(Pageable pageable) {
        return internshipRepository.findActiveInternships(LocalDate.now(), pageable);
    }
    
    public Page<Internship> searchInternships(String keyword, Pageable pageable) {
        return internshipRepository.searchActiveInternships(keyword, LocalDate.now(), pageable);
    }
    
    public Page<Internship> getInternshipsWithFilters(Boolean isRemote, Boolean isPaid, 
                                                     String tags, Pageable pageable) {
        return internshipRepository.findInternshipsWithFilters(isRemote, isPaid, tags, 
                                                              LocalDate.now(), pageable);
    }
    
    public Page<Internship> getInternshipsByCompany(Long companyId, Pageable pageable) {
        return internshipRepository.findByCompanyId(companyId, pageable);
    }
    
    public Optional<Internship> getInternshipById(Long id) {
        return internshipRepository.findById(id);
    }
    
    public Internship updateInternshipStatus(Long id, InternshipStatus status) {
        Internship internship = internshipRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Internship not found"));
        
        internship.setStatus(status);
        return internshipRepository.save(internship);
    }
    
    public Page<Internship> getInternshipsByStatus(InternshipStatus status, Pageable pageable) {
        return internshipRepository.findByStatus(status, pageable);
    }
    
    public void deleteInternship(Long id) {
        internshipRepository.deleteById(id);
    }
}