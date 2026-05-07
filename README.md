# SWA Microservices — Hệ Thống Đặt Hàng & Thanh Toán

---

## 1. Giới Thiệu

**SWA Microservices** là một hệ thống backend quản lý toàn bộ quy trình đặt hàng và thanh toán, được xây dựng trên nền tảng kiến trúc **Microservices** kết hợp với **Domain-Driven Design (DDD)** và **Clean Architecture**.

Hệ thống gồm 5 service hoạt động độc lập, giao tiếp với nhau thông qua **Apache Kafka** (bất đồng bộ) và được điều phối bởi **API Gateway** sử dụng **Spring Cloud Gateway**. Mỗi request đều được bảo vệ bởi **JWT**, kiểm soát tần suất bởi **Rate Limiter (Bucket4j)** và có thể cache phản hồi qua **Redis/Caffeine**.

### Các dịch vụ chính

| Service | Port | Chức năng |
|---|---|---|
| API Gateway | 8080 | Điều phối, xác thực JWT, Rate Limit, Cache |
| Discovery Server | 8761 | Quản lý định danh service (Eureka) |
| User Service | 8180 | Quản lý người dùng, xác thực, điều phối lệnh đặt hàng |
| Order Service | 8181 | Xử lý nghiệp vụ đơn hàng, voucher, đánh giá |
| Payment Service | 8082 | Xử lý giao dịch thanh toán |

### Các tính năng chính

| Tính năng | Mô tả |
|---|---|
| Đăng nhập & JWT | Xác thực người dùng, cấp token |
| Tạo đơn hàng | Gửi lệnh qua Kafka, xử lý bất đồng bộ |
| Xem danh sách đơn | Lấy tất cả đơn theo customerId |
| Cập nhật đơn hàng | Thay đổi danh sách sản phẩm |
| Áp dụng voucher | Giảm giá theo mã |
| Thanh toán | Xử lý giao dịch, tự động cập nhật trạng thái đơn |
| Duyệt đơn hàng | Chuyển trạng thái sang APPROVED |
| Đánh giá | Đánh giá đơn hàng đã được duyệt (1-5 sao) |
| Thống kê | Tổng quan doanh thu và số đơn hàng |
| Quan sát | Distributed tracing (Zipkin), metrics (Prometheus/Grafana) |

### Luồng hoạt động

```
[Postman / Client]
        |
        v
[API Gateway :8080]   <- Xác thực JWT + Rate Limit (10 req/phút/IP)
        |
        +---> [User Service :8180]
        |           |-- POST /auth/login       -> Cấp JWT
        |           |-- POST /orders           -> Gửi Kafka (order-request)
        |           |-- GET  /orders           -> Lấy danh sách đơn
        |           |-- POST /orders/{id}/...  -> Các thao tác trên đơn hàng
        |
        +---> [Order Service :8181]
        |           |-- Kafka: order-request   -> Xử lý, lưu DB
        |           |-- Kafka: payment_succeed -> Cập nhật đơn: PAID
        |           |-- Kafka: payment_failed  -> Cập nhật đơn: CANCELLED
        |
        +---> [Payment Service :8082]
                    |-- POST /payments         -> Xử lý thanh toán
                    |-- GET  /payments/{id}    -> Kiểm tra trạng thái
                    |-- Kafka: payment_succeed / payment_failed
```

---

## 2. Demo / Preview

Sau khi khởi động, có thể truy cập các giao diện quản trị:

| URL | Mô tả |
|---|---|
| http://localhost:8761 | Eureka Dashboard — Xem trạng thái các service |
| http://localhost:9411 | Zipkin — Theo dõi luồng request giữa các service |
| http://localhost:9090 | Prometheus — Thu thập metrics |
| http://localhost:3000 | Grafana — Biểu đồ quan sát (admin / admin) |

### Các endpoint chính qua API Gateway (http://localhost:8080)

