@echo off
setlocal enabledelayedexpansion

for /d %%D in ("C:\Program Files\Java\jdk*") do set "JAVA_HOME=%%D"
set "CATALINA_HOME=C:\apache-tomcat-11.0.29-windows-x64\apache-tomcat-11.0.29"
set "WEBAPP_DIR=%CATALINA_HOME%\webapps\CourseRegistration"

echo [1/4] Compiling Java source files...
powershell -NoProfile -Command "Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { '\"' + (.FullName -replace '\\','/') + '\"' } | Set-Content sources.txt"
"%JAVA_HOME%\bin\javac.exe" -cp "%CATALINA_HOME%\lib\servlet-api.jar;WebContent\WEB-INF\lib\*" -d build\WEB-INF\classes @sources.txt
del sources.txt
if %errorlevel% neq 0 (
    echo Compilation failed! Fix errors above.
    pause
    exit /b 1
)

echo [2/4] Copying hibernate.cfg.xml, WebContent, and deploying to Tomcat...
copy /Y src\hibernate.cfg.xml build\WEB-INF\classes\ >nul
xcopy /E /I /Y WebContent\* build\ >nul
if not exist "%WEBAPP_DIR%" mkdir "%WEBAPP_DIR%"
xcopy /E /I /Y build\* "%WEBAPP_DIR%\" >nul

echo [3/4] Starting Tomcat Server...
start "Tomcat Server" cmd /c ""%CATALINA_HOME%\bin\catalina.bat" run"

echo [4/4] Waiting 3 seconds for Tomcat to boot, then opening browser...
timeout /t 3 /nobreak >nul
start "" "http://localhost:8080/CourseRegistration/"

echo Done! Close the "Tomcat Server" window when you want to stop the server.
