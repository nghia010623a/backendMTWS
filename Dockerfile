# Giai đoạn 1: Build project bằng Maven
FROM maven:3.8.5-openjdk-17 AS build
COPY . .
RUN mvn clean package -DskipTests

# Giai đoạn 2: Chạy ứng dụng với JDK nhẹ
FROM openjdk:17-jdk-slim
COPY --from=build /target/nghia-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]