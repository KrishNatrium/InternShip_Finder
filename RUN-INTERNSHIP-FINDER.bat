@echo off
title Internship Finder - Complete System
color 0A
echo.
echo  ██╗███╗   ██╗████████╗███████╗██████╗ ███╗   ██╗███████╗██╗  ██╗██╗██████╗ 
echo  ██║████╗  ██║╚══██╔══╝██╔════╝██╔══██╗████╗  ██║██╔════╝██║  ██║██║██╔══██╗
echo  ██║██╔██╗ ██║   ██║   █████╗  ██████╔╝██╔██╗ ██║███████╗███████║██║██████╔╝
echo  ██║██║╚██╗██║   ██║   ██╔══╝  ██╔══██╗██║╚██╗██║╚════██║██╔══██║██║██╔═══╝ 
echo  ██║██║ ╚████║   ██║   ███████╗██║  ██║██║ ╚████║███████║██║  ██║██║██║     
echo  ╚═╝╚═╝  ╚═══╝   ╚═╝   ╚══════╝╚═╝  ╚═╝╚═╝  ╚═══╝╚══════╝╚═╝  ╚═╝╚═╝╚═╝     
echo.
echo                    ███████╗██╗███╗   ██╗██████╗ ███████╗██████╗ 
echo                    ██╔════╝██║████╗  ██║██╔══██╗██╔════╝██╔══██╗
echo                    █████╗  ██║██╔██╗ ██║██║  ██║█████╗  ██████╔╝
echo                    ██╔══╝  ██║██║╚██╗██║██║  ██║██╔══╝  ██╔══██╗
echo                    ██║     ██║██║ ╚████║██████╔╝███████╗██║  ██║
echo                    ╚═╝     ╚═╝╚═╝  ╚═══╝╚═════╝ ╚══════╝╚═╝  ╚═╝
echo.
echo ================================================================================
echo                        COMPLETE INTERNSHIP FINDER SYSTEM
echo ================================================================================
echo.

set MAVEN="C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.1.1.1\plugins\maven\lib\maven3\bin\mvn.cmd"

echo [1/6] Cleaning up existing processes...
taskkill /f /im java.exe >nul 2>&1
taskkill /f /im node.exe >nul 2>&1
echo      ✓ Processes cleaned

echo.
echo [2/6] Building all services...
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

echo      Building Auth Service...
cd auth-service && %MAVEN% clean package -DskipTests -q && cd ..
echo      ✓ Auth Service built

echo      Building Internship Service...
cd internship-service && %MAVEN% clean package -DskipTests -q && cd ..
echo      ✓ Internship Service built

echo      Building Application Service...
cd application-service && %MAVEN% clean package -DskipTests -q && cd ..
echo      ✓ Application Service built

echo.
echo [3/6] Starting Eureka Server (Service Registry)...
start "Eureka Server" cmd /k "title Eureka Server && echo EUREKA SERVER STARTING... && cd eureka-server && %MAVEN% spring-boot:run"
echo      ✓ Eureka Server starting...
echo      Waiting 40 seconds for Eureka to initialize...
timeout /t 40 /nobreak >nul

echo.
echo [4/6] Starting API Gateway...
start "API Gateway" cmd /k "title API Gateway && echo API GATEWAY STARTING... && cd api-gateway && %MAVEN% spring-boot:run"
echo      ✓ API Gateway starting...
echo      Waiting 25 seconds for Gateway to initialize...
timeout /t 25 /nobreak >nul

echo.
echo [5/6] Starting Backend Services...
echo      Starting Auth Service...
start "Auth Service" cmd /k "title Auth Service && echo AUTH SERVICE STARTING... && cd auth-service && %MAVEN% spring-boot:run"
timeout /t 20 /nobreak >nul

echo      Starting Internship Service...
start "Internship Service" cmd /k "title Internship Service && echo INTERNSHIP SERVICE STARTING... && cd internship-service && %MAVEN% spring-boot:run"
timeout /t 20 /nobreak >nul

echo      Starting Application Service...
start "Application Service" cmd /k "title Application Service && echo APPLICATION SERVICE STARTING... && cd application-service && %MAVEN% spring-boot:run"
timeout /t 15 /nobreak >nul

echo.
echo [6/6] Starting Frontend Application...
start "Frontend" cmd /k "title Frontend App && echo FRONTEND STARTING... && cd frontend && npm start"
echo      ✓ Frontend starting...

echo.
echo ================================================================================
echo                           🎉 SYSTEM STARTUP COMPLETE! 🎉
echo ================================================================================
echo.
echo ⏰ Please wait 3-4 minutes for all services to fully initialize...
echo.
echo 🌐 ACCESS POINTS:
echo    Frontend Application: http://localhost:3000
echo    Eureka Dashboard:     http://localhost:8761
echo    API Gateway:          http://localhost:9080
echo.
echo 👤 DEFAULT LOGIN ACCOUNTS:
echo    Admin:   admin@internshipfinder.com   /  admin123
echo    Student: student@example.com          /  student123
echo.
echo 📋 FEATURES AVAILABLE:
echo    ✓ Browse 5 sample internships (Google, Microsoft, Meta, Amazon, Spotify)
echo    ✓ Search and filter internships
echo    ✓ Track your applications
echo    ✓ User authentication and profiles
echo    ✓ Real-time data aggregation
echo.
echo 🚀 GETTING STARTED:
echo    1. Wait for all services to start (3-4 minutes)
echo    2. Open http://localhost:3000 in your browser
echo    3. Login with admin@internshipfinder.com / admin123
echo    4. Browse internships and start tracking applications!
echo.
echo ================================================================================
echo Press any key to close this window (services will continue running)...
pause >nul