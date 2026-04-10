# SHOULD BE BUILT FROM PROJECT CONTEXT
FROM eclipse-temurin:25-jdk AS builder

WORKDIR /app

COPY .mvn .mvn
COPY mvnw .
RUN chmod +x mvnw
COPY pom.xml .
COPY bot/pom.xml bot/
COPY scrapper/pom.xml scrapper/
COPY ai-agent/pom.xml ai-agent/
COPY build-report-aggregate/pom.xml build-report-aggregate/

RUN ./mvnw dependency:go-offline

COPY bot/src bot/src

RUN ./mvnw package -pl bot -am -DskipTests

FROM eclipse-temurin:25-jre

COPY --from=builder /app/bot/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
