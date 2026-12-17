FROM eclipse-temurin:21-jre-noble

WORKDIR /app

ADD --checksum=sha256:b9d5b62b74fc9cbbd9234fb9a1d1d6d7dade209349794d267d74d865a0774bb3 \
    https://repo.maven.apache.org/maven2/com/datadoghq/dd-java-agent/1.70.0/dd-java-agent-1.70.0.jar \
    /app/dd-java-agent.jar

COPY build/libs/*.jar app.jar

EXPOSE 7300

ENTRYPOINT ["java", "-jar", "app.jar"]
