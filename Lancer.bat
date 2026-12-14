@echo off
cd /d "%~dp0"
java -jar BibliOs.jar
if errorlevel 1 pause
