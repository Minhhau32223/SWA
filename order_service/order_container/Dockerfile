# ===== BUILD STAGE =====
FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app

# Copy parent POM
COPY pom.xml .

# Copy POMs của tất cả modules (để cache dependencies)
COPY common/common_messaging/pom.xml common/common_messaging/pom.xml
COPY order_service/pom.xml order_service/pom.xml
COPY order_service/order_dataaccess/pom.xml order_service/order_dataaccess/pom.xml
COPY order_service/order_domain/order_domain_core/pom.xml order_service/order_domain/order_domain_core/pom.xml
COPY order_service/order_domain/order_application_service/pom.xml order_service/order_domain/order_application_service/pom.xml
COPY order_service/order_messaging/pom.xml order_service/order_messaging/pom.xml
COPY order_service/order_container/pom.xml order_service/order_container/pom.xml

# Tạo dummy modules để pass validation parent POM
RUN mkdir -p user_service api_gateway discovery_server && \
    echo '<?xml version="1.0"?><project xmlns="http://maven.apache.org/POM/4.0.0"><modelVersion>4.0.0</modelVersion><parent><groupId>com.swa</groupId><artifactId>swa-parent</artifactId><version>1.0.0</version></parent><artifactId>user_service</artifactId><packaging>pom</packaging></project>' > user_service/pom.xml && \
    echo '<?xml version="1.0"?><project xmlns="http://maven.apache.org/POM/4.0.0"><modelVersion>4.0.0</modelVersion><parent><groupId>com.swa</groupId><artifactId>swa-parent</artifactId><version>1.0.0</version></parent><artifactId>api_gateway</artifactId><packaging>pom</packaging></project>' > api_gateway/pom.xml && \
    echo '<?xml version="1.0"?><project xmlns="http://maven.apache.org/POM/4.0.0"><modelVersion>4.0.0</modelVersion><parent><groupId>com.swa</groupId><artifactId>swa-parent</artifactId><version>1.0.0</version></parent><artifactId>discovery_server</artifactId><packaging>pom</packaging></project>' > discovery_server/pom.xml

# Copy source của common_messaging và build
COPY common/common_messaging/src common/common_messaging/src
RUN mvn clean install -pl common/common_messaging -am -Dmaven.test.skip=true

# Download dependencies cho order_service
WORKDIR /app/order_service
RUN mvn dependency:go-offline -B || true

# Copy source code của order_service
WORKDIR /app
COPY order_service/order_dataaccess/src order_service/order_dataaccess/src
COPY order_service/order_domain/order_domain_core/src order_service/order_domain/order_domain_core/src
COPY order_service/order_domain/order_application_service/src order_service/order_domain/order_application_service/src
COPY order_service/order_messaging/src order_service/order_messaging/src
COPY order_service/order_container/src order_service/order_container/src

# Build order_service (skip cả compile test)
RUN mvn clean package -pl order_service/order_container -am -Dmaven.test.skip=true

# ===== RUNTIME STAGE =====
FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app

COPY --from=builder /app/order_service/order_container/target/*.jar app.jar

EXPOSE 8181
ENTRYPOINT ["java", "-jar", "app.jar"]