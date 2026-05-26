
@echo off
set "TOMCAT_LIB=c:\xampp\tomcat\lib"
set "APP_LIB=c:\xampp\tomcat\webapps\Cafeterial_System_Distributed\WEB-INF\lib"
set "CP=%TOMCAT_LIB%\servlet-api.jar;%APP_LIB%\gson-2.10.1.jar;%APP_LIB%\mysql-connector-j-9.6.0.jar"
set "SRC=C:\Users\fila\Documents\NetBeansProjects\Cafeterial_System_Distributed\src\java"
set "BIN=c:\xampp\tomcat\webapps\Cafeterial_System_Distributed\WEB-INF\classes"

echo Compiling API Servlets...
"C:\Program Files\Java\jdk-17\bin\javac.exe" -cp "%CP%;%BIN%" -d "%BIN%" "%SRC%\com\cafeteria\api\*.java"

echo Compiling DBConnection...
"C:\Program Files\Java\jdk-17\bin\javac.exe" -cp "%CP%;%BIN%" -d "%BIN%" "%SRC%\com\campus\db\DBConnection.java"

echo Compiling Controllers...
"C:\Program Files\Java\jdk-17\bin\javac.exe" -cp "%CP%;%BIN%" -d "%BIN%" "%SRC%\com\cafeteria\controller\*.java"

echo Done.
