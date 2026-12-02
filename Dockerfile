FROM node:22-bookworm-slim AS frontend
WORKDIR /front

COPY 03-frontend/shopsmart-front/package.json 03-frontend/shopsmart-front/package-lock.json ./
RUN npm ci

COPY 03-frontend/shopsmart-front/index.html ./
COPY 03-frontend/shopsmart-front/src/ ./src/
RUN VITE_API_URL=/api npm run build

FROM maven:3.9-eclipse-temurin-21 AS backend
WORKDIR /app

COPY 02-backend/shopsmart-api/pom.xml ./
COPY 02-backend/shopsmart-api/src/ ./src/
COPY --from=frontend /front/dist/ ./src/main/resources/static/
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=backend /app/target/shopsmart-api-1.0.0.jar ./app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
