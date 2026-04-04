FROM eclipse-temurin:21-jdk AS builder
WORKDIR /workspace

COPY gradlew gradlew
COPY gradle gradle
COPY settings.gradle build.gradle ./
COPY problem-domain problem-domain
COPY problem-application problem-application
COPY problem-infrastructure problem-infrastructure
COPY problem-api problem-api

RUN chmod +x gradlew
RUN ./gradlew :problem-api:bootJar --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=builder /workspace/problem-api/build/libs/problem-api-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
