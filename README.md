# SWA Microservices — He Thong Dat Hang & Thanh Toan

---

## 1. Gioi Thieu

**SWA Microservices** la mot he thong backend quan ly toan bo quy trinh dat hang va thanh toan, duoc xay dung tren nen tang kien truc **Microservices** ket hop voi **Domain-Driven Design (DDD)** va **Clean Architecture**.

He thong gom 5 service hoat dong doc lap, giao tiep voi nhau thong qua **Apache Kafka** (bat dong bo) va duoc dieu phoi boi **API Gateway** su dung **Spring Cloud Gateway**. Moi request deu duoc bao ve boi **JWT**, kiem soat tan suat boi **Rate Limiter (Bucket4j)** va co the cache phan hoi qua **Redis/Caffeine**.

### Cac dich vu chinh

| Service | Port | Chuc nang |
|---|---|---|
| API Gateway | 8080 | Dieu phoi, xac thuc JWT, Rate Limit, Cache |
| Discovery Server | 8761 | Quan ly dinh danh service (Eureka) |
| User Service | 8180 | Quan ly nguoi dung, xac thuc, dieu phoi lenh dat hang |
| Order Service | 8181 | Xu ly nghiep vu don hang, voucher, danh gia |
| Payment Service | 8082 | Xu ly giao dich thanh toan |

### Cac tinh nang chinh

| Tinh nang | Mo ta |
|---|---|
| Dang nhap & JWT | Xac thuc nguoi dung, cap token |
| Tao don hang | Gui lenh qua Kafka, xu ly bat dong bo |
| Xem danh sach don | Lay tat ca don theo customerId |
| Cap nhat don hang | Thay doi danh sach san pham |
| Ap dung voucher | Giam gia theo ma |
| Thanh toan | Xu ly giao dich, tu dong cap nhat trang thai don |
| Duyet don hang | Chuyen trang thai sang APPROVED |
| Danh gia | Danh gia don hang da duoc duyet (1-5 sao) |
| Thong ke | Tong quan doanh thu va so don hang |
| Quan sat | Distributed tracing (Zipkin), metrics (Prometheus/Grafana) |

### Luong hoat dong

```
[Postman / Client]
        |
        v
[API Gateway :8080]   <- Xac thuc JWT + Rate Limit (10 req/phut/IP)
        |
        +---> [User Service :8180]
        |           |-- POST /auth/login       -> Cap JWT
        |           |-- POST /orders           -> Gui Kafka (order-request)
        |           |-- GET  /orders           -> Lay danh sach don
        |           |-- POST /orders/{id}/...  -> Cac thao tac tren don hang
        |
        +---> [Order Service :8181]
        |           |-- Kafka: order-request   -> Xu ly, luu DB
        |           |-- Kafka: payment_succeed -> Cap nhat don: PAID
        |           |-- Kafka: payment_failed  -> Cap nhat don: CANCELLED
        |
        +---> [Payment Service :8082]
                    |-- POST /payments         -> Xu ly thanh toan
                    |-- GET  /payments/{id}    -> Kiem tra trang thai
                    |-- Kafka: payment_succeed / payment_failed
```

---

## 2. Demo / Preview

Sau khi khoi dong, co the truy cap cac giao dien quan tri:

| URL | Mo ta |
|---|---|
| http://localhost:8761 | Eureka Dashboard — Xem trang thai cac service |
| http://localhost:9411 | Zipkin — Theo doi luong request giua cac service |
| http://localhost:9090 | Prometheus — Thu thap metrics |
| http://localhost:3000 | Grafana — Bieu do quan sat (admin / admin) |

### Cac endpoint chinh qua API Gateway (http://localhost:8080)

| Method | Endpoint | Auth | Mo ta |
|---|---|---|---|
| POST | /auth/login | Khong can | Dang nhap, nhan JWT |
| POST | /orders | Bearer Token | Tao don hang |
| GET | /orders | Bearer Token | Lay danh sach don hang |
| GET | /orders/statistics | Bearer Token | Thong ke don hang |
| POST | /orders/{id}/approve | Bearer Token | Duyet don hang |
| POST | /orders/{id}/voucher | Bearer Token | Ap dung ma giam gia |
| POST | /orders/{id}/rate | Bearer Token | Danh gia don hang |
| POST | /payments | Bearer Token | Tao giao dich thanh toan |
| GET | /payments/{id} | Bearer Token | Kiem tra trang thai thanh toan |
| DELETE | /actuator/cache/clear | Khong can | Xoa cache Gateway |

### Tai khoan test mac dinh

| Username | Password | Trang thai |
|---|---|---|
| user1 | 123456 | ACTIVE |
| user3 | 123456 | ACTIVE |
| user4 | 123456 | ACTIVE |

### Ma voucher giam gia san co

| Ma | Loai | Gia tri | Han su dung |
|---|---|---|---|
| DISCOUNT2023 | PERCENTAGE | Giam 20% | Con han |
| WINTER2023 | FIXED | Giam 15,000 | Con han |
| FALL2023 | PERCENTAGE | Giam 10% | Con han |

---

## 3. Cong Nghe Su Dung (Tech Stack)

