@echo off
setlocal

call "%~dp0compile.bat"
if errorlevel 1 exit /b %errorlevel%

java -cp "%~dp0build\classes;%~dp0lib\*" com.indus.bunksafenavigator.BunkSafeNavigatorApp
