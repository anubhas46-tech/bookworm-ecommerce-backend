#!/bin/sh
export JAVA_HOME="C:/Program Files/Microsoft/jdk-21.0.13.103-hotspot"
export M2_HOME="C:/Users/AnubhaShrivastava/tools/apache-maven-3.9.9"
export PATH="$JAVA_HOME/bin:$M2_HOME/bin:$PATH"
exec "$M2_HOME/bin/mvn" "$@"
