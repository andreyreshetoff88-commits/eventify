FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /app

COPY pom.xml .
COPY domain/pom.xml domain/
COPY persistence/pom.xml persistence/
COPY web/pom.xml web/

COPY domain/src domain/src
COPY persistence/src persistence/src
COPY web/src web/src

RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=builder /app/web/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]