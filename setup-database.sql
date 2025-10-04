-- PostgreSQL Database Setup for Internship Finder
-- Run this after installing PostgreSQL

-- Create database
CREATE DATABASE internship_finder;

-- Create user
CREATE USER internship_user WITH PASSWORD 'password123';

-- Grant privileges
GRANT ALL PRIVILEGES ON DATABASE internship_finder TO internship_user;

-- Connect to the new database and create extensions
\c internship_finder;

-- Enable full-text search
CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- Create indexes for better search performance
-- (These will be created automatically by Hibernate, but you can add custom ones)

-- Example custom indexes for better search:
-- CREATE INDEX idx_internships_title_search ON internships USING gin(to_tsvector('english', title));
-- CREATE INDEX idx_internships_description_search ON internships USING gin(to_tsvector('english', description));
-- CREATE INDEX idx_internships_company_search ON internships USING gin(to_tsvector('english', company));

-- Grant schema permissions
GRANT ALL ON SCHEMA public TO internship_user;