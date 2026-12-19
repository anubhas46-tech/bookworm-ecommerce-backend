@echo off
set "JAVA_HOME=C:\Program Files\Microsoft\jdk-21.0.13.103-hotspot"
set "M2_HOME=C:\Users\AnubhaShrivastava\tools\apache-maven-3.9.9"
set "PATH=%JAVA_HOME%\bin;%M2_HOME%\bin;%PATH%"
"%M2_HOME%\bin\mvn.cmd" %*
