FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml ./pom.xml
COPY common/pom.xml common/pom.xml
COPY common/src common/src
COPY analytics-service/pom.xml analytics-service/pom.xml
COPY analytics-service/src analytics-service/src
RUN mvn -q -N install -f pom.xml \
    && mvn -q -f common/pom.xml install -DskipTests \
    && mvn -q -f analytics-service/pom.xml package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /workspace/analytics-service/target/analytics-service-0.0.1-SNAPSHOT.jar /app/analytics-service.jar
EXPOSE 8082
ENTRYPOINT [ "java", "-jar", "/app/analytics-service.jar" ]
