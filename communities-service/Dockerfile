FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml ./pom.xml
COPY common/pom.xml common/pom.xml
COPY common/src common/src
COPY communities-service/pom.xml communities-service/pom.xml
COPY communities-service/src communities-service/src
RUN mvn -q -N install -f pom.xml \
    && mvn -q -f common/pom.xml install -DskipTests \
    && mvn -q -f communities-service/pom.xml package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /workspace/communities-service/target/communities-service-0.0.1-SNAPSHOT.jar /app/communities-service.jar
EXPOSE 8086
ENTRYPOINT [ "java", "-jar", "/app/communities-service.jar" ]
