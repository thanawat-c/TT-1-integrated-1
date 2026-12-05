# Use Maven image to build the application
FROM maven:3.8.3-openjdk-17 AS build

# Set the working directory
WORKDIR /home/app

# Copy source files and pom.xml
COPY src /home/app/src
COPY pom.xml /home/app

# Build the application, skipping tests
RUN mvn clean package -DskipTests

# Use a smaller image for runtime
FROM openjdk:17-jdk-slim

# Set the working directory
WORKDIR /home/app

# Copy the JAR file from the build stage
COPY --from=build /home/app/target/tt1.jar /home/app/tt1.jar

# Expose port 8080
EXPOSE 8080

# Run the application with .env support
ENTRYPOINT ["java", "-jar", "/home/app/tt1.jar"]