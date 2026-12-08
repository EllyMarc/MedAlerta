FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

COPY backend-api/.mvn/ .mvn/
COPY backend-api/mvnw backend-api/pom.xml ./

RUN chmod +x mvnw

COPY backend-api/src ./src

RUN ./mvnw clean package -DskipTests

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]