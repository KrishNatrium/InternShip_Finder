# Design Document: AI-Powered Internship Matching System

## Overview

The AI-Powered Internship Matching System is designed as a sophisticated recommendation engine that leverages machine learning algorithms, user behavior analysis, and content-based filtering to intelligently match students with relevant internship opportunities. The system integrates seamlessly with the existing microservices architecture, adding new components for matching logic, user preferences, and recommendation analytics.

This system transforms the current manual search process into an intelligent, personalized experience that learns from user interactions and continuously improves recommendation accuracy. The design emphasizes scalability, real-time processing, and transparent explainability of recommendations.

## Architecture

### High-Level Architecture

```mermaid
graph TB
    subgraph "Client Layer"
        WEB[Web Frontend]
        MOBILE[Mobile App]
    end
    
    subgraph "API Gateway Layer"
        GATEWAY[API Gateway :9080]
    end
    
    subgraph "Core Services"
        AUTH[Auth Service :9081]
        USER[User Service :9082]
        INTERN[Internship Service :9083]
        APP[Application Service :9084]
    end
    
    subgraph "AI Matching System"
        MATCH[Matching Service :9087]
        PREF[Preference Service :9088]
        ANALYTICS[Analytics Service :9089]
    end
    
    subgraph "Data Layer"
        USERDB[(User Database)]
        INTERNDB[(Internship Database)]
        MATCHDB[(Matching Database)]
        CACHE[(Redis Cache)]
    end
    
    subgraph "ML Pipeline"
        FEATURE[Feature Extraction]
        MODEL[ML Models]
        TRAINING[Model Training]
    end
    
    WEB --> GATEWAY
    MOBILE --> GATEWAY
    GATEWAY --> AUTH
    GATEWAY --> USER
    GATEWAY --> INTERN
    GATEWAY --> APP
    GATEWAY --> MATCH
    GATEWAY --> PREF
    GATEWAY --> ANALYTICS
    
    MATCH --> USERDB
    MATCH --> INTERNDB
    MATCH --> MATCHDB
    MATCH --> CACHE
    MATCH --> FEATURE
    FEATURE --> MODEL
    MODEL --> TRAINING
    
    USER --> USERDB
    INTERN --> INTERNDB
    APP --> USERDB
```

### Service Architecture

The AI matching system introduces three new microservices:

1. **Matching Service (Port 9087)**: Core recommendation engine
2. **Preference Service (Port 9088)**: User preference management
3. **Analytics Service (Port 9089)**: Recommendation performance tracking

## Components and Interfaces

### 1. Matching Service (Port 9087)

**Responsibilities:**
- Generate personalized internship recommendations
- Calculate match scores and explanations
- Process user feedback and behavior data
- Coordinate with ML pipeline for model inference

**Key Endpoints:**
```
GET /api/v1/recommendations/{userId}?limit=20&refresh=false
POST /api/v1/recommendations/{userId}/feedback
GET /api/v1/recommendations/{userId}/explanation/{internshipId}
POST /api/v1/matching/batch-process
```

**Core Components:**
- **RecommendationEngine**: Orchestrates the matching process
- **ScoreCalculator**: Computes match percentages and confidence scores
- **ExplanationGenerator**: Creates human-readable match explanations
- **FeedbackProcessor**: Handles user feedback and model updates

### 2. Preference Service (Port 9088)

**Responsibilities:**
- Manage user preferences and constraints
- Handle preference updates and validation
- Provide preference-based filtering
- Track preference evolution over time

**Key Endpoints:**
```
GET /api/v1/preferences/{userId}
PUT /api/v1/preferences/{userId}
POST /api/v1/preferences/{userId}/discovery-mode
GET /api/v1/preferences/{userId}/constraints-analysis
```

**Core Components:**
- **PreferenceManager**: CRUD operations for user preferences
- **ConstraintValidator**: Validates preference combinations
- **DiscoveryModeHandler**: Manages exploration vs exploitation balance
- **PreferenceAnalyzer**: Analyzes preference impact on recommendations

### 3. Analytics Service (Port 9089)

**Responsibilities:**
- Track recommendation performance metrics
- Monitor user engagement and satisfaction
- Generate insights for algorithm improvement
- Provide administrative dashboards

**Key Endpoints:**
```
GET /api/v1/analytics/recommendations/performance
GET /api/v1/analytics/users/{userId}/engagement
POST /api/v1/analytics/events
GET /api/v1/analytics/admin/dashboard
```

## Data Models

### New Entity Models

