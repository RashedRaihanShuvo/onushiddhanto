# ============================================================
#  onushiddhanto — multi-stage build
#  Render / Koyeb friendly (single container, slim runtime).
# ============================================================

# ---- Build stage ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Cache dependencies first
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Build the application
COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ---- Runtime stage ----
FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app

# Run as a non-root user
RUN addgroup -S app && adduser -S app -G app
USER app

COPY --from=build /app/target/onushiddhanto-*.jar app.jar

ENV SERVER_PORT=8080
# Default to prod profile; override with SPRING_PROFILES_ACTIVE env var if needed.
ENV SPRING_PROFILES_ACTIVE=prod

EXPOSE 8080

# Exec form (not sh -c) so the JVM receives SIGTERM directly and shuts down cleanly.
# Keep heap small for Render free tier (512 MB RAM).
ENTRYPOINT ["java", "-Xms128m", "-Xmx384m", "-jar", "app.jar"]
