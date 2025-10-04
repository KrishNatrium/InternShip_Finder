package com.internshipfinder.repository;

import com.internshipfinder.model.Review;
import com.internshipfinder.model.ReviewType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    
    Page<Review> findByRevieweeIdAndIsVisible(Long revieweeId, Boolean isVisible, Pageable pageable);
    
    Page<Review> findByReviewerIdAndIsVisible(Long reviewerId, Boolean isVisible, Pageable pageable);
    
    List<Review> findByApplicationId(Long applicationId);
    
    Page<Review> findByReviewTypeAndIsVisible(ReviewType reviewType, Boolean isVisible, Pageable pageable);
    
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.reviewee.id = :revieweeId AND r.isVisible = true")
    Double getAverageRatingForUser(@Param("revieweeId") Long revieweeId);
    
    @Query("SELECT COUNT(r) FROM Review r WHERE r.reviewer.id = :reviewerId")
    Long countReviewsByReviewer(@Param("reviewerId") Long reviewerId);
    
    boolean existsByReviewerIdAndApplicationId(Long reviewerId, Long applicationId);
}