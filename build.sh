#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# Project-local Java 17 runner.
#
# WHY THIS EXISTS:
#   This project needs Java 17. If your default JAVA_HOME points to another
#   version, this script sets Java 17 ONLY for the command you pass to it —
#   it does NOT change any system/global setting.
#   Adjust the JAVA_HOME path below to match your own JDK 17 install.
#
# HOW TO USE (from this project folder, in a bash terminal):
#   ./build.sh mvn -version          # check it reports Java 17
#   ./build.sh mvn spring-boot:run   # run our service
#   ./build.sh mvn clean package     # build a jar
# ---------------------------------------------------------------------------

export JAVA_HOME="/c/Program Files/Java/jdk-17"
export PATH="$JAVA_HOME/bin:$PATH"

# Run whatever command was passed to this script, now using Java 17.
exec "$@"
