package com.internshipfinder.auth.service;

import com.internshipfinder.auth.model.User;
import com.internshipfinder.auth.repository.UserRepository;
import com.internshipfinder.common.enums.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

@Service
public class DataMigrationService implements CommandLineRunner {
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public void run(String... args) throws Exception {
        migrateUserData();
    }
    
    private void migrateUserData() {
        System.out.println("Migrating user data to PostgreSQL...");
        
        // Create admin user if not exists
        if (!userRepository.existsByEmail("admin@internshipfinder.com")) {
            User admin = new User();
            admin.setFirstName("Admin");
            admin.setLastName("User");
            admin.setEmail("admin@internshipfinder.com");
            admin.setPassword("admin123");
            admin.setRole(Role.ADMIN);
            admin.setIsActive(true);
            admin.setIsVerified(true);
            userRepository.save(admin);
            System.out.println("✓ Created admin user: admin@internshipfinder.com");
        }
        
        // Create sample student users
        String[] studentEmails = {
            "student@example.com",
            "john.doe@university.edu",
            "jane.smith@college.edu",
            "alex.johnson@student.com",
            "sarah.wilson@university.org"
        };
        
        String[] firstNames = {"John", "Jane", "Alex", "Sarah", "Mike"};
        String[] lastNames = {"Doe", "Smith", "Johnson", "Wilson", "Brown"};
        
        for (int i = 0; i < studentEmails.length; i++) {
            if (!userRepository.existsByEmail(studentEmails[i])) {
                User student = new User();
                student.setFirstName(firstNames[i]);
                student.setLastName(lastNames[i]);
                student.setEmail(studentEmails[i]);
                student.setPassword(i == 0 ? "student123" : "password123");
                student.setRole(Role.STUDENT);
                student.setIsActive(true);
                student.setIsVerified(true);
                student.setGithubUrl("https://github.com/" + firstNames[i].toLowerCase() + lastNames[i].toLowerCase());
                student.setLinkedinUrl("https://linkedin.com/in/" + firstNames[i].toLowerCase() + "-" + lastNames[i].toLowerCase());
                
                userRepository.save(student);
                System.out.println("✓ Created student user: " + studentEmails[i]);
            }
        }
        
        System.out.println("User data migration completed!");
    }
}