# =========================================================================
# Multi-stage Dockerfile for E-Commerce Bookstore Backend
# Compliant with IBM Container Security Guidelines (Red Hat UBI & Non-Root)
# =========================================================================

# Stage 1: Build & Package with Maven on Red Hat UBI 9
FROM registry.redhat.io/ubi9/openjdk-21:latest AS builder

WORKDIR /build

# Copy Maven descriptor and source code
COPY pom.xml .
COPY src ./src

# Build JAR package skipping tests for fast image assembly
RUN mvn clean package -DskipTests

# Stage 2: Minimal Runtime Image
FROM registry.redhat.io/ubi9/openjdk-21-runtime:latest

# Create non-root user and group (1001)
USER root
RUN useradd -m -u 1001 appuser && \
    mkdir -p /app && \
    chown -R appuser:appuser /app

WORKDIR /app

# Copy JAR from builder stage
COPY --from=builder --chown=appuser:appuser /build/target/ecommerce-bookstore-backend-1.0.0.jar /app/app.jar

# Switch to non-root user
USER 1001

# Expose internal application port
EXPOSE 8080

# Environment variables
ENV SERVER_PORT=8080 \
    SPRING_PROFILES_ACTIVE=postgres

# Run application
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
