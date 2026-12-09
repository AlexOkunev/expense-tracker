# syntax=docker/dockerfile:1

# ---------- base: Maven + JDK 21 ----------
FROM maven:3.9-eclipse-temurin-21-alpine AS base
WORKDIR /app
COPY pom.xml .
# зависимости кладутся в слой образа (кэшируется, пока не меняется pom.xml);
# в dev именованный volume maven-cache при первом создании заполняется из этого слоя
RUN mvn -B -q dependency:go-offline

# ---------- dev: spring-boot:run (hot restart через compose watch) ----------
FROM base AS dev
COPY src ./src
EXPOSE 8080
CMD ["mvn", "-B", "spring-boot:run"]

# ---------- build: fat jar -> extracted layers ----------
FROM base AS build
COPY src ./src
RUN mvn -B -q package -DskipTests \
 && java -Djarmode=tools -jar target/backend-*.jar extract --layers --launcher --destination target/extracted

# ---------- runtime: только JRE ----------
FROM eclipse-temurin:21-jre-alpine AS runtime
RUN addgroup -S app && adduser -S app -G app
WORKDIR /app
COPY --from=build /app/target/extracted/dependencies/ ./
COPY --from=build /app/target/extracted/spring-boot-loader/ ./
COPY --from=build /app/target/extracted/snapshot-dependencies/ ./
COPY --from=build /app/target/extracted/application/ ./
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "org.springframework.boot.loader.launch.JarLauncher"]
