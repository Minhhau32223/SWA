# ===== BUILD STAGE =====
FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app

# Copy parent POM
COPY pom.xml .

# Copy POMs của tất cả modules
COPY common/common_messaging/pom.xml common/common_messaging/pom.xml
COPY discovery_server/pom.xml discovery_server/pom.xml

# Tạo dummy modules để pass validation
RUN mkdir -p api_gateway user_service order_service && \
    echo '<?xml version="1.0"?><project xmlns="http://maven.apache.org/POM/4.0.0"><modelVersion>4.0.0</modelVersion><parent><groupId>com.swa</groupId><artifactId>swa-parent</artifactId><version>1.0.0</version></parent><artifactId>api_gateway</artifactId><packaging>pom</packaging></project>' > api_gateway/pom.xml && \
    echo '<?xml version="1.0"?><project xmlns="http://maven.apache.org/POM/4.0.0"><modelVersion>4.0.0</modelVersion><parent><groupId>com.swa</groupId><artifactId>swa-parent</artifactId><version>1.0.0</version></parent><artifactId>user_service</artifactId><packaging>pom</packaging></project>' > user_service/pom.xml && \
    echo '<?xml version="1.0"?><project xmlns="http://maven.apache.org/POM/4.0.0"><modelVersion>4.0.0</modelVersion><parent><groupId>com.swa</groupId><artifactId>swa-parent</artifactId><version>1.0.0</version></parent><artifactId>order_service</artifactId><packaging>pom</packaging></project>' > order_service/pom.xml

# Copy và build common_messaging
COPY common/common_messaging/src common/common_messaging/src
RUN mvn clean install -pl common/common_messaging -am -Dmaven.test.skip=true

# Copy source code của discovery_server
COPY discovery_server/src discovery_server/src

# Build discovery_server
RUN mvn clean package -pl discovery_server -am -Dmaven.test.skip=true

# ===== RUNTIME STAGE =====
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=builder /app/discovery_server/target/*.jar app.jar

EXPOSE 8761
ENTRYPOINT ["java", "-jar", "app.jar"]