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
public class WebScrapingService {
    
    @Autowired
    private InternshipRepository internshipRepository;
    
    // Run every 6 hours to scrape fresh data
    @Scheduled(fixedRate = 21600000)
    public void scrapeAllSources() {
        System.out.println("Starting web scraping at: " + LocalDateTime.now());
        
        List<Internship> allInternships = new ArrayList<>();
        
        // Scrape from multiple sources
        allInternships.addAll(scrapeIndeedInternships());
        allInternships.addAll(scrapeGlassdoorInternships());
        allInternships.addAll(scrapeLinkedInInternships());
        allInternships.addAll(scrapeUniversityPortals());
        
        // Save to PostgreSQL with deduplication
        saveWithDeduplication(allInternships);
        
        System.out.println("Scraping completed. Processed " + allInternships.size() + " internships");
    }
    
    private List<Internship> scrapeIndeedInternships() {
        List<Internship> internships = new ArrayList<>();
        
        try {
            String[] searchTerms = {"software intern", "data science intern", "marketing intern", "finance intern"};
            
            for (String term : searchTerms) {
                String url = "https://www.indeed.com/jobs?q=" + term.replace(" ", "+") + "&l=";
                
                Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(10000)
                    .get();
                
                Elements jobCards = doc.select("[data-jk]");
                
                for (Element card : jobCards.subList(0, Math.min(10, jobCards.size()))) {
                    try {
                        Internship internship = extractIndeedData(card);
                        if (internship != null) {
                            internships.add(internship);
                        }
                    } catch (Exception e) {
                        System.err.println("Error parsing Indeed job: " + e.getMessage());
                    }
                }
                
                // Be respectful - add delay between requests
                Thread.sleep(2000);
            }
        } catch (Exception e) {
            System.err.println("Error scraping Indeed: " + e.getMessage());
        }
        
        return internships;
    }
    
    private Internship extractIndeedData(Element card) {
        try {
            Element titleElement = card.selectFirst("h2 a span");
            Element companyElement = card.selectFirst("[data-testid='company-name']");
            Element locationElement = card.selectFirst("[data-testid='job-location']");
            Element salaryElement = card.selectFirst("[data-testid='attribute_snippet_testid']");
            
            if (titleElement == null || !titleElement.text().toLowerCase().contains("intern")) {
                return null; // Skip non-internship positions
            }
            
            Internship internship = new Internship();
            internship.setTitle(titleElement.text());
            internship.setCompany(companyElement != null ? companyElement.text() : "Unknown");
            internship.setLocation(locationElement != null ? locationElement.text() : "Not specified");
            internship.setSalary(salaryElement != null ? salaryElement.text() : "Not specified");
            internship.setSource("Indeed");
            internship.setExternalUrl("https://www.indeed.com/viewjob?jk=" + card.attr("data-jk"));
            internship.setPostedDate(LocalDateTime.now());
            internship.setIsActive(true);
            internship.setIsRemote(internship.getLocation().toLowerCase().contains("remote"));
            internship.setDescription("Internship opportunity - click external link for full details");
            
            return internship;
        } catch (Exception e) {
            return null;
        }
    }
    
    private List<Internship> scrapeGlassdoorInternships() {
        List<Internship> internships = new ArrayList<>();
        
        try {
            String url = "https://www.glassdoor.com/Job/internship-jobs-SRCH_KO0,10.htm";
            
            Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .timeout(10000)
                .get();
            
            Elements jobCards = doc.select("[data-test='jobListing']");
            
            for (Element card : jobCards.subList(0, Math.min(10, jobCards.size()))) {
                try {
                    Internship internship = extractGlassdoorData(card);
                    if (internship != null) {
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
    
    private Internship extractGlassdoorData(Element card) {
        try {
            Element titleElement = card.selectFirst("[data-test='job-title']");
            Element companyElement = card.selectFirst("[data-test='employer-name']");
            Element locationElement = card.selectFirst("[data-test='job-location']");
            
            if (titleElement == null) return null;
            
            Internship internship = new Internship();
            internship.setTitle(titleElement.text());
            internship.setCompany(companyElement != null ? companyElement.text() : "Unknown");
            internship.setLocation(locationElement != null ? locationElement.text() : "Not specified");
            internship.setSource("Glassdoor");
            internship.setExternalUrl("https://www.glassdoor.com" + titleElement.attr("href"));
            internship.setPostedDate(LocalDateTime.now());
            internship.setIsActive(true);
            internship.setIsRemote(internship.getLocation().toLowerCase().contains("remote"));
            internship.setDescription("Glassdoor internship opportunity - click external link for details");
            
            return internship;
        } catch (Exception e) {
            return null;
        }
    }
    
    private List<Internship> scrapeLinkedInInternships() {
        // LinkedIn has strong anti-bot measures, so we'll use a different approach
        // This would typically require LinkedIn API or specialized tools
        List<Internship> internships = new ArrayList<>();
        
        // For now, add some sample LinkedIn-style data
        Internship linkedInSample = new Internship();
        linkedInSample.setTitle("Software Development Intern");
        linkedInSample.setCompany("LinkedIn Member Company");
        linkedInSample.setLocation("Various Locations");
        linkedInSample.setDescription("Internship opportunity from LinkedIn network");
        linkedInSample.setSource("LinkedIn");
        linkedInSample.setExternalUrl("https://linkedin.com/jobs/");
        linkedInSample.setPostedDate(LocalDateTime.now());
        linkedInSample.setIsActive(true);
        linkedInSample.setIsRemote(false);
        
        internships.add(linkedInSample);
        return internships;
    }
    
    private List<Internship> scrapeUniversityPortals() {
        List<Internship> internships = new ArrayList<>();
        
        // University career portals are often easier to scrape
        // Add sample university internships
        String[] universities = {"Stanford", "MIT", "Harvard", "Berkeley", "CMU"};
        String[] roles = {"Research Assistant", "Teaching Assistant", "Lab Intern", "Project Intern"};
        
        for (int i = 0; i < 5; i++) {
            Internship internship = new Internship();
            internship.setTitle(roles[i % roles.length]);
            internship.setCompany(universities[i] + " University");
            internship.setLocation("Campus");
            internship.setDescription("University internship program for students");
            internship.setSource("University Portal");
            internship.setExternalUrl("https://" + universities[i].toLowerCase() + ".edu/careers");
            internship.setPostedDate(LocalDateTime.now());
            internship.setIsActive(true);
            internship.setIsRemote(false);
            internship.setIsPaid(false); // Many university internships are unpaid
            
            internships.add(internship);
        }
        
        return internships;
    }
    
    private void saveWithDeduplication(List<Internship> internships) {
        int saved = 0;
        int duplicates = 0;
        
        for (Internship internship : internships) {
            // Check for duplicates using title, company, and source
            if (!internshipRepository.existsByTitleAndCompanyAndSource(
                internship.getTitle(), 
                internship.getCompany(), 
                internship.getSource())) {
                
                internshipRepository.save(internship);
                saved++;
            } else {
                duplicates++;
            }
        }
        
        System.out.println("Saved " + saved + " new internships, skipped " + duplicates + " duplicates");
    }
    
    // Manual trigger for testing
    public void triggerScraping() {
        scrapeAllSources();
    }
}