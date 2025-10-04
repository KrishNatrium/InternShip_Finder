package com.internshipfinder.auth.service;

import com.internshipfinder.auth.model.User;
import com.internshipfinder.common.enums.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

@Service
public class UserInitService implements CommandLineRunner {
    
    @Autowired
    private AuthService authService;
    
    @Override
    public void run(String... args) throws Exception {
        // Create default admin user
        createDefaultUsers();
    }
    
    private void createDefaultUsers() {
        // Create admin user
        User adminUser = new User();
        adminUser.setFirstName("Admin");
        adminUser.setLastName("User");
        adminUser.setEmail("admin@internshipfinder.com");
        adminUser.setPassword("admin123");
        adminUser.setRole(Role.ADMIN);
        adminUser.setIsActive(true);
        adminUser.setIsVerified(true);
        
        authService.createUser(adminUser);
        
        // Create sample student user
        User studentUser = new User();
        studentUser.setFirstName("John");
        studentUser.setLastName("Doe");
        studentUser.setEmail("student@example.com");
        studentUser.setPassword("student123");
        studentUser.setRole(Role.STUDENT);
        studentUser.setIsActive(true);
        studentUser.setIsVerified(true);
        studentUser.setGithubUrl("https://github.com/johndoe");
        studentUser.setLinkedinUrl("https://linkedin.com/in/johndoe");
        
        authService.createUser(studentUser);
        
        System.out.println("Created default users:");
        System.out.println("Admin: admin@internshipfinder.com / admin123");
        System.out.println("Student: student@example.com / student123");
    }
}