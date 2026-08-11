@echo off
cd /d "%~dp0"

REM Load environment variables from .env file
for /f "usebackq tokens=1,* delims==" %%A in (".env") do (
    if not "%%A"=="" if not "%%A:~0,1%"=="#" (
        set "%%A=%%B"
    )
)

REM Start Spring Boot
call mvnw.cmd spring-boot:run
