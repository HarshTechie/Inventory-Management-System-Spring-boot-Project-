@echo off
echo Starting Inventory Management System Integration...
echo.

echo Starting Backend Server...
start "Backend Server" cmd /k "cd Backend && mvn spring-boot:run"

echo Waiting for backend to start...
timeout /t 10 /nobreak > nul

echo Starting Frontend Development Server...
start "Frontend Server" cmd /k "cd Frontend && npm run dev"

echo.
echo Both servers are starting...
echo Backend: http://localhost:8080/api
echo Frontend: http://localhost:5173
echo.
echo Press any key to exit...
pause > nul
