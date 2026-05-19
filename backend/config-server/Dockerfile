# syntax=docker/dockerfile:1
FROM maven:3.9.9-eclipse-temurin-17-alpine AS build
WORKDIR /build
COPY pom.xml .
COPY config-server/pom.xml config-server/
RUN mvn -f pom.xml -pl config-server -am dependency:go-offline -B -q
COPY config-server config-server
RUN mvn -f pom.xml -pl config-server -am package -DskipTests -B -q

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN apk add --no-cache curl && addgroup -S luxecart && adduser -S luxecart -G luxecart
USER luxecart
COPY --from=build /build/config-server/target/config-server-*.jar app.jar
ENV SPRING_PROFILES_ACTIVE=docker
EXPOSE 8888
HEALTHCHECK --interval=30s --timeout=5s --start-period=50s --retries=3 \
  CMD curl -f http://localhost:8888/actuator/health || exit 1
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
