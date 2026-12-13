@echo off
cd /d "%~dp0"
call gradlew.bat build
if errorlevel 1 (echo. & echo BUILD FAILED - copy the red text above) else (echo. & echo DONE - your mod is in build\libs)
pause
