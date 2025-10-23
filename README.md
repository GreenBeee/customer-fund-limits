# Customer Fund Limits

A microservices-based system for processing fund load requests with configurable velocity limits. Built with Spring Boot, Kafka, and Docker.

## Overview

This system processes fund load transactions and enforces the following limits per customer:
- **Daily Limit**: $5,000 maximum per day
- **Weekly Limit**: $20,000 maximum per week (Monday-Sunday)
- **Daily Transaction Count**: Maximum 3 transactions per day

## Architecture
                                ┌─────────────────────────────────┐
                                │         User / Client           │
                                └────────────┬────────────────────┘
                                             │
                                    HTTP POST (file upload)
                                             │
                          ┌──────────────────▼───────────────────┐
                          │   Fund Load Producer (Port 8081)     │
                          │   - REST API for file upload         │
                          │   - Parses JSON lines                │
                          │   - Validates input                  │
                          │   - Produces Kafka messages          │
                          └──────────────────┬───────────────────┘
                                             │
                                      Kafka Topic:
                                   fund-load-requests
                                             │
                          ┌──────────────────▼───────────────────┐
                          │      Apache Kafka (Ports 9092)       │
                          │      Message Broker (KRaft Mode)     │
                          └──────────────────┬───────────────────┘
                                             │
                                    Kafka Streams Processing
                                             │
                          ┌──────────────────▼───────────────────┐
                          │  Fund Load Processor (Port 8080)     │
                          │  - Kafka Streams processing          │
                          │  - Business logic & validation       │
                          │  - Checks velocity limits            │
                          │  - Stores in H2 database             │
                          └──────────────────┬───────────────────┘
                                             │
                                      Kafka Topic:
                                   fund-load-responses
                                             │
                          ┌──────────────────▼───────────────────┐
                          │      Apache Kafka (Message Broker)   │
                          └──────────────────┬───────────────────┘
                                             │
                                    Kafka Consumer Group
                                             │
                          ┌──────────────────▼───────────────────┐
                          │   Fund Load Consumer (Port 8082)     │
                          │   - Consumes responses               │
                          │   - Writes to output.txt             │
                          │   - Provides REST API for output     │
                          └──────────────────┬───────────────────┘
                                             │
                                      output/output.txt
## Technology Stack

- **Java 25** - Programming language
- **Spring Boot 3.5.6** - Application framework
- **Apache Kafka** - Event streaming platform
- **Kafka Streams** - Stream processing
- **H2 Database** - In-memory database
- **Docker & Docker Compose** - Containerization
- **Maven** - Build tool
- **Lombok** - Code generation

## Quick Start

### Prerequisites
- Docker 20.10+
- Docker Compose 1.29+

### 1. Start the Application

```bash
docker-compose build --no-cache
docker-compose up
```

### 2. Upload a File

```bash
curl -X POST [http://localhost:8081/v1/fundupload](http://localhost:8081/v1/fundupload) -F "file=@input.txt"
```
**Sample [input.txt](fundloadproducer/src/main/resources/input.txt)**

### 3. View Output

```bash
# Via API
curl http://localhost:8081/v1/output

# Via file
cat output/output.txt
```

**Sample [output.txt](fundloadconsumer/src/main/resources/output.txt)**

## API Endpoints

### Producer Service (Port 8081)

| Method | Endpoint               | Description                                                             |
|--------|------------------------|-------------------------------------------------------------------------|
| POST   | `/v1/fundupload`       | Upload JSON file for processing                                         |
| GET    | `/v1/fundupload/input` | This will trigger sample input.txt for processing (for testing purpose) |
| GET    | `/v1/output`           | Retrieve output content                                                 |
| GET    | `/v1/output/download`  | Download output file                                                    |
| DELETE | `/v1/output`           | Clear output file                                                       |

### Actuator Endpoint (Ports 8080, 8081, 8082)
`/actuator/health`


## Business Rules

### Velocity Limits

| Limit Type | Value | Period |
|------------|-------|--------|
| Daily Amount | $5,000 | Per customer per day (UTC) |
| Weekly Amount | $20,000 | Per customer per week (Mon-Sun, UTC) |
| Daily Count | 3 transactions | Per customer per day |

### Decision Logic

A transaction is **accepted** only if ALL three limits are satisfied:
✓ Current day total + new amount ≤ 5,000 ✓ Current week total + new amount ≤20,000 ✓ Current day transaction count < 3

**Additional Rules:*
- Duplicate transaction IDs are ignored (idempotency)
- Only accepted transactions count toward future limit calculations
- All timestamps are processed in UTC timezone
- Week starts Monday 00:00:00 UTC, ends Sunday 23:59:59 UTC

## Local Development
### Prerequisites
- Java 25
- Maven 3.9+
- Kafka (running locally or via Docker)


```bash
mvn clean install
```

### Start Services:

```bash
# Terminal 1: Start Processor
cd fundloadprocessor
mvn spring-boot:run

# Terminal 2: Start Producer
cd fundloadproducer
mvn spring-boot:run

# Terminal 3: Start Consumer
cd fundloadconsumer
mvn spring-boot:run
```