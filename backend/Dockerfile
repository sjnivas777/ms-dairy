# ---- Stage 1: build the Spring Boot jar ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

# ---- Stage 2: run the app ----
FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

# Seed images (products, category images, UPI QR) are inside the image.
COPY uploads ./uploads

ENV PORT=8080
ENV JAVA_OPTS="-Xmx384m -XX:MaxMetaspaceSize=96m"
EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
