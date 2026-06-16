# Stage 1: Build Jar using Maven and JDK 21
FROM maven:3.9-eclipse-temurin-21-alpine AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Minimized JRE runner image
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/target/ParkPilot-0.0.1-SNAPSHOT.jar app.jar

# Create folder for storing static QRs
RUN mkdir -p src/main/resources/static/qrcodes

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
