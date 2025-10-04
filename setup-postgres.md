# PostgreSQL Setup for Internship Scraping

## 1. Install PostgreSQL

### Windows:
1. Download from: https://www.postgresql.org/download/windows/
2. Install with default settings
3. Remember the password you set for 'postgres' user

### Or use Docker:
```bash
docker run --name internship-postgres -e POSTGRES_PASSWORD=password123 -p 5432:5432 -d postgres:15
```

## 2. Create Database
```sql
-- Connect to PostgreSQL and run:
CREATE DATABASE internship_finder;
CREATE USER internship_user WITH PASSWORD 'password123';
GRANT ALL PRIVILEGES ON DATABASE internship_finder TO internship_user;
```

## 3. Update Application Configuration
Update `application.yml` in each service to use PostgreSQL instead of H2.

## 4. Benefits for Web Scraping:
- **Full-text search** across internship descriptions
- **JSON columns** for flexible scraped data
- **Indexing** for fast searches
- **Deduplication** queries to avoid duplicate internships
- **Scheduled jobs** to update data regularly