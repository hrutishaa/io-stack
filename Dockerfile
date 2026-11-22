FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /src
COPY . .
RUN mvn -B -pl app -am package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /src/app/target/io-stack.jar /app/io-stack.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/io-stack.jar"]
