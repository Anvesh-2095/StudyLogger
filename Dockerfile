# ---------- Stage 1: build the jar with Maven + full JDK ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Copy only the build files first: Docker caches this layer, so dependencies
# are re-downloaded only when pom.xml changes, not on every code change
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -q dependency:go-offline

COPY src src
# Tests need a real database, which doesn't exist inside the build
RUN ./mvnw -q -DskipTests package

# ---------- Stage 2: run it on a small JRE-only image ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# Only the finished jar is copied over; Maven, sources and the JDK are left behind
COPY --from=build /app/target/*.jar app.jar

# Render's free plan has ~512 MB RAM; let the JVM use up to 75% of the container's memory
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75"

EXPOSE 8080
# sh -c so $JAVA_OPTS is expanded; the app reads $PORT via server.port=${PORT:8080}
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
