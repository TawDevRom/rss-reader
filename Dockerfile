# Сборка выполняется из корня репозитория: docker compose up --build
FROM maven:3.10.2-eclipse-temurin-25-noble AS build
WORKDIR /workspace
COPY pom.xml .
COPY aggregator-core/pom.xml aggregator-core/pom.xml
COPY aggregator-server/pom.xml aggregator-server/pom.xml
COPY aggregator-client/pom.xml aggregator-client/pom.xml
COPY aggregator-core/src aggregator-core/src
COPY aggregator-server/src aggregator-server/src
RUN mvn -B -ntp -pl aggregator-server -am clean package -DskipTests

FROM eclipse-temurin:25-jre-jammy
RUN apt-get update && apt-get install -y --no-install-recommends wget ca-certificates \
    && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=build /workspace/aggregator-server/target/news-aggregator-server.jar app.jar
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=45s --retries=3 \
  CMD ["sh", "-c", "wget -qO- http://127.0.0.1:${PORT:-8080}/actuator/health | grep -q UP"]
ENTRYPOINT ["sh", "-c", "exec java -XX:MaxRAMPercentage=75 -jar app.jar"]
