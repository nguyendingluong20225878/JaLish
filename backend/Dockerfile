FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /work
COPY pom.xml .
COPY src src
RUN for attempt in 1 2 3; do mvn -B -q -Pimage -Dmaven.test.skip=true package && exit 0; sleep 3; done; exit 1
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /work/target/jalish-api-0.1.0-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
