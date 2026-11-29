# syntax=docker/dockerfile:1

# ---------- Build stage (uses the project's Gradle Wrapper) ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

# 1. Gradle Wrapper: downloads the pinned Gradle version once and caches it
COPY gradlew ./
COPY gradle ./gradle
RUN chmod +x gradlew && ./gradlew --version --no-daemon

# 2. Build scripts: resolve dependencies in a cached layer
COPY settings.gradle.kts build.gradle.kts gradle.properties lombok.config ./
RUN --mount=type=cache,target=/root/.gradle/caches \
    ./gradlew dependencies --no-daemon > /dev/null

# 3. Sources: compile, test and package the executable jar
COPY src ./src
RUN --mount=type=cache,target=/root/.gradle/caches \
    ./gradlew bootJar --no-daemon

# ---------- Runtime stage ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S app && adduser -S app -G app \
    && mkdir -p /app/storage && chown app:app /app/storage
COPY --from=build /workspace/build/libs/app.jar app.jar
USER app

EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
