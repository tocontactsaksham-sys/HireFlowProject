# ── Stage 1: Build ───────────────────────────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
# Download dependencies first (cached as a separate layer)
RUN mvn dependency:go-offline -q
COPY src ./src
RUN mvn package -DskipTests -q

# ── Stage 2: Run ─────────────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Create uploads directory inside the container
RUN mkdir -p /app/uploads

COPY --from=builder /app/target/hireflow-1.0.0.jar app.jar

EXPOSE 8080

# Use prod profile; override env vars at runtime via docker-compose or k8s secrets
ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=prod", "app.jar"]
