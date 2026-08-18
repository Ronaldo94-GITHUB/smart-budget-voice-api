FROM eclipse-temurin:21-jdk-jammy AS build

WORKDIR /workspace

COPY .mvn .mvn
COPY mvnw .
COPY pom.xml .

RUN sed -i 's/\r$//' mvnw && chmod +x mvnw
RUN ./mvnw -B -q dependency:go-offline

COPY src src

RUN ./mvnw -B -q -DskipTests package


FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

COPY --from=build /workspace/target/smart-budget-voice-api-0.0.1-SNAPSHOT.jar /app/app.jar

EXPOSE 8080

USER 10001

ENTRYPOINT ["java","-XX:+UseContainerSupport","-jar","/app/app.jar"]