| Method | Endpoint | Auth | Mô tả |
|---|---|---|---|
| POST | /auth/login | Không cần | Đăng nhập, nhận JWT |
| POST | /orders | Bearer Token | Tạo đơn hàng |
| GET | /orders | Bearer Token | Lấy danh sách đơn hàng |
| GET | /orders/statistics | Bearer Token | Thống kê đơn hàng |
| POST | /orders/{id}/approve | Bearer Token | Duyệt đơn hàng |
| POST | /orders/{id}/voucher | Bearer Token | Áp dụng mã giảm giá |
| POST | /orders/{id}/rate | Bearer Token | Đánh giá đơn hàng |
| POST | /payments | Bearer Token | Tạo giao dịch thanh toán |
| GET | /payments/{id} | Bearer Token | Kiểm tra trạng thái thanh toán |
| DELETE | /actuator/cache/clear | Không cần | Xóa cache Gateway |

### Tài khoản test mặc định

| Username | Password | Trạng thái |
|---|---|---|
| user1 | 123456 | ACTIVE |
| user3 | 123456 | ACTIVE |
| user4 | 123456 | ACTIVE |

### Mã voucher giảm giá sẵn có

| Mã | Loại | Giá trị | Hạn sử dụng |
|---|---|---|---|
| DISCOUNT2023 | PERCENTAGE | Giảm 20% | Còn hạn |
| WINTER2023 | FIXED | Giảm 15,000 | Còn hạn |
| FALL2023 | PERCENTAGE | Giảm 10% | Còn hạn |

---

## 3. Công Nghệ Sử Dụng (Tech Stack)

| Nhóm | Công nghệ |
|---|---|
| Ngôn ngữ & Framework | Java 21, Spring Boot 3.5.6 |
| Kiến trúc | Microservices, DDD, Clean Architecture |
| API Gateway | Spring Cloud Gateway |
| Service Discovery | Netflix Eureka |
| Message Broker | Apache Kafka |
| Bảo mật | Spring Security, JWT (JJWT 0.12.6) |
| Cơ sở dữ liệu | MySQL 8.0 (3 database độc lập) |
| Cache | Redis 7, Caffeine Cache |
| Rate Limiting | Bucket4j |
| Theo dõi | Zipkin, Prometheus, Grafana, Micrometer |
| Triển khai | Docker, Docker Compose |
| Công cụ hỗ trợ | MapStruct, Lombok, OpenAPI/Swagger |

---

## 4. Cấu Trúc Thư Mục

```
swa_final_2-main/
|
|-- api_gateway/                        # Spring Cloud Gateway
|   |-- src/main/java/
|   |   `-- security/
|   |       |-- filter/
|   |       |   |-- GatewayJwtFilter.java       # Xác thực JWT mỗi request
|   |       |   `-- GatewayRateLimitingFilter.java  # Giới hạn 10 req/phút/IP
|   |       `-- jwt/
|   |           `-- JwtTokenProvider.java
|   `-- src/main/resources/application.yml  # Cấu hình routing
|
|-- discovery_server/                   # Eureka Server
|
|-- common/
|   `-- common_messaging/               # Các DTO dùng chung qua Kafka
|       `-- dto/
|           |-- request/OrderRequestEvent.java
|           `-- response/OrderResponseEvent.java
|
|-- user_service/
|   |-- user_domain/
|   |   |-- user_domain_core/           # Entity: User, Value Objects
|   |   `-- user_application_service/   # Use Cases, Ports
|   |-- user_dataaccess/                # JPA, MySQL Repository
|   |-- user_messaging/                 # Kafka Producer/Consumer
|   |-- user_container/                 # Entry point, REST Controllers
|   |   `-- rest/
|   |       |-- AuthController.java     # POST /auth/login
|   |       `-- OrderController.java    # /orders/**
|   `-- db.txt                          # SQL khởi tạo User DB
|
|-- order_service/
|   |-- order_domain/
|   |   |-- order_domain_core/          # Entity: Order, OrderItem, Voucher
|   |   `-- order_application_service/  # Use Cases, Ports
|   |       `-- handler/
|   |           `-- OrderCommandHandler.java
|   |-- order_dataaccess/               # JPA, MySQL Repository
|   |-- order_messaging/                # Kafka Consumers
|   |   `-- listener/
|   |       |-- OrderRequestConsumer.java    # Xử lý lệnh từ User Service
|   |       `-- PaymentResponseConsumer.java # Nhận kết quả thanh toán
|   |-- order_container/                # Entry point, Config
|   `-- db.txt                          # SQL khởi tạo Order DB (có voucher)
|
|-- payment_service/
|   |-- payment_domain/
|   |   |-- payment_domain_core/        # Entity: Payment, Events
|   |   `-- payment_application_service/ # Use Cases, Ports
|   |       `-- handler/
|   |           `-- ProcessPaymentCommandHandler.java
|   |-- payment_dataaccess/             # JPA, MySQL Repository, Gateway mock
|   |-- payment_messaging/              # Kafka Publisher & Listener
|   |   |-- publisher/PaymentKafkaPublisher.java
|   |   `-- listener/PaymentEventListener.java
|   |-- payment_container/              # Entry point, REST Controllers
|   |   `-- rest/
|   |       `-- PaymentController.java  # POST /payments, GET /payments/{id}
|   `-- db.sql                          # SQL khởi tạo Payment DB
|
|-- infra-compose.yml                   # Docker Compose khởi chạy toàn bộ hệ thống
`-- pom.xml                             # Root Parent POM
```

