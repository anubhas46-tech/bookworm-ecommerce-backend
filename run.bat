@echo off
setlocal
REM Uses JAVA_HOME from the environment if set. Falls back to the local JDK 21 install on the author's machine.
if not defined JAVA_HOME if exist "C:\Program Files\Microsoft\jdk-21.0.13.103-hotspot" set "JAVA_HOME=C:\Program Files\Microsoft\jdk-21.0.13.103-hotspot"
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"

echo ========================================================
echo Starting E-Commerce Bookstore Backend (Spring Boot 3)
echo Java Version:
java -version
echo ========================================================

REM The Maven wrapper downloads Maven 3.9.9 on first run, so a separate Maven install is not needed.
call "%~dp0mvnw.cmd" spring-boot:run
