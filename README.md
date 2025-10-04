# Mini Internship Finder & Tracker for Students

A comprehensive Spring Boot application that automatically aggregates internship opportunities from multiple platforms (LinkedIn, Indeed, Cuvette, Unstop, etc.) into a single searchable interface, helping students discover and track their applications.

## Features

### 🎓 Student Features
- **Account Creation**: GitHub, LinkedIn, and portfolio integration
- **Internship Discovery**: Search aggregated internships from LinkedIn, Indeed, Cuvette, Unstop, etc.
- **Smart Filtering**: Advanced filters (#Remote, #FlexibleHours, etc.) across all sources
- **Application Tracking**: Manually track applications through Applied → Interview → Selected → Completed
- **External Links**: Direct links to original job postings for easy application
- **Dashboard**: Personal dashboard to manage all tracked applications
- **Profile Management**: Comprehensive student profiles with social links

### 🔄 Data Aggregation Features
- **Multi-Source Scraping**: Automated collection from major internship platforms
- **Data Deduplication**: Smart algorithms to merge duplicate postings
- **Real-Time Updates**: Continuous synchronization with external sources
- **Quality Control**: Automated data validation and cleaning

### 👨‍💼 Admin Features
- **Content Moderation**: Monitor and improve quality of aggregated data
- **Analytics Dashboard**: Track scraping performance and user activity
- **User Management**: Verify users, toggle account status
- **Data Quality Control**: Monitor scraping systems and data accuracy
- **Source Management**: Configure and monitor external data sources

### 🔧 Technical Features
- **JWT Authentication**: Secure authentication with role-based access
- **RESTful APIs**: Well-documented APIs with Swagger/OpenAPI
- **Database Integration**: JPA/Hibernate with H2 (dev) and MySQL support
- **Security**: Spring Security with CORS support
- **Validation**: Comprehensive input validation

## Tech Stack

- **Backend**: Spring Boot 3.2.0, Java 17
- **Security**: Spring Security, JWT
- **Database**: H2 (development), MySQL (production)
- **Documentation**: Swagger/OpenAPI 3
- **Build Tool**: Maven

## Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- MySQL (for production)

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd internship-tracker
   ```

2. **Run with H2 Database (Development)**
   ```bash
   mvn spring-boot:run
   ```

3. **Access the application**
   - API Base URL: `http://localhost:9080`
   - Swagger UI: `http://localhost:9080/swagger-ui.html`
   - Eureka Dashboard: `http://localhost:8761`
   - Individual service H2 consoles available on their respective ports

### Configuration

#### Database Configuration (MySQL)
Update `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/internship_tracker
    username: your_username
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver
  
  jpa:
    hibernate:
      ddl-auto: update
    database-platform: org.hibernate.dialect.MySQL8Dialect
```

#### JWT Configuration
Set environment variables:
```bash
export JWT_SECRET=your-secret-key-here
export MAIL_USERNAME=your-email@gmail.com
export MAIL_PASSWORD=your-app-password
```

## API Endpoints

### Authentication
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login

### Internships
- `GET /api/internships/public` - Get active internships (public)
- `GET /api/internships/search?keyword=java` - Search internships
- `GET /api/internships/filter?isRemote=true&isPaid=true` - Filter internships
- `POST /api/internships` - Create internship (Company/Admin)
- `GET /api/internships/my-internships` - Get company's internships

### Applications
- `POST /api/applications` - Apply for internship (Student)
- `GET /api/applications/my-applications` - Get student's applications
- `GET /api/applications/internship/{id}` - Get applications for internship
- `PUT /api/applications/{id}/status` - Update application status

### Admin
- `GET /api/admin/dashboard` - Admin dashboard statistics
- `GET /api/admin/users` - Get all users
- `GET /api/admin/internships/pending` - Get pending internships
- `PUT /api/admin/users/{id}/verify` - Verify user

## User Roles

### Student (`ROLE_STUDENT`)
- Search aggregated internships from multiple sources
- Track application status manually
- Update profile and portfolio links
- View comprehensive internship marketplace
- Access external application links

### Admin (`ROLE_ADMIN`)
- Full system access
- User management
- Aggregated content moderation
- Scraping system monitoring
- Analytics and reporting
- Data quality management

## Sample API Usage

### 1. Register a Student
```bash
curl -X POST http://localhost:9080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "password": "password123",
    "role": "STUDENT",
    "githubUrl": "https://github.com/johndoe",
    "linkedinUrl": "https://linkedin.com/in/johndoe"
  }'
```

### 2. Login
```bash
curl -X POST http://localhost:9080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john.doe@example.com",
    "password": "password123"
  }'
```

### 3. Search Internships
```bash
curl -X GET "http://localhost:9080/api/internships/search?keyword=java&page=0&size=10"
```

### 4. Track Application (with JWT token)
```bash
curl -X POST http://localhost:9080/api/applications \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "internshipId": 1,
    "status": "APPLIED",
    "notes": "Applied through LinkedIn, waiting for response",
    "externalUrl": "https://linkedin.com/jobs/view/123456"
  }'
```

## Development

### Running Tests
```bash
mvn test
```

### Building for Production
```bash
mvn clean package
java -jar target/internship-tracker-0.0.1-SNAPSHOT.jar
```

## Future Enhancements

- **AI Resume Parser**: Extract skills and experience from uploaded resumes
- **Smart Matching**: AI-powered internship recommendations
- **Peer Review System**: Student peer reviews with karma points
- **Notification System**: Email and in-app notifications
- **File Upload**: Resume and document upload functionality
- **Advanced Analytics**: Detailed reporting and insights

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support and questions, please open an issue in the GitHub repository.