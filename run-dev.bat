@echo off
rem Menjalankan game langsung dari source (butuh JDK 17+ dan Maven).
cd /d "%~dp0"
mvn -q javafx:run
