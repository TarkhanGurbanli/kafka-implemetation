# Book-Kafka Microservices Project

## 📋 Project Overview

Professional microservices architecture implementing event-driven communication between Book Service and Author Service using Apache Kafka.

## 🏗️ Architecture

```
book-kafka/
├── docker-compose.yml
├── README.md
└── services/
    ├── author-service/
    │   ├── build.gradle
    │   ├── settings.gradle
    │   └── src/
    │       └── main/
    │           ├── java/com/bookapp/author/
    │           │   ├── AuthorServiceApplication.java
    │           │   ├── config/
    │           │   │   └── KafkaConfig.java
    │           │   ├── controller/
    │           │   │   └── AuthorController.java
    │           │   ├── dto/
    │           │   │   ├── AuthorRequestDto.java
    │           │   │   ├── AuthorResponseDto.java
    │           │   │   └── BookEventDto.java
    │           │   ├── entity/
    │           │   │   ├── Author.java
    │           │   │   └── Book.java
    │           │   ├── event/
    │           │   │   ├── AuthorEvent.java
    │           │   │   ├── BookEvent.java
    │           │   │   └── EventType.java
    │           │   ├── exception/
    │           │   │   ├── AuthorNotFoundException.java
    │           │   │   ├── GlobalExceptionHandler.java
    │           │   │   └── InvalidAuthorDataException.java
    │           │   ├── repository/
    │           │   │   ├── AuthorRepository.java
    │           │   │   └── BookRepository.java
    │           │   ├── service/
    │           │   │   ├── AuthorService.java
    │           │   │   ├── BookConsumerService.java
    │           │   │   └── KafkaProducerService.java
    │           │   └── validator/
    │           │       └── AuthorValidator.java
    │           └── resources/
    │               └── application.yml
    └── book-service/
        ├── build.gradle
        ├── settings.gradle
        └── src/
            └── main/
                ├── java/com/bookapp/book/
                │   ├── BookServiceApplication.java
                │   ├── config/
                │   │   └── KafkaConfig.java
                │   ├── controller/
                │   │   └── BookController.java
                │   ├── dto/
                │   │   ├── AuthorEventDto.java
                │   │   ├── BookRequestDto.java
                │   │   └── BookResponseDto.java
                │   ├── entity/
                │   │   ├── Author.java
                │   │   └── Book.java
                │   ├── event/
                │   │   ├── AuthorEvent.java
                │   │   ├── BookEvent.java
                │   │   └── EventType.java
                │   ├── exception/
                │   │   ├── BookNotFoundException.java
                │   │   ├── GlobalExceptionHandler.java
                │   │   └── InvalidBookDataException.java
                │   ├── repository/
                │   │   ├── AuthorRepository.java
                │   │   └── BookRepository.java
                │   ├── service/
                │   │   ├── AuthorConsumerService.java
                │   │   ├── BookService.java
                │   │   └── KafkaProducerService.java
                │   └── validator/
                │       └── BookValidator.java
                └── resources/
                    └── application.yml
```

## 🎯 Kafka Topics Configuration

### Topic: `author-events`
- **Purpose**: Author lifecycle events (CREATE, UPDATE, DELETE)
- **Partitions**: 3
- **Replication Factor**: 1
- **Retention**: 7 days (168 hours)
- **Producer**: Author Service
- **Consumer**: Book Service (consumer-group: `book-service-group`)

### Topic: `book-events`
- **Purpose**: Book lifecycle events (CREATE, UPDATE, DELETE)
- **Partitions**: 3
- **Replication Factor**: 1
- **Retention**: 7 days (168 hours)
- **Producer**: Book Service
- **Consumer**: Author Service (consumer-group: `author-service-group`)

## ⚙️ Kafka Producer Configuration

### Author Service Producer
```yaml
Producer Settings:
  - bootstrap.servers: localhost:9092
  - acks: all (ensuring all replicas acknowledge)
  - retries: 3
  - batch.size: 32768 (32 KB)
  - linger.ms: 10 (wait 10ms to batch messages)
  - compression.type: snappy
  - max.in.flight.requests.per.connection: 5
  - enable.idempotence: true
```

### Book Service Producer
```yaml
Producer Settings:
  - bootstrap.servers: localhost:9092
  - acks: all
  - retries: 3
  - batch.size: 32768 (32 KB)
  - linger.ms: 10
  - compression.type: snappy
  - max.in.flight.requests.per.connection: 5
  - enable.idempotence: true
```

## 📥 Kafka Consumer Configuration

### Book Service Consumer (listening to author-events)
```yaml
Consumer Settings:
  - bootstrap.servers: localhost:9092
  - group.id: book-service-group
  - auto.offset.reset: earliest
  - enable.auto.commit: false (manual commit for reliability)
  - max.poll.records: 500
  - session.timeout.ms: 30000
  - heartbeat.interval.ms: 10000
  - concurrency: 3 (matches partition count)
```

