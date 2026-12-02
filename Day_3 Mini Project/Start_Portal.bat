@echo off
set "JAVA_HOME=C:\Program Files\Java\jdk-25"
set "CATALINA_HOME=C:\apache-tomcat-11.0.29-windows-x64\apache-tomcat-11.0.29"
echo Starting Apache Tomcat for TCET Student Portal...
start "" "%CATALINA_HOME%\bin\startup.bat"
timeout /t 4 /nobreak >nul
start "" "http://localhost:8080/StudentPortal/"
