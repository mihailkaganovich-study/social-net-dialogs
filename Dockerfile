# Сборка выполняется на хосте: mvn clean package -DskipTests
FROM openjdk:17.0.1-jdk-slim

WORKDIR /app
COPY target/*.jar app.jar

RUN useradd -m -u 1000 appuser && chown -R appuser:appuser /app
USER appuser

EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
