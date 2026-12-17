@echo off
cd /d "%~dp0"
echo Starting THIS AltaStore project on port 8081.
echo Store: http://localhost:8081/
echo Admin: http://localhost:8081/admin
call mvnw.cmd clean spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
pause
