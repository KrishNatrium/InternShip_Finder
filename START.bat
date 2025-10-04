@echo off
echo Starting Internship Finder...

set MAVEN="C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.1.1.1\plugins\maven\lib\maven3\bin\mvn.cmd"

echo Building parent...
%MAVEN% -f parent-pom.xml -N clean install

echo Building common...
cd common
%MAVEN% clean install -DskipTests
cd ..

echo Starting Eureka...
start "Eureka" cmd /k "cd eureka-server && %MAVEN% spring-boot:run"

timeout /t 30

echo Starting Frontend...
start "Frontend" cmd /k "cd frontend && npm start"

echo Done! Wait 2 minutes then go to http://localhost:3000
pause