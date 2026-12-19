$jdkBin = "C:\Program Files\Microsoft\jdk-21.0.13.103-hotspot\bin"
$mvnBin = "C:\Users\AnubhaShrivastava\tools\apache-maven-3.9.9\bin"
$env:JAVA_HOME = "C:\Program Files\Microsoft\jdk-21.0.13.103-hotspot"
$env:M2_HOME = "C:\Users\AnubhaShrivastava\tools\apache-maven-3.9.9"
$env:Path = "$jdkBin;$mvnBin;" + $env:Path

Write-Host "========================================================" -ForegroundColor Cyan
Write-Host "Starting E-Commerce Bookstore Backend (Spring Boot 3)" -ForegroundColor Green
Write-Host "========================================================" -ForegroundColor Cyan

mvn spring-boot:run
