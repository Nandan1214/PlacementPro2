
# Stage 1: Build React frontend
FROM node:22-alpine AS frontend-build

WORKDIR /frontend

COPY frontend/package*.json ./

RUN npm ci

COPY frontend/ ./

RUN npm run build


# Stage 2: Build Spring Boot backend
FROM maven:3.9-eclipse-temurin-17 AS backend-build

WORKDIR /app

COPY backend/pom.xml .

COPY backend/src ./src

RUN rm -rf src/main/resources/static

COPY --from=frontend-build /frontend/dist ./src/main/resources/static

RUN mvn -B clean package -DskipTests


# Stage 3: Run the application
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=backend-build /app/target/placementpro-1.0.0.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
