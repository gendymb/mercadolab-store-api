FROM eclipse-temurin:22-jdk AS build
COPY . /app
WORKDIR /app

RUN chmod +x ./mvnw
RUN ./mvnw package -DskipTests

RUN mv -f target/*.jar app.jar

FROM eclipse-temurin:22-jre
COPY --from=build /app/app.jar .
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
