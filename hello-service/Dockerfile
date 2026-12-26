# =========================================================================
# A Dockerfile is a "recipe" that tells Docker how to package our service
# into an image. Docker runs these steps top-to-bottom.
#
# We use TWO stages (a common best practice):
#   Stage 1 ("build") : use Maven + JDK 17 to compile our code into a .jar
#   Stage 2 ("run")   : use a small Java runtime to actually run that .jar
# This keeps the final image small (it doesn't carry Maven or source code).
# =========================================================================

# ---------- Stage 1: BUILD the jar ----------
# Start FROM an image that already has Maven + Java 17 installed.
FROM maven:3.9-eclipse-temurin-17 AS build

# Set the working folder inside the image (like 'cd /app').
WORKDIR /app

# Copy our project files into the image.
COPY pom.xml .
COPY src ./src

# Run Maven to compile + package into a .jar (skip tests for speed here).
RUN mvn clean package -DskipTests

# ---------- Stage 2: RUN the jar ----------
# Start fresh FROM a small image that has ONLY the Java 17 runtime (no Maven).
FROM eclipse-temurin:17-jre

WORKDIR /app

# Copy just the built .jar from Stage 1 into this final image.
COPY --from=build /app/target/hello-service-0.0.1-SNAPSHOT.jar app.jar

# Tell Docker our service listens on port 8080 (documentation/hint).
EXPOSE 8080

# The command that runs when the container starts: launch our service.
ENTRYPOINT ["java", "-jar", "app.jar"]
