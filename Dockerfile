# Multi-stage Dockerfile for SentinelLog Pro

# Stage 1: Build the JAR using Maven with Temurin Java 21
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /build

# Copy pom.xml and source code
COPY pom.xml .
COPY src ./src

# Build production JAR (skip tests during container build if desired, or let mvn clean package run)
RUN mvn clean package -DskipTests

# Stage 2: Run the application on Alpine JRE 21
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Create non-root user for security best practices
RUN addgroup -S sentinellog && adduser -S sentinellog -G sentinellog

# Copy compiled JAR from builder stage
COPY --from=builder /build/target/sentinellog-pro-0.1.0-SNAPSHOT.jar app.jar

# Set ownership
RUN chown -R sentinellog:sentinellog /app

USER sentinellog

# Expose port (Cloud providers set PORT env var)
EXPOSE 8080

# Run with production profile and support PORT environment variable
ENTRYPOINT ["java", "-Dspring.profiles.active=prod", "-Dserver.port=${PORT:8080}", "-jar", "app.jar"]
