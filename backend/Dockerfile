# Build with Java 25 and Maven 3.10.x.
FROM maven:3.10.2-eclipse-temurin-25-noble AS build
WORKDIR /src
COPY pom.xml .
COPY src ./src
RUN java -version && mvn -version && mvn -B -DskipTests package

# Run on the Java 25 JRE; keep the runtime image smaller than the build image.
FROM eclipse-temurin:25-jre-noble
WORKDIR /app
RUN useradd --system --uid 10001 appuser
COPY --from=build /src/target/task-portal-1.0.0.jar app.jar
USER 10001
EXPOSE 8081
ENTRYPOINT ["java","-XX:MaxRAMPercentage=75","-jar","app.jar"]
