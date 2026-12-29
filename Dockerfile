# Un seul Dockerfile pour les trois microservices.
# MODULE vaut "." (application principale), "ia-service" ou "discord-service".

# Etape 1 : compiler avec Maven et le JDK
FROM maven:3.9-eclipse-temurin-21 AS build
ARG MODULE=.
WORKDIR /app
COPY . .
RUN mvn -B -f ${MODULE}/pom.xml package -DskipTests \
    && mv ${MODULE}/target/quarkus-app /quarkus-app

# Etape 2 : ne garder que Java et l'application compilee
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /quarkus-app .
USER 1000
CMD ["java", "-jar", "quarkus-run.jar"]
