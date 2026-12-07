FROM eclipse-temurin:21-jre-noble

WORKDIR /app

COPY build/libs/*.jar app.jar

EXPOSE 7300

ENTRYPOINT ["java", "-jar", "app.jar"]
