package com.internshipfinder.repository;

import com.internshipfinder.model.Role;
import com.internshipfinder.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    boolean existsByEmail(String email);
    
    List<User> findByRole(Role role);
    
    Page<User> findByRoleAndIsActive(Role role, Boolean isActive, Pageable pageable);
    
    @Query("SELECT u FROM User u WHERE u.role = :role ORDER BY u.karmaPoints DESC")
    List<User> findTopUsersByKarmaPoints(@Param("role") Role role, Pageable pageable);
    
    @Query("SELECT u FROM User u WHERE u.role = 'STUDENT' AND " +
           "(LOWER(u.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<User> searchStudents(@Param("keyword") String keyword, Pageable pageable);
}