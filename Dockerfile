FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY . .
ARG SERVICE_MODULE
RUN mvn -B -pl ${SERVICE_MODULE} -am package -DskipTests

FROM eclipse-temurin:17-jre
ARG SERVICE_MODULE
WORKDIR /app
COPY --from=build /workspace/${SERVICE_MODULE}/target/${SERVICE_MODULE}-1.0.0.jar /app/app.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
