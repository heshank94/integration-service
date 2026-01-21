# Use an official OpenJDK image
FROM eclipse-temurin:22-jdk-jammy

# Set work directory
WORKDIR /app

# Copy the built jar file into the container
COPY target/integration-service-0.0.1-SNAPSHOT.jar integration-service-0.0.1-SNAPSHOT.jar

# Expose the port your Spring Boot app runs on
EXPOSE 8082

# Run the Spring Boot application
ENTRYPOINT ["java", "-jar", "integration-service-0.0.1-SNAPSHOT.jar"]
