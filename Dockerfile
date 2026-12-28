FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app

COPY pom.xml .
COPY common ./common
COPY core ./core
COPY user ./user
COPY history ./history
COPY notification ./notification

RUN mvn clean package -DskipTests

FROM eclipse-temurin:25-jre AS core
WORKDIR /app
COPY --from=build /app/core/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

FROM eclipse-temurin:25-jre AS user
WORKDIR /app
COPY --from=build /app/user/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

FROM eclipse-temurin:25-jre AS history
WORKDIR /app
COPY --from=build /app/history/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

# -------- NOTIFICATION --------
FROM eclipse-temurin:25-jre AS notification
WORKDIR /app
COPY --from=build /app/notification/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]