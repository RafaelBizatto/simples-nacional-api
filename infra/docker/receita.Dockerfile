FROM eclipse-temurin:25-jre

WORKDIR /application
COPY .receita/build/api-simples-nacional.jar application.jar
# Banco SQLite gerado só pelas migrations oficiais e aberto em modo somente leitura.
COPY .receita/build/calculadora-pro.db calculadora/db/calculadora-pro.db

USER 10001
EXPOSE 8082 9103
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=70", "-jar", "application.jar"]
