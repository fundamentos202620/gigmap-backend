FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml ./pom.xml
COPY common/pom.xml common/pom.xml
COPY common/src common/src
COPY notifications-service/pom.xml notifications-service/pom.xml
COPY notifications-service/src notifications-service/src
RUN mvn -q -N install -f pom.xml \
    && mvn -q -f common/pom.xml install -DskipTests \
    && mvn -q -f notifications-service/pom.xml package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /workspace/notifications-service/target/notifications-service-0.0.1-SNAPSHOT.jar /app/notifications-service.jar
EXPOSE 8083
ENTRYPOINT [ "java", "-jar", "/app/notifications-service.jar" ]