| Nhom | Cong nghe |
|---|---|
| Ngon ngu & Framework | Java 21, Spring Boot 3.5.6 |
| Kien truc | Microservices, DDD, Clean Architecture |
| API Gateway | Spring Cloud Gateway |
| Service Discovery | Netflix Eureka |
| Message Broker | Apache Kafka |
| Bao mat | Spring Security, JWT (JJWT 0.12.6) |
| Co so du lieu | MySQL 8.0 (3 database doc lap) |
| Cache | Redis 7, Caffeine Cache |
| Rate Limiting | Bucket4j |
| Theo doi | Zipkin, Prometheus, Grafana, Micrometer |
| Trien khai | Docker, Docker Compose |
| Cong cu ho tro | MapStruct, Lombok, OpenAPI/Swagger |

---

## 4. Cau Truc Thu Muc

```
swa_final_2-main/
|
|-- api_gateway/                        # Spring Cloud Gateway
|   |-- src/main/java/
|   |   `-- security/
|   |       |-- filter/
|   |       |   |-- GatewayJwtFilter.java       # Xac thuc JWT moi request
|   |       |   `-- GatewayRateLimitingFilter.java  # Gioi han 10 req/phut/IP
|   |       `-- jwt/
|   |           `-- JwtTokenProvider.java
|   `-- src/main/resources/application.yml  # Cau hinh routing
|
|-- discovery_server/                   # Eureka Server
|
|-- common/
|   `-- common_messaging/               # Cac DTO dung chung qua Kafka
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
|   `-- db.txt                          # SQL khoi tao User DB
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
|   |       |-- OrderRequestConsumer.java    # Xu ly lenh tu User Service
|   |       `-- PaymentResponseConsumer.java # Nhan ket qua thanh toan
|   |-- order_container/                # Entry point, Config
|   `-- db.txt                          # SQL khoi tao Order DB (co voucher)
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
|   `-- db.sql                          # SQL khoi tao Payment DB
|
|-- infra-compose.yml                   # Docker Compose khoi chay toan bo he thong
`-- pom.xml                             # Root Parent POM
```

---

## 5. Cai Dat (Installation)

### Buoc 1: Yeu cau tien quyet

- Docker Desktop 4.x tro len
- Java 21
- Maven 3.9+ (hoac su dung mvnw kem theo)

### Buoc 2: Clone du an

```bash
git clone <repository-url>
cd swa_final_2-main
```

### Buoc 3: Build source code

Chay tung lenh theo thu tu tren Windows (su dung `mvnw.cmd`):

```bash
# Build common
cd common\common_messaging && mvnw.cmd install -DskipTests -N && cd ..\..

# Build order_service theo thu tu phu thuoc
cd order_service\order_domain\order_domain_core && mvnw.cmd install -DskipTests && cd ..\..\..
cd order_service\order_domain\order_application_service && mvnw.cmd install -DskipTests && cd ..\..\..
cd order_service\order_dataaccess && mvnw.cmd install -DskipTests && cd ..\..
cd order_service\order_messaging && mvnw.cmd install -DskipTests && cd ..\..
cd order_service\order_container && mvnw.cmd package -DskipTests && cd ..\..

# Build payment_service
cd payment_service\payment_container && mvnw.cmd package -DskipTests && cd ..\..

# Build user_service (tuong tu)
cd user_service\user_container && mvnw.cmd package -DskipTests && cd ..\..
```

### Buoc 4: Khoi dong bang Docker Compose

```bash
docker compose -f infra-compose.yml up --build -d
```

Cho khoang **60-90 giay** de tat ca service khoi dong va dang ky voi Eureka.

Kiem tra trang thai:
```bash
docker compose -f infra-compose.yml ps
```

### Buoc 5: Khoi tao co so du lieu

```bash
# User DB (port 3310)
mysql -h 127.0.0.1 -P 3310 -u root -proot < user_service/db.txt

# Order DB (port 3311) — bao gom san du lieu voucher
mysql -h 127.0.0.1 -P 3311 -u root -proot < order_service/db.txt

# Payment DB (port 3308)
mysql -h 127.0.0.1 -P 3308 -u root -proot < payment_service/db.sql
```

### Buoc 6: Xac nhan he thong hoat dong

Truy cap http://localhost:8761 va kiem tra cac service sau phai hien thi trang thai **UP**:

- USER-SERVICE
- ORDER-SERVICE
- PAYMENT-SERVICE
- API-GATEWAY

### Buoc 7: Test nhanh

```bash
# Dang nhap lay token
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"username\": \"user1\", \"password\": \"123456\"}"
```

### Tat he thong

```bash
# Dung container, giu du lieu
docker compose -f infra-compose.yml down

# Dung va xoa toan bo du lieu
docker compose -f infra-compose.yml down -v
```

---

## 6. Chay Test

### Unit Test (Domain Logic — khong can Docker)

```bash
cd order_service\order_domain\order_domain_core
mvnw.cmd test
# Ket qua: 19/19 tests PASSED
```

### Integration Test (can build cac module phu thuoc truoc)

```bash
cd order_service\order_container
mvnw.cmd test -Dspring.profiles.active=test
# Ket qua: 11/11 tests PASSED
```

### Payment Service Test

```bash
cd payment_service
..\order_service\order_container\mvnw.cmd test -Dspring.profiles.active=test
# Ket qua: BUILD SUCCESS — tat ca module
```