---

## 5. Cài Đặt (Installation)

### Bước 1: Yêu cầu tiên quyết

- Docker Desktop 4.x trở lên
- Java 21
- Maven 3.9+ (hoặc sử dụng mvnw kèm theo)

### Bước 2: Clone dự án

```bash
git clone <repository-url>
cd swa_final_2-main
```

### Bước 3: Build source code

Chạy từng lệnh theo thứ tự trên Windows (sử dụng `mvnw.cmd`):

```bash
# Build common
cd common\common_messaging && mvnw.cmd install -DskipTests -N && cd ..\..

# Build order_service theo thứ tự phụ thuộc
cd order_service\order_domain\order_domain_core && mvnw.cmd install -DskipTests && cd ..\..\..
cd order_service\order_domain\order_application_service && mvnw.cmd install -DskipTests && cd ..\..\..
cd order_service\order_dataaccess && mvnw.cmd install -DskipTests && cd ..\..
cd order_service\order_messaging && mvnw.cmd install -DskipTests && cd ..\..
cd order_service\order_container && mvnw.cmd package -DskipTests && cd ..\..

# Build payment_service
cd payment_service\payment_container && mvnw.cmd package -DskipTests && cd ..\..

# Build user_service (tương tự)
cd user_service\user_container && mvnw.cmd package -DskipTests && cd ..\..
```

### Bước 4: Khởi động bằng Docker Compose

```bash
docker compose -f infra-compose.yml up --build -d
```

Chờ khoảng **60-90 giây** để tất cả service khởi động và đăng ký với Eureka.

Kiểm tra trạng thái:
```bash
docker compose -f infra-compose.yml ps
```

### Bước 5: Khởi tạo cơ sở dữ liệu

```bash
# User DB (port 3310)
mysql -h 127.0.0.1 -P 3310 -u root -proot < user_service/db.txt

# Order DB (port 3311) — bao gồm sẵn dữ liệu voucher
mysql -h 127.0.0.1 -P 3311 -u root -proot < order_service/db.txt

# Payment DB (port 3308)
mysql -h 127.0.0.1 -P 3308 -u root -proot < payment_service/db.sql
```

### Bước 6: Xác nhận hệ thống hoạt động

Truy cập http://localhost:8761 và kiểm tra các service sau phải hiển thị trạng thái **UP**:

- USER-SERVICE
- ORDER-SERVICE
- PAYMENT-SERVICE
- API-GATEWAY

### Bước 7: Test nhanh

```bash
# Đăng nhập lấy token
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"username\": \"user1\", \"password\": \"123456\"}"
```

### Tắt hệ thống

```bash
# Dừng container, giữ dữ liệu
docker compose -f infra-compose.yml down

# Dừng và xóa toàn bộ dữ liệu
docker compose -f infra-compose.yml down -v
```

---

## 6. Chạy Test

### Unit Test (Domain Logic — không cần Docker)

```bash
cd order_service\order_domain\order_domain_core
mvnw.cmd test
# Kết quả: 19/19 tests PASSED
```

### Integration Test (cần build các module phụ thuộc trước)

```bash
cd order_service\order_container
mvnw.cmd test -Dspring.profiles.active=test
# Kết quả: 11/11 tests PASSED
```

### Payment Service Test

```bash
cd payment_service
..\order_service\order_container\mvnw.cmd test -Dspring.profiles.active=test
# Kết quả: BUILD SUCCESS — tất cả module
```