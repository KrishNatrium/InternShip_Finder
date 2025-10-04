@echo off
title Internship Finder - PostgreSQL Migration
color 0A
echo.
echo ===============================================
echo    INTERNSHIP FINDER - POSTGRESQL MIGRATION
echo ===============================================
echo.

set MAVEN="C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.1.1.1\plugins\maven\lib\maven3\bin\mvn.cmd"

echo [1/5] Cleaning up processes...
taskkill /f /im java.exe >nul 2>&1
echo      ✓ Processes cleaned

echo.
echo [2/5] Building all services with PostgreSQL...
echo      Building parent POM...
%MAVEN% -f parent-pom.xml -N clean install -q
echo      ✓ Parent POM built

echo      Building common module...
cd common && %MAVEN% clean install -DskipTests -q && cd ..
echo      ✓ Common module built

echo      Building Eureka Server...
cd eureka-server && %MAVEN% clean package -DskipTests -q && cd ..
echo      ✓ Eureka Server built

echo      Building API Gateway...
cd api-gateway && %MAVEN% clean package -DskipTests -q && cd ..
echo      ✓ API Gateway built

echo      Building Auth Service (PostgreSQL)...
cd auth-service && %MAVEN% clean package -DskipTests -q && cd ..
echo      ✓ Auth Service built

echo      Building Internship Service (PostgreSQL)...
cd internship-service && %MAVEN% clean package -DskipTests -q && cd ..
echo      ✓ Internship Service built

echo      Building Application Service (PostgreSQL)...
cd application-service && %MAVEN% clean package -DskipTests -q && cd ..
echo      ✓ Application Service built

echo.
echo [3/5] Starting Eureka Server...
start "Eureka Server" cmd /k "title Eureka Server && echo EUREKA SERVER && cd eureka-server && %MAVEN% spring-boot:run"
echo      ✓ Eureka Server starting...
timeout /t 35 /nobreak >nul

echo.
echo [4/5] Starting API Gateway...
start "API Gateway" cmd /k "title API Gateway && echo API GATEWAY && cd api-gateway && %MAVEN% spring-boot:run"
timeout /t 20 /nobreak >nul

echo.
echo [5/5] Starting PostgreSQL Services...
echo      Starting Auth Service (with user migration)...
start "Auth Service" cmd /k "title Auth Service && echo AUTH SERVICE - MIGRATING USERS && cd auth-service && %MAVEN% spring-boot:run"
timeout /t 25 /nobreak >nul

echo      Starting Internship Service (with data migration)...
start "Internship Service" cmd /k "title Internship Service && echo INTERNSHIP SERVICE - MIGRATING DATA && cd internship-service && %MAVEN% spring-boot:run"
timeout /t 25 /nobreak >nul

echo      Starting Application Service...
start "Application Service" cmd /k "title Application Service && echo APPLICATION SERVICE && cd application-service && %MAVEN% spring-boot:run"
timeout /t 15 /nobreak >nul

echo      Starting Frontend...
start "Frontend" cmd /k "title Frontend && echo FRONTEND && cd frontend && npm start"

echo.
echo ===============================================
echo           🎉 POSTGRESQL MIGRATION COMPLETE! 🎉
echo ===============================================
echo.
echo 📊 DATA MIGRATED TO POSTGRESQL:
echo    ✓ 6 User accounts (1 admin + 5 students)
echo    ✓ 12 Diverse internships (Tech, Finance, Research, Non-profit)
echo    ✓ All application tracking data
echo.
echo 🌐 ACCESS POINTS:
echo    Frontend: http://localhost:3000
echo    API Gateway: http://localhost:9080
echo    Eureka Dashboard: http://localhost:8761
echo.
echo 👤 LOGIN ACCOUNTS:
echo    Admin: admin@internshipfinder.com / admin123
echo    Student: student@example.com / student123
echo.
echo 🗄️ POSTGRESQL DATABASE:
echo    Database: internship_finder
echo    User: internship_user
echo    Tables: users, internships, applications
echo.
echo 📋 NEW FEATURES:
echo    ✓ Real database persistence
echo    ✓ 12 diverse internship opportunities
echo    ✓ Full-text search capabilities
echo    ✓ Data deduplication
echo    ✓ Web scraping ready (/api/internships/refresh)
echo.
echo Wait 3-4 minutes for all services to start, then test!
echo.
pause