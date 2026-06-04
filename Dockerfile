# Giai đoạn 1: Build project bằng Maven (Giữ nguyên)
FROM maven:3.8.5-openjdk-17 AS build
COPY . .
RUN mvn clean package -DskipTests

# Giai đoạn 2: Thay đổi ở đây - Dùng Alpine cho nhẹ và ổn định
FROM eclipse-temurin:17-jdk-alpine
COPY --from=build /target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]