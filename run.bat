@echo off
<<<<<<< HEAD
REM Compile and run Emergency SOS (Stage 1). Needs JDK 11+ (javac must work).
=======
REM Compile and run Emergency SOS (MySQL + JDBC). Needs JDK 11+ (javac must work).
>>>>>>> 811bce5 (jdbc added)
REM cd /d "%~dp0" = go to the folder of this file (works even if the path has spaces)
cd /d "%~dp0"
if not exist out mkdir out
javac -d out -sourcepath src src\com\sos\Main.java
if errorlevel 1 (
  echo Compilation failed.
  pause
  exit /b 1
)
echo Starting server... open http://localhost:8080
<<<<<<< HEAD
java -cp out com.sos.Main
=======
java -cp "out;lib/*" com.sos.Main
>>>>>>> 811bce5 (jdbc added)
pause
