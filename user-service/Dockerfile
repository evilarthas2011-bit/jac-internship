FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY target/userservice-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENV SPRING_PROFILES_ACTIVE=docker

ENTRYPOINT ["java", "-jar", "app.jar"]