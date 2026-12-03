FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml ./pom.xml
COPY common/pom.xml common/pom.xml
COPY common/src common/src
COPY iam-service/pom.xml iam-service/pom.xml
COPY iam-service/src iam-service/src
RUN mvn -q -N install -f pom.xml \
    && mvn -q -f common/pom.xml install -DskipTests \
    && mvn -q -f iam-service/pom.xml package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /workspace/iam-service/target/iam-service-0.0.1-SNAPSHOT.jar /app/iam-service.jar
EXPOSE 8084
ENTRYPOINT [ "java", "-jar", "/app/iam-service.jar" ]
