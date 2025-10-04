package com.internshipfinder.internship.service;

import com.internshipfinder.internship.model.Internship;
import com.internshipfinder.internship.repository.InternshipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SampleDataService implements CommandLineRunner {
    
    @Autowired
    private InternshipRepository internshipRepository;
    
    @Override
    public void run(String... args) throws Exception {
        migrateInternshipData();
    }
    
    private void migrateInternshipData() {
        System.out.println("Migrating internship data to PostgreSQL...");
        
        if (internshipRepository.count() == 0) {
            createSampleInternships();
        } else {
            System.out.println("Internship data already exists, skipping migration.");
        }
    }
    
    private void createSampleInternships() {
        // Tech Company Internships
        createInternship("Software Engineering Intern", "Google", "Mountain View, CA", 
            "Join our team to work on cutting-edge technology and build products used by billions of users worldwide.",
            "$8,000/month", "Indeed", "https://careers.google.com/jobs/results/", 
            false, true, "12 weeks", "Java, Python, JavaScript, React", 2);
            
        createInternship("Data Science Intern", "Microsoft", "Remote",
            "Work with our data science team to analyze large datasets and build machine learning models.",
            "$7,500/month", "Glassdoor", "https://careers.microsoft.com/students/us/en",
            true, true, "10 weeks", "Python, R, SQL, Machine Learning, Statistics", 1);
            
        createInternship("Frontend Developer Intern", "Meta", "Menlo Park, CA",
            "Build user interfaces for Facebook's family of apps used by billions of people.",
            "$8,500/month", "University Portal", "https://www.metacareers.com/students/",
            false, true, "12 weeks", "React, JavaScript, TypeScript, CSS, HTML", 0);
            
        createInternship("Backend Engineering Intern", "Amazon", "Seattle, WA",
            "Work on scalable backend systems that power Amazon's e-commerce platform.",
            "$7,800/month", "Indeed", "https://amazon.jobs/en/teams/internships-for-students",
            false, true, "12 weeks", "Java, AWS, Microservices, Databases, REST APIs", 0);
            
        createInternship("Mobile App Development Intern", "Spotify", "New York, NY",
            "Help build features for the Spotify mobile app used by millions of music lovers.",
            "$7,200/month", "Glassdoor", "https://www.lifeatspotify.com/students",
            false, true, "10 weeks", "Swift, Kotlin, React Native, iOS, Android", 0);
            
        // Startup Internships
        createInternship("Full Stack Developer Intern", "TechStartup Inc", "San Francisco, CA",
            "Join our fast-growing startup and work on innovative web applications.",
            "$6,000/month", "AngelList", "https://angel.co/jobs",
            false, true, "12 weeks", "React, Node.js, MongoDB, AWS", 1);
            
        createInternship("Product Management Intern", "InnovateNow", "Remote",
            "Learn product management skills while working on real product features.",
            "$5,500/month", "LinkedIn", "https://linkedin.com/jobs/",
            true, true, "10 weeks", "Product Strategy, Analytics, User Research", 2);
            
        // University/Research Internships
        createInternship("Research Assistant Intern", "Stanford University", "Stanford, CA",
            "Assist with computer science research projects and gain valuable academic experience.",
            "Academic Credit", "University Portal", "https://stanford.edu/careers/students",
            false, false, "10 weeks", "Research, Python, Data Analysis, Academic Writing", 3);
            
        createInternship("AI Research Intern", "MIT CSAIL", "Cambridge, MA",
            "Work on cutting-edge artificial intelligence research with world-class faculty.",
            "Stipend + Credit", "University Portal", "https://csail.mit.edu/careers",
            false, false, "12 weeks", "Machine Learning, Python, TensorFlow, Research", 1);
            
        // Non-Profit/Social Impact
        createInternship("Non-Profit Tech Volunteer", "Code for America", "Remote",
            "Help build technology solutions for social good and gain meaningful experience.",
            "Volunteer Position", "Indeed", "https://codeforamerica.org/volunteer",
            true, false, "8 weeks", "JavaScript, React, Social Impact, Volunteering", 4);
            
        // Finance/Consulting
        createInternship("Financial Analyst Intern", "Goldman Sachs", "New York, NY",
            "Gain experience in investment banking and financial analysis.",
            "$9,000/month", "Company Website", "https://goldmansachs.com/careers/",
            false, true, "10 weeks", "Financial Modeling, Excel, Bloomberg, Analysis", 2);
            
        createInternship("Strategy Consulting Intern", "McKinsey & Company", "Chicago, IL",
            "Work with Fortune 500 clients on strategic business challenges.",
            "$8,800/month", "Company Website", "https://mckinsey.com/careers/",
            false, true, "12 weeks", "Strategy, Analytics, Presentation, Problem Solving", 1);
            
        System.out.println("✓ Created 12 diverse internship opportunities");
        System.out.println("✓ Internship data migration completed!");
    }
    
    private void createInternship(String title, String company, String location, String description,
                                String salary, String source, String externalUrl, boolean isRemote, 
                                boolean isPaid, String duration, String skills, int daysAgo) {
        Internship internship = new Internship();
        internship.setTitle(title);
        internship.setCompany(company);
        internship.setLocation(location);
        internship.setDescription(description);
        internship.setSalary(salary);
        internship.setSource(source);
        internship.setExternalUrl(externalUrl);
        internship.setPostedDate(LocalDateTime.now().minusDays(daysAgo));
        internship.setIsActive(true);
        internship.setIsRemote(isRemote);
        internship.setIsPaid(isPaid);
        internship.setDuration(duration);
        internship.setSkills(skills);
        
        internshipRepository.save(internship);
    }
}