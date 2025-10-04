package com.internshipfinder.application.repository;

import com.internshipfinder.application.model.Application;
import com.internshipfinder.common.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    
    // Find applications by user
    List<Application> findByUserIdOrderByAppliedDateDesc(Long userId);
    
    // Find applications by user with pagination
    Page<Application> findByUserIdOrderByAppliedDateDesc(Long userId, Pageable pageable);
    
    // Find applications by status
    List<Application> findByUserIdAndStatus(Long userId, ApplicationStatus status);
    
    // Find applications by internship
    List<Application> findByInternshipId(Long internshipId);
    
    // Check if user already applied to internship
    boolean existsByUserIdAndInternshipId(Long userId, Long internshipId);
    
    // Get application statistics for user
    @Query("SELECT a.status, COUNT(a) FROM Application a WHERE a.userId = :userId GROUP BY a.status")
    List<Object[]> getApplicationStatsByUser(@Param("userId") Long userId);
    
    // Search applications by company or position
    @Query("SELECT a FROM Application a WHERE a.userId = :userId AND " +
           "(LOWER(a.companyName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.positionTitle) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Application> searchUserApplications(@Param("userId") Long userId, 
                                           @Param("keyword") String keyword, 
                                           Pageable pageable);
}