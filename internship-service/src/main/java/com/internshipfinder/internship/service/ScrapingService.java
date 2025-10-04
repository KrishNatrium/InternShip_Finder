package com.internshipfinder.internship.service;

import com.internshipfinder.internship.model.Internship;
import com.internshipfinder.internship.repository.InternshipRepository;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ScrapingService {
    
    @Autowired
    private InternshipRepository internshipRepository;
    
    // Run every 6 hours (disabled for now - manual trigger only)
    // @Scheduled(fixedRate = 21600000)
    public void scrapeInternships() {
        System.out.println("Starting internship scraping...");
        
        List<Internship> newInternships = new ArrayList<>();
        
        // Scrape from multiple sources
        newInternships.addAll(scrapeIndeedInternships());
        newInternships.addAll(scrapeGlassdoorInternships());
        newInternships.addAll(scrapeUniversityInternships());
        
        // Save new internships
        for (Internship internship : newInternships) {
            if (!internshipExists(internship)) {
                internshipRepository.save(internship);
                System.out.println("Saved new internship: " + internship.getTitle());
            }
        }
        
        System.out.println("Scraping completed. Found " + newInternships.size() + " internships.");
    }
    
    private List<Internship> scrapeIndeedInternships() {
        List<Internship> internships = new ArrayList<>();
        
        try {
            // Indeed search for internships
            String url = "https://www.indeed.com/jobs?q=internship&l=";
            Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .get();
            
            Elements jobCards = doc.select("[data-jk]");
            
            for (Element card : jobCards) {
                try {
                    Internship internship = new Internship();
                    
                    // Extract job details
                    Element titleElement = card.selectFirst("h2 a span");
                    Element companyElement = card.selectFirst("[data-testid='company-name']");
                    Element locationElement = card.selectFirst("[data-testid='job-location']");
                    Element salaryElement = card.selectFirst("[data-testid='attribute_snippet_testid']");
                    
                    if (titleElement != null) {
                        internship.setTitle(titleElement.text());
                        internship.setCompany(companyElement != null ? companyElement.text() : "Unknown");
                        internship.setLocation(locationElement != null ? locationElement.text() : "Remote");
                        internship.setDescription("Internship opportunity - click link for full details");
                        internship.setSalary(salaryElement != null ? salaryElement.text() : "Not specified");
                        internship.setSource("Indeed");
                        internship.setExternalUrl("https://www.indeed.com/viewjob?jk=" + card.attr("data-jk"));
                        internship.setPostedDate(LocalDateTime.now());
                        internship.setIsActive(true);
                        internship.setIsRemote(internship.getLocation().toLowerCase().contains("remote"));
                        
                        internships.add(internship);
                    }
                } catch (Exception e) {
                    System.err.println("Error parsing Indeed job: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.err.println("Error scraping Indeed: " + e.getMessage());
        }
        
        return internships;
    }
    
    private List<Internship> scrapeGlassdoorInternships() {
        List<Internship> internships = new ArrayList<>();
        
        try {
            // Glassdoor internship search
            String url = "https://www.glassdoor.com/Job/internship-jobs-SRCH_KO0,10.htm";
            Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .get();
            
            Elements jobCards = doc.select("[data-test='jobListing']");
            
            for (Element card : jobCards) {
                try {
                    Internship internship = new Internship();
                    
                    Element titleElement = card.selectFirst("[data-test='job-title']");
                    Element companyElement = card.selectFirst("[data-test='employer-name']");
                    Element locationElement = card.selectFirst("[data-test='job-location']");
                    
                    if (titleElement != null) {
                        internship.setTitle(titleElement.text());
                        internship.setCompany(companyElement != null ? companyElement.text() : "Unknown");
                        internship.setLocation(locationElement != null ? locationElement.text() : "Remote");
                        internship.setDescription("Internship opportunity from Glassdoor - click link for details");
                        internship.setSource("Glassdoor");
                        internship.setExternalUrl("https://www.glassdoor.com" + titleElement.attr("href"));
                        internship.setPostedDate(LocalDateTime.now());
                        internship.setIsActive(true);
                        internship.setIsRemote(internship.getLocation().toLowerCase().contains("remote"));
                        
                        internships.add(internship);
                    }
                } catch (Exception e) {
                    System.err.println("Error parsing Glassdoor job: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.err.println("Error scraping Glassdoor: " + e.getMessage());
        }
        
        return internships;
    }
    
    private List<Internship> scrapeUniversityInternships() {
        List<Internship> internships = new ArrayList<>();
        
        // Add sample university internships for demo
        Internship sample1 = new Internship();
        sample1.setTitle("Software Engineering Intern");
        sample1.setCompany("Tech University Career Center");
        sample1.setLocation("Various Locations");
        sample1.setDescription("Software engineering internship opportunities from university partnerships");
        sample1.setSource("University Portal");
        sample1.setExternalUrl("https://university-careers.edu/internships");
        sample1.setPostedDate(LocalDateTime.now());
        sample1.setIsActive(true);
        sample1.setIsRemote(false);
        internships.add(sample1);
        
        Internship sample2 = new Internship();
        sample2.setTitle("Data Science Intern");
        sample2.setCompany("Research Institute");
        sample2.setLocation("Remote");
        sample2.setDescription("Data science and analytics internship with research focus");
        sample2.setSource("University Portal");
        sample2.setExternalUrl("https://research-institute.edu/internships");
        sample2.setPostedDate(LocalDateTime.now());
        sample2.setIsActive(true);
        sample2.setIsRemote(true);
        internships.add(sample2);
        
        return internships;
    }
    
    private boolean internshipExists(Internship internship) {
        return internshipRepository.existsByTitleAndCompanyAndSource(
            internship.getTitle(), 
            internship.getCompany(), 
            internship.getSource()
        );
    }
    
    // Manual trigger for testing
    public void triggerScraping() {
        scrapeInternships();
    }
}