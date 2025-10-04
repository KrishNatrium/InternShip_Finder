package com.internshipfinder.repository;

import com.internshipfinder.model.Application;
import com.internshipfinder.model.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    
    Page<Application> findByStudentId(Long studentId, Pageable pageable);
    
    Page<Application> findByInternshipId(Long internshipId, Pageable pageable);
    
    Page<Application> findByStatus(ApplicationStatus status, Pageable pageable);
    
    Optional<Application> findByStudentIdAndInternshipId(Long studentId, Long internshipId);
    
    boolean existsByStudentIdAndInternshipId(Long studentId, Long internshipId);
    
    @Query("SELECT a FROM Application a WHERE a.student.id = :studentId AND a.status = :status")
    List<Application> findByStudentIdAndStatus(@Param("studentId") Long studentId, 
                                             @Param("status") ApplicationStatus status);
    
    @Query("SELECT COUNT(a) FROM Application a WHERE a.internship.company.id = :companyId")
    Long countApplicationsByCompany(@Param("companyId") Long companyId);
    
    @Query("SELECT COUNT(a) FROM Application a WHERE a.student.id = :studentId AND a.status = :status")
    Long countByStudentIdAndStatus(@Param("studentId") Long studentId, 
                                  @Param("status") ApplicationStatus status);
}