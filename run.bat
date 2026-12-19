@echo off
setlocal
set "JAVA_HOME=C:\Program Files\Microsoft\jdk-21.0.13.103-hotspot"
set "M2_HOME=C:\Users\AnubhaShrivastava\tools\apache-maven-3.9.9"
set "PATH=%JAVA_HOME%\bin;%M2_HOME%\bin;%PATH%"

echo ========================================================
echo Starting E-Commerce Bookstore Backend (Spring Boot 3)
echo Java Version:
"%JAVA_HOME%\bin\java.exe" -version
echo ========================================================

"%M2_HOME%\bin\mvn.cmd" spring-boot:run
