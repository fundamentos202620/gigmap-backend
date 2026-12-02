FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml ./pom.xml
COPY common/pom.xml common/pom.xml
COPY common/src common/src
COPY relatedevents-service/pom.xml relatedevents-service/pom.xml
COPY relatedevents-service/src relatedevents-service/src
RUN mvn -q -N install -f pom.xml \
    && mvn -q -f common/pom.xml install -DskipTests \
    && mvn -q -f relatedevents-service/pom.xml package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /workspace/relatedevents-service/target/relatedevents-service-0.0.1-SNAPSHOT.jar /app/relatedevents-service.jar
EXPOSE 8088
ENTRYPOINT [ "java", "-jar", "/app/relatedevents-service.jar" ]