#### UserPreference Entity
```java
@Entity
@Table(name = "user_preferences")
public class UserPreference {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @ElementCollection
    @CollectionTable(name = "preferred_locations")
    private Set<String> preferredLocations;
    
    @Column(name = "remote_only")
    private Boolean remoteOnly = false;
    
    @Column(name = "min_stipend")
    private BigDecimal minStipend;
    
    @Column(name = "max_duration_weeks")
    private Integer maxDurationWeeks;
    
    @ElementCollection
    @CollectionTable(name = "preferred_industries")
    private Set<String> preferredIndustries;
    
    @ElementCollection
    @CollectionTable(name = "preferred_skills")
    private Set<String> preferredSkills;
    
    @Column(name = "discovery_mode_enabled")
    private Boolean discoveryModeEnabled = false;
    
    @Column(name = "discovery_percentage")
    private Integer discoveryPercentage = 20;
    
    // Timestamps and other fields...
}
```

#### InternshipRecommendation Entity
```java
@Entity
@Table(name = "internship_recommendations")
public class InternshipRecommendation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "internship_id", nullable = false)
    private Long internshipId;
    
    @Column(name = "match_score")
    private Double matchScore;
    
    @Column(name = "confidence_score")
    private Double confidenceScore;
    
    @Column(name = "algorithm_version")
    private String algorithmVersion;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "recommendation_type")
    private RecommendationType type; // STANDARD, DISCOVERY, STRETCH
    
    @Column(name = "explanation_factors", columnDefinition = "JSON")
    private String explanationFactors;
    
    @Column(name = "is_viewed")
    private Boolean isViewed = false;
    
    @Column(name = "user_feedback")
    private String userFeedback; // RELEVANT, SOMEWHAT_RELEVANT, NOT_RELEVANT
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    // Additional fields...
}
```

#### UserSkill Entity
```java
@Entity
@Table(name = "user_skills")
public class UserSkill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "skill_name", nullable = false)
    private String skillName;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "proficiency_level")
    private ProficiencyLevel proficiencyLevel; // BEGINNER, INTERMEDIATE, ADVANCED, EXPERT
    
    @Column(name = "years_of_experience")
    private Double yearsOfExperience;
    
    @Column(name = "is_verified")
    private Boolean isVerified = false;
    
    @Column(name = "verification_source")
    private String verificationSource; // GITHUB, LINKEDIN, CERTIFICATE, SELF_REPORTED
    
    // Timestamps...
}
```

#### MatchingEvent Entity
```java
@Entity
@Table(name = "matching_events")
public class MatchingEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "internship_id")
    private Long internshipId;
    
    @Column(name = "recommendation_id")
    private Long recommendationId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "event_type")
    private EventType eventType; // VIEW, CLICK, APPLY, SAVE, SKIP, FEEDBACK
    
    @Column(name = "event_data", columnDefinition = "JSON")
    private String eventData;
    
    @Column(name = "session_id")
    private String sessionId;
    
    @Column(name = "timestamp")
    private LocalDateTime timestamp;
}
```

### Enhanced Existing Models

#### Extended User Model
```java
// Add to existing User entity
@OneToOne(mappedBy = "userId", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
private UserPreference preferences;

@OneToMany(mappedBy = "userId", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
private Set<UserSkill> skills = new HashSet<>();

@Column(name = "recommendation_opt_in")
private Boolean recommendationOptIn = true;

@Column(name = "last_recommendation_refresh")
private LocalDateTime lastRecommendationRefresh;
```

#### Extended Internship Model
```java
// Add to existing Internship entity
@ElementCollection
@CollectionTable(name = "internship_skills")
private Set<String> skillsRequired = new HashSet<>();

@Column(name = "experience_level")
private String experienceLevel; // ENTRY, INTERMEDIATE, SENIOR

@Column(name = "industry_category")
private String industryCategory;

@Column(name = "company_size")
private String companySize; // STARTUP, SMALL, MEDIUM, LARGE, ENTERPRISE

@Column(name = "work_environment")
private String workEnvironment; // REMOTE, HYBRID, ONSITE

@Column(name = "recommendation_score")
private Double averageRecommendationScore;
```

## Matching Algorithm Design

### 1. Multi-Factor Scoring System

The matching algorithm uses a weighted scoring system with the following factors:

```java
public class MatchingAlgorithm {
    private static final double SKILL_WEIGHT = 0.40;
    private static final double PREFERENCE_WEIGHT = 0.25;
    private static final double EXPERIENCE_WEIGHT = 0.15;
    private static final double BEHAVIORAL_WEIGHT = 0.10;
    private static final double CONTEXTUAL_WEIGHT = 0.10;
    
    public MatchScore calculateMatch(User user, Internship internship) {
        double skillScore = calculateSkillMatch(user.getSkills(), internship.getSkillsRequired());
        double preferenceScore = calculatePreferenceMatch(user.getPreferences(), internship);
        double experienceScore = calculateExperienceMatch(user, internship);
        double behavioralScore = calculateBehavioralMatch(user, internship);
        double contextualScore = calculateContextualMatch(user, internship);
        
        double totalScore = (skillScore * SKILL_WEIGHT) +
                           (preferenceScore * PREFERENCE_WEIGHT) +
                           (experienceScore * EXPERIENCE_WEIGHT) +
                           (behavioralScore * BEHAVIORAL_WEIGHT) +
                           (contextualScore * CONTEXTUAL_WEIGHT);
        
        return new MatchScore(totalScore, generateExplanation(...));
    }
}
```

