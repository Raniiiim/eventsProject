FROM ubuntu:latest
LABEL authors="MaLikk"

FROM openjdk:17-jdk-slim

WORKDIR /app

# Copy the packaged JAR file (after mvn package)
COPY target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
