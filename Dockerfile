# Stage 1 - Build application
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .

RUN mvn dependency:go-offline

COPY src ./src

RUN mvn clean package

# Stage 2 - Run application
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /app/target/*.war app.war

USER 10001:10001

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.war"]
