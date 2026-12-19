# Uses JAVA_HOME from the environment if set. Falls back to the local JDK 21 install on the author's machine.
$localJdk = "C:\Program Files\Microsoft\jdk-21.0.13.103-hotspot"
if (-not $env:JAVA_HOME -and (Test-Path $localJdk)) { $env:JAVA_HOME = $localJdk }
if ($env:JAVA_HOME) { $env:Path = "$env:JAVA_HOME\bin;" + $env:Path }

Write-Host "========================================================" -ForegroundColor Cyan
Write-Host "Starting E-Commerce Bookstore Backend (Spring Boot 3)" -ForegroundColor Green
Write-Host "========================================================" -ForegroundColor Cyan

# The Maven wrapper downloads Maven 3.9.9 on first run, so a separate Maven install is not needed.
& "$PSScriptRoot\mvnw.cmd" spring-boot:run
