# ===== BUILD STAGE =====
FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app

# Copy parent POM
COPY pom.xml .

# Copy POMs của tất cả modules (để cache dependencies)
COPY common/common_messaging/pom.xml common/common_messaging/pom.xml
COPY user_service/pom.xml user_service/pom.xml
COPY user_service/user_dataaccess/pom.xml user_service/user_dataaccess/pom.xml
COPY user_service/user_domain/user_domain_core/pom.xml user_service/user_domain/user_domain_core/pom.xml
COPY user_service/user_domain/user_application_service/pom.xml user_service/user_domain/user_application_service/pom.xml
COPY user_service/user_messaging/pom.xml user_service/user_messaging/pom.xml
COPY user_service/user_container/pom.xml user_service/user_container/pom.xml

# Tạo dummy modules để pass validation parent POM
RUN mkdir -p order_service api_gateway discovery_server && \
    echo '<?xml version="1.0"?><project xmlns="http://maven.apache.org/POM/4.0.0"><modelVersion>4.0.0</modelVersion><parent><groupId>com.swa</groupId><artifactId>swa-parent</artifactId><version>1.0.0</version></parent><artifactId>order_service</artifactId><packaging>pom</packaging></project>' > order_service/pom.xml && \
    echo '<?xml version="1.0"?><project xmlns="http://maven.apache.org/POM/4.0.0"><modelVersion>4.0.0</modelVersion><parent><groupId>com.swa</groupId><artifactId>swa-parent</artifactId><version>1.0.0</version></parent><artifactId>api_gateway</artifactId><packaging>pom</packaging></project>' > api_gateway/pom.xml && \
    echo '<?xml version="1.0"?><project xmlns="http://maven.apache.org/POM/4.0.0"><modelVersion>4.0.0</modelVersion><parent><groupId>com.swa</groupId><artifactId>swa-parent</artifactId><version>1.0.0</version></parent><artifactId>discovery_server</artifactId><packaging>pom</packaging></project>' > discovery_server/pom.xml

# Copy source của common_messaging và build
COPY common/common_messaging/src common/common_messaging/src
RUN mvn clean install -pl common/common_messaging -am -Dmaven.test.skip=true

# Download dependencies cho user_service
WORKDIR /app/user_service
RUN mvn dependency:go-offline -B || true

# Copy source code của user_service
WORKDIR /app
COPY user_service/user_dataaccess/src user_service/user_dataaccess/src
COPY user_service/user_domain/user_domain_core/src user_service/user_domain/user_domain_core/src
COPY user_service/user_domain/user_application_service/src user_service/user_domain/user_application_service/src
COPY user_service/user_messaging/src user_service/user_messaging/src
COPY user_service/user_container/src user_service/user_container/src

# Build user_service (skip cả compile test)
RUN mvn clean package -pl user_service/user_container -am -Dmaven.test.skip=true

# ===== RUNTIME STAGE =====
FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app

COPY --from=builder /app/user_service/user_container/target/*.jar app.jar

EXPOSE 8180
ENTRYPOINT ["java", "-jar", "app.jar"]