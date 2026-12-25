FROM maven:3.9.1 AS build
COPY src /home/app/src
COPY pom.xml /home/app
COPY flyway /home/app/flyway
ENV DOCKER_HOST=tcp://host.docker.internal:2375
ENV TESTCONTAINERS_HOST_OVERRIDE=host.docker.internal
RUN mvn -f /home/app/pom.xml clean package -P docker


FROM openjdk:19-ea-jdk-alpine3.16
RUN apk add --no-cache netcat-openbsd
COPY --from=build /home/app/target/*-SNAPSHOT.jar app.jar

ENTRYPOINT ["java","-jar","app.jar"]