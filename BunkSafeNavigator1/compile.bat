@echo off
setlocal

set ROOT=%~dp0
if not exist "%ROOT%build\classes" mkdir "%ROOT%build\classes"

dir /s /b "%ROOT%src\*.java" > "%ROOT%build\sources.list"
javac -cp "%ROOT%lib\*" -d "%ROOT%build\classes" @"%ROOT%build\sources.list"
if errorlevel 1 exit /b %errorlevel%

echo Build complete.
