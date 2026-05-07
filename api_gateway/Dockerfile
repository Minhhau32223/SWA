# ===== BUILD STAGE =====
FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app

# Copy parent POM
COPY pom.xml .

# Copy POMs của tất cả modules
COPY common/common_messaging/pom.xml common/common_messaging/pom.xml
COPY api_gateway/pom.xml api_gateway/pom.xml

# Tạo dummy modules để pass validation
RUN mkdir -p discovery_server user_service order_service && \
    echo '<?xml version="1.0"?><project xmlns="http://maven.apache.org/POM/4.0.0"><modelVersion>4.0.0</modelVersion><parent><groupId>com.swa</groupId><artifactId>swa-parent</artifactId><version>1.0.0</version></parent><artifactId>discovery_server</artifactId><packaging>pom</packaging></project>' > discovery_server/pom.xml && \
    echo '<?xml version="1.0"?><project xmlns="http://maven.apache.org/POM/4.0.0"><modelVersion>4.0.0</modelVersion><parent><groupId>com.swa</groupId><artifactId>swa-parent</artifactId><version>1.0.0</version></parent><artifactId>user_service</artifactId><packaging>pom</packaging></project>' > user_service/pom.xml && \
    echo '<?xml version="1.0"?><project xmlns="http://maven.apache.org/POM/4.0.0"><modelVersion>4.0.0</modelVersion><parent><groupId>com.swa</groupId><artifactId>swa-parent</artifactId><version>1.0.0</version></parent><artifactId>order_service</artifactId><packaging>pom</packaging></project>' > order_service/pom.xml

# Copy và build common_messaging
COPY common/common_messaging/src common/common_messaging/src
RUN mvn clean install -pl common/common_messaging -am -Dmaven.test.skip=true

# Copy source code của api_gateway
COPY api_gateway/src api_gateway/src

# Build api_gateway
RUN mvn clean package -pl api_gateway -am -Dmaven.test.skip=true

# ===== RUNTIME STAGE =====
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=builder /app/api_gateway/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]