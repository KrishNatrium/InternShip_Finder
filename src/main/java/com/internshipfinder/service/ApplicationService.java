package com.internshipfinder.service;

import com.internshipfinder.dto.ApplicationDto;
import com.internshipfinder.model.Application;
import com.internshipfinder.model.ApplicationStatus;
import com.internshipfinder.model.Internship;
import com.internshipfinder.model.User;
import com.internshipfinder.repository.ApplicationRepository;
import com.internshipfinder.repository.InternshipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class ApplicationService {
    
    @Autowired
    private ApplicationRepository applicationRepository;
    
    @Autowired
    private InternshipRepository internshipRepository;
    
    public Application createApplication(ApplicationDto applicationDto, User student) {
        // Check if student has already applied
        if (applicationRepository.existsByStudentIdAndInternshipId(
                student.getId(), applicationDto.getInternshipId())) {
            throw new RuntimeException("You have already applied for this internship");
        }
        
        Internship internship = internshipRepository.findById(applicationDto.getInternshipId())
            .orElseThrow(() -> new RuntimeException("Internship not found"));
        
        Application application = new Application();
        application.setStudent(student);
        application.setInternship(internship);
        application.setCoverLetter(applicationDto.getCoverLetter());
        application.setResumeUrl(applicationDto.getResumeUrl());
        application.setNotes(applicationDto.getNotes());
        
        return applicationRepository.save(application);
    }
    
    public Page<Application> getApplicationsByStudent(Long studentId, Pageable pageable) {
        return applicationRepository.findByStudentId(studentId, pageable);
    }
    
    public Page<Application> getApplicationsByInternship(Long internshipId, Pageable pageable) {
        return applicationRepository.findByInternshipId(internshipId, pageable);
    }
    
    public Application updateApplicationStatus(Long applicationId, ApplicationStatus status, User user) {
        Application application = applicationRepository.findById(applicationId)
            .orElseThrow(() -> new RuntimeException("Application not found"));
        
        // Only company or admin can update status
        if (!application.getInternship().getCompany().getId().equals(user.getId()) && 
            !user.getRole().name().equals("ADMIN")) {
            throw new RuntimeException("Unauthorized to update this application");
        }
        
        application.setStatus(status);
        
        if (status == ApplicationStatus.COMPLETED) {
            application.setCompletionDate(LocalDateTime.now());
        }
        
        return applicationRepository.save(application);
    }
    
    public Application updateApplicationNotes(Long applicationId, String notes, User student) {
        Application application = applicationRepository.findById(applicationId)
            .orElseThrow(() -> new RuntimeException("Application not found"));
        
        if (!application.getStudent().getId().equals(student.getId())) {
            throw new RuntimeException("Unauthorized to update this application");
        }
        
        application.setNotes(notes);
        return applicationRepository.save(application);
    }
    
    public Optional<Application> getApplicationById(Long id) {
        return applicationRepository.findById(id);
    }
    
    public Long getApplicationCountByCompany(Long companyId) {
        return applicationRepository.countApplicationsByCompany(companyId);
    }
    
    public Long getApplicationCountByStudentAndStatus(Long studentId, ApplicationStatus status) {
        return applicationRepository.countByStudentIdAndStatus(studentId, status);
    }
}