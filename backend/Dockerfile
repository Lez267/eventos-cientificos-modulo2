# Etapa 1: Compilación con Maven 3.9 + Java 21
FROM maven:3.9.12-eclipse-temurin-21-alpine AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -DskipTests package

# Etapa 2: Runtime ligero y seguro (usuario sin privilegios y zona horaria de México)
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN apk add --no-cache tzdata && \
    addgroup -S appgroup && adduser -S appuser -G appgroup
COPY --from=build /app/target/*.jar app.jar
RUN chown appuser:appgroup /app/app.jar

USER appuser
EXPOSE 8080

ENV TZ="America/Mexico_City"
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -Duser.timezone=America/Mexico_City -Djava.security.egd=file:/dev/./urandom"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
