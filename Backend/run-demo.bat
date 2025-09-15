@echo off
echo ================================================
echo     Inventory Management System Demo
echo ================================================
echo.
echo This script demonstrates the Inventory Management System
echo.
echo Requirements:
echo - Java 17 or higher
echo - MySQL (optional - H2 will be used if MySQL unavailable)
echo.
echo Building the application...
call mvn clean package -DskipTests
echo.
echo Application built successfully!
echo.
echo Starting the application...
echo Default Admin Login:
echo Username: admin
echo Password: admin123
echo.
pause
java -jar target\inventory-management-system-1.0-SNAPSHOT.jar
