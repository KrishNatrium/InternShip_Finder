package com.internshipfinder.dto;

import jakarta.validation.constraints.NotNull;

public class ApplicationDto {
    
    @NotNull(message = "Internship ID is required")
    private Long internshipId;
    
    private String coverLetter;
    private String resumeUrl;
    private String notes;
    
    // Getters and Setters
    public Long getInternshipId() { return internshipId; }
    public void setInternshipId(Long internshipId) { this.internshipId = internshipId; }
    
    public String getCoverLetter() { return coverLetter; }
    public void setCoverLetter(String coverLetter) { this.coverLetter = coverLetter; }
    
    public String getResumeUrl() { return resumeUrl; }
    public void setResumeUrl(String resumeUrl) { this.resumeUrl = resumeUrl; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}