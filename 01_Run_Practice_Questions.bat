@echo off
cd /d "%~dp0"
if not exist "db.properties" (
  copy "db.properties.example" "db.properties" >nul
  echo Created db.properties. Edit it and enter your MySQL password, then run again.
  pause
  exit /b
)
if not exist "lib\mysql-connector-j-*.jar" (
  echo Missing MySQL Connector/J. Copy mysql-connector-j-26.1.0.jar into lib.
  pause
  exit /b
)
if not exist out mkdir out
javac -cp "lib/*" -d out src\*.java
if errorlevel 1 (echo Compilation failed. & pause & exit /b)
java -cp "out;lib/*" PracticeMenu
pause
