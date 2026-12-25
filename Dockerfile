# Stage 1: Build Spring Boot JAR with Maven and JDK 17
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Cache dependencies first
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Copy source and package JAR
COPY src ./src
RUN mvn -B -DskipTests package

# Stage 2: Lightweight JRE 17 runtime tuned for free-tier 512 MB RAM containers
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Create non-root user
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

COPY --from=build /app/target/*.jar app.jar
RUN chown appuser:appgroup app.jar
USER appuser

# Default Render/cloud environment settings
ENV SPRING_PROFILES_ACTIVE=prod \
    PORT=5000 \
    JAVA_OPTS="-Xms128m -Xmx320m -XX:+UseSerialGC -Djava.security.egd=file:/dev/./urandom"

EXPOSE 5000

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
