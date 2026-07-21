# Use pre-built JAR (build locally with ./mvnw package)
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/fx-app-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