### 2. Skill Matching Algorithm

```java
public double calculateSkillMatch(Set<UserSkill> userSkills, Set<String> requiredSkills) {
    if (requiredSkills.isEmpty()) return 0.7; // Default score for no requirements
    
    Set<String> userSkillNames = userSkills.stream()
        .map(UserSkill::getSkillName)
        .collect(Collectors.toSet());
    
    // Exact matches
    long exactMatches = requiredSkills.stream()
        .mapToLong(skill -> userSkillNames.contains(skill) ? 1 : 0)
        .sum();
    
    // Fuzzy matches (similar skills)
    long fuzzyMatches = requiredSkills.stream()
        .mapToLong(skill -> findSimilarSkills(skill, userSkillNames) ? 1 : 0)
        .sum();
    
    // Proficiency bonus
    double proficiencyBonus = calculateProficiencyBonus(userSkills, requiredSkills);
    
    double baseScore = (exactMatches * 1.0 + fuzzyMatches * 0.7) / requiredSkills.size();
    return Math.min(1.0, baseScore + proficiencyBonus);
}
```

### 3. Preference Matching

```java
public double calculatePreferenceMatch(UserPreference preferences, Internship internship) {
    double score = 1.0;
    
    // Location preference
    if (preferences.getRemoteOnly() && !internship.getIsRemote()) {
        return 0.0; // Hard constraint
    }
    
    if (!preferences.getPreferredLocations().isEmpty()) {
        boolean locationMatch = preferences.getPreferredLocations().contains(internship.getLocation()) 
                               || internship.getIsRemote();
        if (!locationMatch) score *= 0.6;
    }
    
    // Stipend preference
    if (preferences.getMinStipend() != null && internship.getStipend() != null) {
        if (internship.getStipend().compareTo(preferences.getMinStipend()) < 0) {
            score *= 0.7;
        }
    }
    
    // Duration preference
    if (preferences.getMaxDurationWeeks() != null && internship.getDurationWeeks() != null) {
        if (internship.getDurationWeeks() > preferences.getMaxDurationWeeks()) {
            score *= 0.8;
        }
    }
    
    return score;
}
```

### 4. Behavioral Learning

```java
@Service
public class BehavioralLearningService {
    
    public void processUserInteraction(Long userId, Long internshipId, EventType eventType) {
        MatchingEvent event = new MatchingEvent();
        event.setUserId(userId);
        event.setInternshipId(internshipId);
        event.setEventType(eventType);
        event.setTimestamp(LocalDateTime.now());
        
        matchingEventRepository.save(event);
        
        // Update user behavior profile
        updateBehaviorProfile(userId, internshipId, eventType);
        
        // Trigger model retraining if needed
        if (shouldRetrain(userId)) {
            scheduleModelRetraining(userId);
        }
    }
    
    private void updateBehaviorProfile(Long userId, Long internshipId, EventType eventType) {
        // Update user's implicit preferences based on interactions
        // This feeds into the behavioral scoring component
    }
}
```

## Error Handling

### 1. Graceful Degradation

```java
@Service
public class RecommendationService {
    
    public List<InternshipRecommendation> getRecommendations(Long userId, int limit) {
        try {
            // Try AI-powered recommendations first
            return aiRecommendationEngine.generateRecommendations(userId, limit);
        } catch (ModelUnavailableException e) {
            log.warn("AI model unavailable, falling back to rule-based recommendations", e);
            return ruleBasedRecommendationEngine.generateRecommendations(userId, limit);
        } catch (Exception e) {
            log.error("Recommendation generation failed, using popularity-based fallback", e);
            return popularityBasedRecommendationEngine.getPopularInternships(limit);
        }
    }
}
```

### 2. Data Quality Handling

```java
@Component
public class DataQualityValidator {
    
    public ValidationResult validateUserProfile(User user) {
        ValidationResult result = new ValidationResult();
        
        if (user.getSkills().isEmpty()) {
            result.addWarning("No skills provided - recommendations may be less accurate");
        }
        
        if (user.getPreferences() == null) {
            result.addWarning("No preferences set - using default preferences");
            createDefaultPreferences(user);
        }
        
        return result;
    }
}
```

## Testing Strategy

### 1. Unit Testing

