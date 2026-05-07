# ===== BUILD STAGE =====
FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app

COPY pom.xml ./
COPY Payment_service-main/pom.xml Payment_service-main/pom.xml
COPY Payment_service-main/payment_dataaccess/pom.xml Payment_service-main/payment_dataaccess/pom.xml
COPY Payment_service-main/payment_domain/payment_domain_core/pom.xml Payment_service-main/payment_domain/payment_domain_core/pom.xml
COPY Payment_service-main/payment_domain/payment_application_service/pom.xml Payment_service-main/payment_domain/payment_application_service/pom.xml
COPY Payment_service-main/payment_container/pom.xml Payment_service-main/payment_container/pom.xml
COPY Payment_service-main/payment_messaging/pom.xml Payment_service-main/payment_messaging/pom.xml

RUN mvn -f Payment_service-main/pom.xml dependency:go-offline -B

COPY Payment_service-main/payment_dataaccess Payment_service-main/payment_dataaccess/
COPY Payment_service-main/payment_domain Payment_service-main/payment_domain/
COPY Payment_service-main/payment_container Payment_service-main/payment_container/
COPY Payment_service-main/payment_messaging Payment_service-main/payment_messaging/

RUN mvn -f Payment_service-main/pom.xml clean package -pl payment_container -am -DskipTests

# ===== RUNTIME STAGE =====
FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app

COPY --from=builder /app/Payment_service-main/payment_container/target/*.jar app.jar

EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
