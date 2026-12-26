# Compila com Maven
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
# As dependências ficam em uma camada própria, reaproveitada enquanto o pom.xml não mudar
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src src
# Os testes precisam do banco, por isso rodam fora daqui, com ./mvnw test
RUN mvn -B -q package -DskipTests

# Executa só com o Java
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN adduser -S -H app
COPY --from=build /app/target/backend-*.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
