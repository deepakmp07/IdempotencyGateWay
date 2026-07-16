# Idempotent Payment Processing System

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue)
![License](https://img.shields.io/badge/license-MIT-lightgrey)

A production-grade payment processing system built with Spring Boot that guarantees **idempotent payment execution** — even under retries, duplicate requests, concurrent requests, and partial failures.

A payment request sent with the same idempotency key is processed **exactly once**, no matter how many times the client retries.

---

## Table of Contents

- [Problem Statement](#problem-statement)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Key Concepts](#key-concepts)
- [Key Features](#key-features)
  - [Idempotent Payment Processing](#1-idempotent-payment-processing)
  - [Request Deduplication](#2-request-deduplication)
  - [Concurrency Handling](#3-concurrency-handling)
  - [Payment State Machine](#4-payment-state-machine)
  - [Failure Handling](#5-failure-handling)
  - [Recovery Flow](#6-recovery-flow)
- [Database Design](#database-design)
- [API Reference](#api-reference)
- [Getting Started](#getting-started)
- [Testing](#testing)
- [Future Improvements](#future-improvements)
- [Contributing](#contributing)
- [License](#license)

---

## Problem Statement

In real-world payment systems, clients retry requests due to:

- Network failures
- Request timeouts
- Server-side errors
- Client-side retry logic

**Example failure scenario:**

```
Client                          Payment Service
  |                                    |
  |----- POST /createpayment --------->|
  |      Idempotency-Key: abc123       |
  |                                    |
  |                             Payment processed ✅
  |                                    |
  |X---- Response lost (network fail) -|
  |                                    |
  |----- Client retries request ------>|
  |      Idempotency-Key: abc123       |
```

**Without idempotency handling:**

| Attempt | Result |
|---|---|
| Payment 1 | ₹1000 — SUCCESS |
| Payment 2 (retry) | ₹1000 — SUCCESS |
| **Outcome** | **Customer charged twice ❌** |

**With this system:**

| Attempt | Result |
|---|---|
| Payment 1 | ₹1000 — SUCCESS |
| Payment 2 (retry) | Existing result returned ✅ |
| **Outcome** | **Customer charged once** |

---

## Architecture

```
                        Client
                          │
                          │  Idempotency-Key Header
                          ▼
                  Payment Controller
                          │
                          ▼
                   Payment Service
                     ╱         ╲
                    ╱           ╲
                   ▼             ▼
        Idempotency Service   Payment Gateway
                   │             │
                   ▼             ▼
              PostgreSQL    Stripe / Fake Gateway
                   │
                   ▼
            Recovery Service
```

---

## Tech Stack

**Backend**
- Java 21
- Spring Boot
- Spring Data JPA / Hibernate
- PostgreSQL

**Testing**
- JUnit
- Spring Boot Test
- Fake Payment Gateway (for local/integration testing)

---

## Key Concepts

- Idempotency keys
- Database-level locking
- Transactional guarantees
- Failure classification & recovery
- Distributed system design principles

---

## Key Features

### 1. Idempotent Payment Processing

Every payment request must include a unique idempotency key:

```
POST /payments
Idempotency-Key: payment_12345
```

For each key, the system persists:

| Field | Description |
|---|---|
| `idempotency_key` | Unique client-supplied request identifier |
| `status` | `IN_PROGRESS`, `SUCCESS`, or `FAILED` |
| `request_hash` | Hash of the request body, to detect key reuse with different payloads |
| `response` | Cached response returned on retry |
| `created_time` | Timestamp of first attempt |

### 2. Request Deduplication

**First request:**

```
Payment Request
      │
      ▼
Create Idempotency Record (status = IN_PROGRESS)
      │
      ▼
Process Payment
      │
      ▼
Mark SUCCESS
```

**Retry with the same key:**

```
Same Idempotency-Key
      │
      ▼
Existing Record Found
      │
      ▼
Return Cached Response
```

### 3. Concurrency Handling

Concurrent requests with the same idempotency key are handled with database-level pessimistic locking, ensuring only one thread executes the payment while others wait and read the final result.

```
Thread A (payment_123)         Thread B (payment_123)
      │                                │
      ▼                                │
Acquire Lock                      Waiting on lock
      │
      ▼
Process Payment
      │
      ▼
SUCCESS  ──────────────────────►  Reads existing result
```

Implemented via:

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
```

This guarantees a single payment execution per idempotency key, even under simultaneous requests.

### 4. Payment State Machine

```
              START
                │
                ▼
          IN_PROGRESS
           ╱        ╲
          ▼           ▼
      SUCCESS       FAILED
```

| Status | Meaning |
|---|---|
| `IN_PROGRESS` | Payment execution has started |
| `SUCCESS` | Payment completed successfully |
| `FAILED` | Payment permanently failed |

### 5. Failure Handling

Failures are classified so the system knows whether to give up or retry.

**Business failure** (permanent — e.g. insufficient balance, invalid payment details)

```
IN_PROGRESS → FAILED
```

**Transient failure** (temporary — e.g. gateway timeout, network issue)

```
IN_PROGRESS → (stays IN_PROGRESS) → picked up by Recovery Service
```

### 6. Recovery Flow

A scheduled job finds payments stuck in `IN_PROGRESS` past a timeout threshold and retries them.

```
Recovery Scheduler
        │
        ▼
Find stale IN_PROGRESS payments
        │
        ▼
Retry payment processing
        │
        ▼
Update final status
```

---

## Database Design

**`idempotency_record`**

| Column | Type | Description |
|---|---|---|
| `id` | bigint | Primary key |
| `idempotency_key` | varchar (unique) | Client-supplied key |
| `request_hash` | varchar | Hash of request payload |
| `status` | varchar | `IN_PROGRESS` \| `SUCCESS` \| `FAILED` |
| `response` | jsonb | Cached response body |
| `created_at` | timestamp | First attempt time |
| `updated_at` | timestamp | Last update time |

**Example row:**

```json
{
  "idempotency_key": "payment_123",
  "status": "SUCCESS",
  "response": {
    "paymentId": 987,
    "amount": 1000
  }
}
```

---

## API Reference

### Create Payment

```
POST /api/payment/createpayment
```

**Headers**

```
Idempotency-Key: payment_123
Content-Type: application/json
```

**Request Body**

```json
{
  "amount": 1000,
  "currency": "INR"
}
```

**Response — first request**

```json
{
  "paymentId": "pay_123",
  "status": "SUCCESS"
}
```

**Response — retry with same key**

```json
{
  "paymentId": "pay_123",
  "status": "SUCCESS"
}
```

> The identical response is returned — no new payment is created.

---

## Getting Started

### Prerequisites

- Java 21+
- Maven (or use the included `mvnw` wrapper)
- PostgreSQL 13+ running locally or accessible remotely

### 1. Clone the repository

```bash
git clone <repository-url>
cd <repository-directory>
```

### 2. Configure the database

Update `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/payment
spring.datasource.username=postgres
spring.datasource.password=password
```

### 3. Run the application

```bash
./mvnw spring-boot:run
```

The service will start on `http://localhost:8080` by default.

---

## Testing

Integration tests cover the core guarantees of the system:

**Duplicate request handling**

```
Request 1 → SUCCESS
Request 2 (same Idempotency-Key) → Same response, no duplicate payment
```

**Concurrent request handling**

```
Thread 1 ─┐
          ├─► Payment Service ─► Only one payment execution
Thread 2 ─┘
```

Run tests with:

```bash
./mvnw test
```

---

## Future Improvements

- [ ] Redis-based idempotency cache
- [ ] Kafka-based payment events
- [ ] Outbox pattern for reliable event publishing
- [ ] Distributed locking via Redis
- [ ] Metrics with Prometheus + Grafana
- [ ] Kubernetes deployment manifests
- [ ] Multi-region support

---

## Contributing

Contributions are welcome. Please open an issue to discuss significant changes before submitting a pull request, and make sure new functionality is covered by tests.

## License

This project is licensed under the MIT License. See the `LICENSE` file for details.
