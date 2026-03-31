# syntax=docker/dockerfile:1

# Build stage: use Maven wrapper to compile the Spring Boot app
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Copy Maven wrapper and project metadata first to leverage Docker layer caching
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw

# Copy the rest of the source and build the executable JAR
COPY src src
RUN ./mvnw clean package -DskipTests

# Runtime stage: slim JRE image for execution only
FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app

# Copy the Jar produced in the build stage (update the name if the version changes)
COPY --from=build /app/target/whatsapp-bot-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
