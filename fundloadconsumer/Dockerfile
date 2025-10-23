# Stage 1: Build
FROM eclipse-temurin:25-jdk AS build

WORKDIR /workspace

COPY pom.xml .
COPY .mvn/ .mvn/
COPY mvnw .
COPY fundloadmodel/ fundloadmodel/
COPY fundloadprocessor/ fundloadprocessor/
COPY fundloadproducer/ fundloadproducer/
COPY fundloadconsumer/ fundloadconsumer/

RUN chmod +x mvnw && \
    ./mvnw clean install -pl fundloadconsumer -am -DskipTests

FROM eclipse-temurin:25-jre AS runtime

WORKDIR /app

COPY --from=build /workspace/fundloadconsumer/target/*.jar app.jar

RUN mkdir -p /app/output

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]