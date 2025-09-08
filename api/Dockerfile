# Build stage
FROM maven:3.9.5-eclipse-temurin-17 AS build
WORKDIR /workspace/app

# Copy the Maven project files
COPY demo/pom.xml .
COPY demo/src ./src

# Build the application
RUN mvn clean package -DskipTests

# Run stage
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Copy the JAR file from the build stage
COPY --from=build /workspace/app/target/demo-0.0.1-SNAPSHOT.jar app.jar

# Expose the port the app runs on (default Spring Boot port is 8080)
EXPOSE 8080

# Set the startup command to run the JAR file with JVM options
ENTRYPOINT ["java", "-jar", "app.jar"]
