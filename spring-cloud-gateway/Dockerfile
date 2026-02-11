FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml /app/
COPY spring-cloud-gateway/pom.xml /app/spring-cloud-gateway/
COPY spring-cloud-gateway/src/ /app/spring-cloud-gateway/src

WORKDIR /app/spring-cloud-gateway
RUN mvn clean package -Dmaven.test.skip=true

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/spring-cloud-gateway/target/*.jar app.jar

EXPOSE 8085
ENTRYPOINT ["java", "-jar", "app.jar"]