# Etapa 1: compila el proyecto con Maven
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

# Etapa 2: imagen ligera que solo ejecuta el .jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/gameshelf-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
