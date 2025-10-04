package com.internshipfinder.repository;

import com.internshipfinder.model.Internship;
import com.internshipfinder.model.InternshipStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface InternshipRepository extends JpaRepository<Internship, Long> {
    
    Page<Internship> findByStatus(InternshipStatus status, Pageable pageable);
    
    Page<Internship> findByCompanyId(Long companyId, Pageable pageable);
    
    @Query("SELECT i FROM Internship i WHERE i.status = 'APPROVED' AND " +
           "i.applicationDeadline >= :currentDate ORDER BY i.createdAt DESC")
    Page<Internship> findActiveInternships(@Param("currentDate") LocalDate currentDate, Pageable pageable);
    
    @Query("SELECT i FROM Internship i WHERE i.status = 'APPROVED' AND " +
           "i.applicationDeadline >= :currentDate AND " +
           "(LOWER(i.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(i.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(i.companyName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(i.requiredSkills) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Internship> searchActiveInternships(@Param("keyword") String keyword, 
                                           @Param("currentDate") LocalDate currentDate, 
                                           Pageable pageable);
    
    @Query("SELECT i FROM Internship i WHERE i.status = 'APPROVED' AND " +
           "i.applicationDeadline >= :currentDate AND " +
           "(:isRemote IS NULL OR i.isRemote = :isRemote) AND " +
           "(:isPaid IS NULL OR i.isPaid = :isPaid) AND " +
           "(:tags IS NULL OR LOWER(i.tags) LIKE LOWER(CONCAT('%', :tags, '%')))")
    Page<Internship> findInternshipsWithFilters(@Param("isRemote") Boolean isRemote,
                                               @Param("isPaid") Boolean isPaid,
                                               @Param("tags") String tags,
                                               @Param("currentDate") LocalDate currentDate,
                                               Pageable pageable);
    
    @Query("SELECT i FROM Internship i WHERE i.applicationDeadline < :currentDate")
    List<Internship> findExpiredInternships(@Param("currentDate") LocalDate currentDate);
    
    @Query("SELECT COUNT(i) FROM Internship i WHERE i.status = :status")
    Long countByStatus(@Param("status") InternshipStatus status);
}