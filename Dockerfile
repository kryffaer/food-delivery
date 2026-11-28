FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml ./
COPY contracts/pom.xml contracts/
COPY services/identity-service/pom.xml services/identity-service/
COPY services/restaurant-service/pom.xml services/restaurant-service/
COPY services/order-service/pom.xml services/order-service/
COPY services/payment-service/pom.xml services/payment-service/
COPY contracts contracts
COPY services services
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -DskipTests package

FROM eclipse-temurin:21-jre
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/* && useradd --system --uid 10001 app
WORKDIR /app
COPY --from=build /build/services/identity-service/target/identity-service-*.jar identity-service.jar
COPY --from=build /build/services/restaurant-service/target/restaurant-service-*.jar restaurant-service.jar
COPY --from=build /build/services/order-service/target/order-service-*.jar order-service.jar
COPY --from=build /build/services/payment-service/target/payment-service-*.jar payment-service.jar
COPY docker/run-service.sh /app/run-service.sh
USER app
ENTRYPOINT ["sh", "/app/run-service.sh"]
