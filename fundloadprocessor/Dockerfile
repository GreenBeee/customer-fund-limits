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
    ./mvnw clean install -pl fundloadprocessor -am -DskipTests

FROM eclipse-temurin:25-jre AS runtime

WORKDIR /app

COPY --from=build /workspace/fundloadprocessor/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]