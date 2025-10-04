package com.internshipfinder.internship.repository;

import com.internshipfinder.internship.model.Internship;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InternshipRepository extends JpaRepository<Internship, Long> {
    
    // Check if internship already exists (for deduplication)
    boolean existsByTitleAndCompanyAndSource(String title, String company, String source);
    
    // Find active internships
    List<Internship> findByIsActiveTrue();
    
    // Search internships by keyword
    @Query("SELECT i FROM Internship i WHERE i.isActive = true AND " +
           "(LOWER(i.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(i.company) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(i.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(i.skills) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Internship> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    // Filter by location
    @Query("SELECT i FROM Internship i WHERE i.isActive = true AND " +
           "LOWER(i.location) LIKE LOWER(CONCAT('%', :location, '%'))")
    Page<Internship> findByLocationContaining(@Param("location") String location, Pageable pageable);
    
    // Filter by remote
    Page<Internship> findByIsActiveTrueAndIsRemote(Boolean isRemote, Pageable pageable);
    
    // Filter by company
    Page<Internship> findByIsActiveTrueAndCompanyContainingIgnoreCase(String company, Pageable pageable);
    
    // Filter by source
    Page<Internship> findByIsActiveTrueAndSource(String source, Pageable pageable);
    
    // Get recent internships
    @Query("SELECT i FROM Internship i WHERE i.isActive = true ORDER BY i.postedDate DESC")
    Page<Internship> findRecentInternships(Pageable pageable);
    
    // Advanced search with multiple filters
    @Query("SELECT i FROM Internship i WHERE i.isActive = true " +
           "AND (:keyword IS NULL OR " +
           "LOWER(i.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(i.company) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(i.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:location IS NULL OR LOWER(i.location) LIKE LOWER(CONCAT('%', :location, '%'))) " +
           "AND (:isRemote IS NULL OR i.isRemote = :isRemote) " +
           "AND (:source IS NULL OR i.source = :source)")
    Page<Internship> findWithFilters(@Param("keyword") String keyword,
                                   @Param("location") String location,
                                   @Param("isRemote") Boolean isRemote,
                                   @Param("source") String source,
                                   Pageable pageable);
}