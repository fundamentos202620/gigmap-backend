FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml ./pom.xml
COPY common/pom.xml common/pom.xml
COPY common/src common/src
COPY monolith/pom.xml monolith/pom.xml
COPY monolith/src monolith/src
RUN mvn -q -N install -f pom.xml \
    && mvn -q -f common/pom.xml install -DskipTests \
    && mvn -q -f monolith/pom.xml package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /workspace/monolith/target/gigmap-monolith-0.0.1-SNAPSHOT.jar /app/gigmap-monolith.jar
EXPOSE 8081
ENTRYPOINT [ "java", "-jar", "/app/gigmap-monolith.jar" ]
