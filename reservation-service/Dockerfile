# ---- Etape 1 : compiler (image avec Maven, jetee ensuite) ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# Le cache Maven est partage entre les builds : les librairies ne sont telechargees qu'une fois
RUN --mount=type=cache,target=/root/.m2,sharing=locked mvn -B -q -DskipTests package

# ---- Etape 2 : image finale, seulement Java et le jar ----
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
# Utilisateur non-root (numero fixe, verifiable par Kubernetes)
RUN addgroup -S app && adduser -S -u 10001 -G app app
COPY --from=build /app/target/*.jar app.jar
USER 10001
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
