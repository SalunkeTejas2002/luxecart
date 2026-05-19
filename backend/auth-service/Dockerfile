# syntax=docker/dockerfile:1
FROM maven:3.9.9-eclipse-temurin-17-alpine AS build
WORKDIR /build
COPY pom.xml .
COPY auth-service/pom.xml auth-service/
RUN mvn -f pom.xml -pl auth-service -am dependency:go-offline -B -q
COPY auth-service auth-service
RUN mvn -f pom.xml -pl auth-service -am package -DskipTests -B -q

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN apk add --no-cache curl && addgroup -S luxecart && adduser -S luxecart -G luxecart
USER luxecart
COPY --from=build /build/auth-service/target/auth-service-*.jar app.jar
ENV SPRING_PROFILES_ACTIVE=docker
EXPOSE 8081
HEALTHCHECK --interval=30s --timeout=5s --start-period=90s --retries=3 \
  CMD curl -f http://localhost:8081/actuator/health || exit 1
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
