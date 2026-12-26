# =========================================================================
# Same two-stage build as hello-service:
#   Stage 1: Maven + JDK 17 compiles our code into a .jar
#   Stage 2: a small JRE image just runs that .jar
# =========================================================================

# ---------- Stage 1: BUILD ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# ---------- Stage 2: RUN ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/user-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
