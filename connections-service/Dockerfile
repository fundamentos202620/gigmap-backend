FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml ./pom.xml
COPY common/pom.xml common/pom.xml
COPY common/src common/src
COPY connections-service/pom.xml connections-service/pom.xml
COPY connections-service/src connections-service/src
RUN mvn -q -N install -f pom.xml \
    && mvn -q -f common/pom.xml install -DskipTests \
    && mvn -q -f connections-service/pom.xml package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /workspace/connections-service/target/connections-service-0.0.1-SNAPSHOT.jar /app/connections-service.jar
EXPOSE 8087
ENTRYPOINT [ "java", "-jar", "/app/connections-service.jar" ]
