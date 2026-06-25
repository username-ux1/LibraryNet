@echo off
cd /d "%~dp0"
java -cp bin librarynet.generator.DatasetGenerator
pause
