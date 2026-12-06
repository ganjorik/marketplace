# ---------- Этап 1: сборка ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Сначала только pom.xml: зависимости скачиваются в отдельный слой
COPY pom.xml .
RUN mvn -q dependency:go-offline

# Потом исходники и сборка jar (тесты запускаются отдельно, локально)
COPY src src
RUN mvn -q package -DskipTests

# ---------- Этап 2: запуск ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]