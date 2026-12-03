FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml ./pom.xml
COPY common/pom.xml common/pom.xml
COPY common/src common/src
COPY concerts-service/pom.xml concerts-service/pom.xml
COPY concerts-service/src concerts-service/src
RUN mvn -q -N install -f pom.xml \
    && mvn -q -f common/pom.xml install -DskipTests \
    && mvn -q -f concerts-service/pom.xml package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /workspace/concerts-service/target/concerts-service-0.0.1-SNAPSHOT.jar /app/concerts-service.jar
EXPOSE 8085
ENTRYPOINT [ "java", "-jar", "/app/concerts-service.jar" ]
