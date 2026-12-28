# STAGE 1: build the jar. This stage has the full JDK and Maven, and is thrown away afterwards.
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Dependencies first: they change rarely, so Docker can reuse this step when only our code changed
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -q -B dependency:go-offline

COPY src src
# The tests already run outside Docker (some of them need Docker themselves)
RUN ./mvnw -q -B package -DskipTests && mv target/event-booking-*.jar app.jar

# STAGE 2: the image we really use. Only Java to RUN programs (JRE) and our jar.
FROM eclipse-temurin:21-jre
WORKDIR /app

# Not root: if someone breaks into the app, they get as few rights as possible
RUN useradd --system app
USER app

# Containers use UTC by default, but our LocalDateTime values mean Indian time
ENV TZ=Asia/Kolkata

COPY --from=build /app/app.jar app.jar

# Only documentation: the port is opened with "docker run -p"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
