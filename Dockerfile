FROM amazoncorretto:25-jdk AS construccion

WORKDIR /app

COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN (yum install -y tar && yum clean all || microdnf install -y tar && microdnf clean all) && chmod +x mvnw && ./mvnw -q dependency:go-offline

COPY src src
RUN ./mvnw -q package -DskipTests

FROM amazoncorretto:25
WORKDIR /app
COPY --from=construccion /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]