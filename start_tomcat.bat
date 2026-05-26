
@echo off
set "CATALINA_HOME=C:\xampp\tomcat"
set "JAVA_HOME=C:\Program Files\Java\jdk-17"
set "PATH=%JAVA_HOME%\bin;%PATH%"
cd /d "%CATALINA_HOME%\bin"
catalina.bat run
