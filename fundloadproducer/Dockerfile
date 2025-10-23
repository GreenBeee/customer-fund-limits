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
    ./mvnw clean install -pl fundloadproducer -am -DskipTests

FROM eclipse-temurin:25-jre AS runtime

WORKDIR /app

COPY --from=build /workspace/fundloadproducer/target/*.jar app.jar

RUN mkdir -p /app/output

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]