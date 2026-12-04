FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY . .
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/discovery-server/target/discovery-server-1.0.0.jar /app/discovery-server.jar
COPY --from=build /workspace/auth-service/target/auth-service-1.0.0.jar /app/auth-service.jar
COPY --from=build /workspace/product-service/target/product-service-1.0.0.jar /app/product-service.jar
COPY --from=build /workspace/order-service/target/order-service-1.0.0.jar /app/order-service.jar
COPY --from=build /workspace/delivery_to_home/target/delivery_to_home-1.0.0.war /app/delivery-service.war
COPY --from=build /workspace/web-ui/target/web-ui-1.0.0.war /app/web-ui.war
COPY --from=build /workspace/api-gateway/target/api-gateway-1.0.0.jar /app/api-gateway.jar

EXPOSE 8080 8081 8082 8083 8084 8090 8761
CMD ["java", "-jar", "/app/api-gateway.jar"]
