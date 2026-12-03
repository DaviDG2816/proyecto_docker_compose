# ============================================================
# Backend Spring Boot (Java 21) - build multi-stage con Maven
# ============================================================

# ---- Stage 1: compilar con Maven + Temurin 21 ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copiar el POM primero para cachear dependencias
COPY pom.xml ./
RUN mvn -B -q dependency:go-offline

# Copiar fuentes y empaquetar
COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ---- Stage 2: runtime ligero con JRE 21 ----
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
