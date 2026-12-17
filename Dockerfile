FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /build

# 复制整个仓库（包含 parent、api、dependencies、app 等所有模块）
COPY . .

# 在根目录构建 app 模块，-am 会自动构建它依赖的同级模块
RUN mvn -pl app -am clean package -DskipTests -Pprod

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /build/app/target/*.jar app.jar
EXPOSE 9200
CMD ["java", "-jar", "app.jar"]