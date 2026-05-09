FROM maven:3-eclipse-temurin-17 AS builder

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

FROM eclipse-temurin:17-jre-alpine

RUN addgroup -S spring && adduser -S spring -G spring

WORKDIR /app

COPY --from=builder /app/target/*.jar app.jar

RUN chown spring:spring app.jar

USER spring:spring

EXPOSE 8080

ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

HEALTHCHECK --interval=30s --timeout=5s --retries=3 \
  CMD powershell -Command "try { (Invoke-WebRequest -Uri http://localhost:8080/actuator/health -UseBasicParsing).StatusCode -eq 200 } catch { \$false }" || \
  sh -c 'wget -qO- http://localhost:8080/actuator/health | grep -q UP || exit 1'

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