### Author Service Consumer (listening to book-events)
```yaml
Consumer Settings:
  - bootstrap.servers: localhost:9092
  - group.id: author-service-group
  - auto.offset.reset: earliest
  - enable.auto.commit: false
  - max.poll.records: 500
  - session.timeout.ms: 30000
  - heartbeat.interval.ms: 10000
  - concurrency: 3 (matches partition count)
```

## 🔄 Event Flow

### Author Service Events
1. **Author Created** → Publishes `AuthorEvent(CREATED)` to `author-events` topic
2. **Author Updated** → Publishes `AuthorEvent(UPDATED)` to `author-events` topic
3. **Author Deleted** → Publishes `AuthorEvent(DELETED)` to `author-events` topic
4. **Consumes** `BookEvent` from `book-events` topic → Updates local Book cache

### Book Service Events
1. **Book Created** → Publishes `BookEvent(CREATED)` to `book-events` topic
2. **Book Updated** → Publishes `BookEvent(UPDATED)` to `book-events` topic
3. **Book Deleted** → Publishes `BookEvent(DELETED)` to `book-events` topic
4. **Consumes** `AuthorEvent` from `author-events` topic → Updates local Author cache

## 🗄️ Database Configuration

### Author Service Database
- **Host**: localhost:5433
- **Database**: authordb
- **Tables**: authors, books (cache table)

### Book Service Database
- **Host**: localhost:5434
- **Database**: bookdb
- **Tables**: books, authors (cache table)

## 🚀 Running the Project

### 1. Start Infrastructure
```bash
docker-compose up -d
```

### 2. Verify Kafka is Ready
```bash
# Check Kafka UI
http://localhost:8085

# Check topics
docker exec -it kafka kafka-topics --bootstrap-server localhost:9092 --list
```

### 3. Start Author Service
```bash
cd services/author-service
./gradlew bootRun
```

### 4. Start Book Service
```bash
cd services/book-service
./gradlew bootRun
```

## 📡 API Endpoints

### Author Service (Port: 8081)

#### Create Author
```http
POST http://localhost:8081/api/authors
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john.doe@example.com",
  "bio": "Famous author"
}
```

#### Update Author
```http
PUT http://localhost:8081/api/authors/{id}
Content-Type: application/json

{
  "name": "John Doe Updated",
  "email": "john.updated@example.com",
  "bio": "Updated bio"
}
```

#### Delete Author
```http
DELETE http://localhost:8081/api/authors/{id}
```

#### Get All Authors
```http
GET http://localhost:8081/api/authors
```

### Book Service (Port: 8082)

#### Create Book
```http
POST http://localhost:8082/api/books
Content-Type: application/json

{
  "title": "Clean Code",
  "isbn": "978-0132350884",
  "authorId": 1,
  "publishYear": 2008
}
```

#### Update Book
```http
PUT http://localhost:8082/api/books/{id}
Content-Type: application/json

{
  "title": "Clean Code Updated",
  "isbn": "978-0132350884",
  "authorId": 1,
  "publishYear": 2008
}
```

#### Delete Book
```http
DELETE http://localhost:8082/api/books/{id}
```

#### Get All Books
```http
GET http://localhost:8082/api/books
```

## 🛡️ Exception Handling

### Author Service Exceptions
- `AuthorNotFoundException`: Thrown when author is not found
- `InvalidAuthorDataException`: Thrown for validation errors
- `IllegalArgumentException`: For illegal arguments

### Book Service Exceptions
- `BookNotFoundException`: Thrown when book is not found
- `InvalidBookDataException`: Thrown for validation errors
- `IllegalArgumentException`: For illegal arguments

All exceptions are handled by `GlobalExceptionHandler` with proper HTTP status codes and error messages.

## 📊 Monitoring

### Kafka UI
- **URL**: http://localhost:8085
- **Features**:
    - View topics and partitions
    - Monitor consumer groups
    - View messages
    - Track consumer lag

### Health Checks
- Author Service: `http://localhost:8081/actuator/health`
- Book Service: `http://localhost:8082/actuator/health`

## 🔍 Key Features

1. **Generic Kafka Producer**: Single method handles all event publishing
2. **Idempotent Producers**: Ensures exactly-once semantics
3. **Manual Offset Commit**: Better control over message processing
4. **Batch Processing**: Optimized with linger.ms and batch.size
5. **Compression**: Snappy compression for network efficiency
6. **Validation**: Input validation on all DTOs
7. **Global Exception Handling**: Centralized error management
8. **Health Checks**: Database and Kafka health monitoring

## 📝 Technology Stack

- **Java**: 17
- **Spring Boot**: 3.2.0
- **Kafka**: 7.4.0 (Confluent Platform)
- **PostgreSQL**: 15
- **Gradle**: 8.x
- **Docker**: For infrastructure

## 🎓 Learning Points

1. **Event-Driven Architecture**: Loosely coupled services
2. **Kafka Best Practices**: Proper producer/consumer configuration
3. **Microservices Communication**: Asynchronous messaging
4. **Data Consistency**: Eventual consistency pattern
5. **Error Handling**: Robust exception management
6. **Validation**: Multi-layer validation strategy