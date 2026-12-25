FROM eclipse-temurin:21-jre

COPY target/simples-nacional-api.jar /application/application.jar

USER 10001
WORKDIR /application
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=70", "-jar", "application.jar"]
