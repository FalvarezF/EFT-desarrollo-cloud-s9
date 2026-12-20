FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app

RUN useradd --create-home --system appuser
COPY --from=build /app/target/purchase-service-*.jar app.jar

USER appuser
EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]