```java
@ExtendWith(MockitoExtension.class)
class MatchingAlgorithmTest {
    
    @Mock
    private SkillMatchingService skillMatchingService;
    
    @InjectMocks
    private MatchingAlgorithm matchingAlgorithm;
    
    @Test
    void shouldCalculateCorrectMatchScore() {
        // Given
        User user = createTestUser();
        Internship internship = createTestInternship();
        when(skillMatchingService.calculateSkillMatch(any(), any())).thenReturn(0.8);
        
        // When
        MatchScore result = matchingAlgorithm.calculateMatch(user, internship);
        
        // Then
        assertThat(result.getScore()).isBetween(0.0, 1.0);
        assertThat(result.getExplanation()).isNotEmpty();
    }
}
```

### 2. Integration Testing

```java
@SpringBootTest
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "matching.algorithm.version=test"
})
class RecommendationIntegrationTest {
    
    @Test
    void shouldGenerateRecommendationsEndToEnd() {
        // Test complete recommendation flow
        // from user profile to final recommendations
    }
}
```

### 3. Performance Testing

```java
@Test
void shouldGenerateRecommendationsWithinTimeLimit() {
    StopWatch stopWatch = new StopWatch();
    stopWatch.start();
    
    List<InternshipRecommendation> recommendations = 
        recommendationService.getRecommendations(userId, 20);
    
    stopWatch.stop();
    
    assertThat(stopWatch.getTotalTimeMillis()).isLessThan(500); // 500ms SLA
    assertThat(recommendations).hasSize(20);
}
```

### 4. A/B Testing Framework

```java
@Service
public class ABTestingService {
    
    public List<InternshipRecommendation> getRecommendations(Long userId, int limit) {
        String experimentGroup = determineExperimentGroup(userId);
        
        switch (experimentGroup) {
            case "CONTROL":
                return controlAlgorithm.generateRecommendations(userId, limit);
            case "VARIANT_A":
                return variantAAlgorithm.generateRecommendations(userId, limit);
            case "VARIANT_B":
                return variantBAlgorithm.generateRecommendations(userId, limit);
            default:
                return controlAlgorithm.generateRecommendations(userId, limit);
        }
    }
}
```

## Performance Considerations

### 1. Caching Strategy

```java
@Service
public class CachedRecommendationService {
    
    @Cacheable(value = "recommendations", key = "#userId + '_' + #limit")
    public List<InternshipRecommendation> getRecommendations(Long userId, int limit) {
        return recommendationEngine.generateRecommendations(userId, limit);
    }
    
    @CacheEvict(value = "recommendations", key = "#userId + '_*'")
    public void invalidateUserRecommendations(Long userId) {
        // Cache invalidation when user profile changes
    }
}
```

### 2. Asynchronous Processing

```java
@Service
public class AsyncRecommendationService {
    
    @Async("recommendationExecutor")
    public CompletableFuture<Void> precomputeRecommendations(Long userId) {
        List<InternshipRecommendation> recommendations = 
            recommendationEngine.generateRecommendations(userId, 50);
        
        cacheService.storeRecommendations(userId, recommendations);
        return CompletableFuture.completedFuture(null);
    }
}
```

### 3. Database Optimization

```sql
-- Indexes for performance
CREATE INDEX idx_user_skills_user_id ON user_skills(user_id);
CREATE INDEX idx_internship_recommendations_user_id ON internship_recommendations(user_id);
CREATE INDEX idx_internship_recommendations_created_at ON internship_recommendations(created_at);
CREATE INDEX idx_matching_events_user_id_timestamp ON matching_events(user_id, timestamp);

-- Composite indexes for complex queries
CREATE INDEX idx_recommendations_user_score ON internship_recommendations(user_id, match_score DESC);
CREATE INDEX idx_internships_skills_location ON internships(location, is_remote) INCLUDE (required_skills);
```

## Security Considerations

### 1. Data Privacy

```java
@Entity
public class UserPreference {
    @Column(name = "data_sharing_consent")
    private Boolean dataSharingConsent = false;
    
    @Column(name = "analytics_opt_in")
    private Boolean analyticsOptIn = true;
    
    @Column(name = "recommendation_opt_in")
    private Boolean recommendationOptIn = true;
}
```

### 2. Algorithm Transparency

```java
@RestController
public class RecommendationExplanationController {
    
    @GetMapping("/api/v1/recommendations/{userId}/explanation/{internshipId}")
    public ResponseEntity<RecommendationExplanation> getExplanation(
            @PathVariable Long userId, 
            @PathVariable Long internshipId) {
        
        // Provide transparent explanation of why internship was recommended
        RecommendationExplanation explanation = 
            explanationService.generateExplanation(userId, internshipId);
        
        return ResponseEntity.ok(explanation);
    }
}
```

This design provides a comprehensive, scalable, and maintainable AI-powered matching system that integrates seamlessly with your existing microservices architecture while delivering intelligent, personalized internship recommendations to students.