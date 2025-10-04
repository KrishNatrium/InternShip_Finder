@echo off
echo Testing Internship Finder App...
echo.
echo Killing any existing processes...
taskkill /f /im node.exe >nul 2>&1

echo Starting frontend...
cd frontend
start "Internship Finder" cmd /k "npm start"

echo.
echo ===============================================
echo   INTERNSHIP FINDER - READY TO TEST
echo ===============================================
echo.
echo Wait for "Compiled successfully!" message
echo Then open: http://localhost:3000
echo.
echo LOGIN CREDENTIALS:
echo   Admin: admin@internshipfinder.com / admin123
echo   Student: student@example.com / student123
echo.
echo FEATURES TO TEST:
echo   ✓ User Registration & Login
echo   ✓ Browse 5 Sample Internships
echo   ✓ Search by Keywords
echo   ✓ Filter by Remote/Location
echo   ✓ Track Applications
echo.
echo Press any key to close this window...
pause >nul