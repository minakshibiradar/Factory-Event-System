# Factory Event System - Backend Intern Assignment

A high-performance backend system for processing factory machine events with deduplication, validation, and real-time statistics.

## Technology Stack

- **Language**: Java 17
- **Framework**: Spring Boot 3.2.0
- **Database**: H2 (embedded, in-memory)
- **Build Tool**: Maven
- **Testing**: JUnit 5

## Architecture

### Layered Architecture

```
┌─────────────────────────────────────┐
│   Controller Layer (REST API)       │
│   - EventController                 │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│   Service Layer (Business Logic)    │
│   - EventService                    │
│   - EventValidator                  │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│   Repository Layer (Data Access)    │
│   - EventRepository (JPA)           │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│   Database Layer (H2)               │
│   - Events Table                    │
└─────────────────────────────────────┘
```

### Components

1. **EventController**: REST endpoints for event ingestion and queries
2. **EventService**: Core business logic for processing events
3. **EventValidator**: Validation rules enforcement
4. **EventRepository**: JPA repository with custom queries
5. **Event Entity**: Domain model with deduplication support

## Data Model

### Events Table Schema

```sql
CREATE TABLE events (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_id VARCHAR(255) UNIQUE NOT NULL,
    event_time TIMESTAMP NOT NULL,
    received_time TIMESTAMP NOT NULL,
    machine_id VARCHAR(255) NOT NULL,
    duration_ms BIGINT NOT NULL,
    defect_count INT NOT NULL,
    line_id VARCHAR(255),
    factory_id VARCHAR(255),
    payload_hash INT NOT NULL,
    
    INDEX idx_event_id (event_id),
    INDEX idx_machine_time (machine_id, event_time),
    INDEX idx_event_time (event_time)
);
```

### Key Design Decisions

- **Unique constraint on eventId**: Prevents duplicate event IDs at database level
- **Composite indexes**: Optimizes queries by machineId and time range
- **payload_hash**: Fast comparison for detecting payload changes
- **receivedTime**: Server-set timestamp for update ordering

## Dedupe/Update Logic

### How It Works

1. **Payload Hash Calculation**: Each event's payload is hashed using Java's `Objects.hash()` on all relevant fields (eventTime, machineId, durationMs, defectCount, lineId, factoryId)

2. **Deduplication Decision Tree**:
   ```
   Event arrives
   ├─ eventId exists in DB?
   │  ├─ NO → Accept (new event)
   │  └─ YES → Check payload hash
   │     ├─ SAME hash → Dedupe (identical duplicate)
   │     └─ DIFFERENT hash → Compare receivedTime
   │        ├─ Newer receivedTime → Update (replace old data)
   │        └─ Older receivedTime → Ignore (treat as dedupe)
   ```

3. **Winning Record Logic**:
    - receivedTime is **always set by server** (ignores client-provided value)
    - Later receivedTime wins (assumes newer data is more accurate)
    - Older receivedTime events are silently ignored

### Example Scenarios

**Scenario 1: Identical Duplicate**
```
Event 1: {eventId: "E-1", durationMs: 1000, defectCount: 0}
Event 2: {eventId: "E-1", durationMs: 1000, defectCount: 0}
Result: Event 2 is deduped
```

**Scenario 2: Update (Newer)**
```
Event 1: {eventId: "E-1", durationMs: 1000} at T1
Event 2: {eventId: "E-1", durationMs: 2000} at T2 (T2 > T1)
Result: Event 2 updates Event 1
```

**Scenario 3: Ignored (Older)**
```
Event 1: {eventId: "E-1", durationMs: 1000} at T2
Event 2: {eventId: "E-1", durationMs: 2000} at T1 (T1 < T2)
Result: Event 2 is ignored (deduped)
```

## Thread-Safety

### Mechanisms

1. **Synchronized Method**: `processBatch()` is synchronized to prevent concurrent modifications
   ```java
   @Transactional
   public synchronized BatchResponse processBatch(...)
   ```

2. **Database Constraints**: Unique constraint on eventId prevents duplicate insertions at DB level

3. **Transactional Semantics**: `@Transactional` ensures atomic operations
    - All-or-nothing for each batch
    - Rollback on errors
    - Isolation from concurrent reads

4. **ConcurrentHashMap**: In-memory cache uses thread-safe map (future enhancement)

### Why Thread-Safe?

- Multiple sensors push concurrently (real-world scenario)
- Prevents race conditions during deduplication checks
- Ensures consistent counts (accepted/deduped/updated/rejected)
- No data corruption from concurrent writes

### Trade-offs

- **Synchronized method**: Simple but reduces throughput under high concurrency
- **Alternative**: Row-level locking with pessimistic locking or optimistic locking (more complex)
- **Decision**: Simplicity and correctness over maximum throughput for this assignment

## Performance Strategy

### Target: Process 1000 events in < 1 second

### Optimizations Implemented

1. **Batch Processing**
    - Hibernate batch insert configuration (`batch_size=50`)
    - `saveAll()` instead of individual saves
    - Order inserts/updates for better batching

2. **Database Indexing**
    - Unique index on eventId for O(1) lookup
    - Composite indexes on (machineId, eventTime)
    - Covering indexes for common queries

3. **Connection Pooling**
    - HikariCP with 20 max connections
    - 5 minimum idle connections
    - Reuse connections across requests

4. **In-Memory Database**
    - H2 runs in-memory (no disk I/O)
    - Extremely fast for development/testing

5. **Efficient Queries**
    - Native COUNT and SUM queries (no object mapping overhead)
    - COALESCE for null handling in database
    - WHERE clauses use indexed columns

### Measured Performance

See `BENCHMARK.md` for actual timing results.

## Validation Rules

### Business Rules Enforced

1. **Duration Validation**
    - Must be >= 0
    - Must be <= 6 hours (21,600,000 ms)
    - Reject: `INVALID_DURATION`

2. **Event Time Validation**
    - Cannot be > 15 minutes in the future
    - Reject: `FUTURE_EVENT_TIME`

3. **Required Fields**
    - eventId, eventTime, machineId, durationMs, defectCount
    - Reject: `MISSING_*` errors

4. **Special Defect Rule**
    - defectCount = -1 means "unknown"
    - Store event but exclude from defect calculations

## Edge Cases & Assumptions

### Edge Cases Handled

1. **Boundary Times**: start is inclusive, end is exclusive
2. **Zero Defects**: Valid, included in calculations
3. **Unknown Defects**: -1 stored but ignored in stats
4. **Concurrent Duplicates**: Synchronized processing prevents race conditions
5. **Empty Batches**: Returns zeros for all counts
6. **Invalid JSON**: Caught and returned as rejection

### Assumptions Made

1. **receivedTime**: Always set by server, client value ignored
2. **Time Windows**: Use eventTime (not receivedTime) for queries
3. **Machine IDs**: Case-sensitive string matching
4. **Clock Skew**: 15-minute future tolerance handles minor clock differences
5. **Update Ordering**: receivedTime is monotonically increasing for same eventId

### Trade-offs

1. **Synchronized vs Lock-Free**
    - Chose synchronized for simplicity
    - Could use optimistic locking for higher throughput

2. **In-Memory vs Persistent DB**
    - H2 in-memory for fast local development
    - Production would use PostgreSQL/MySQL

3. **Eager vs Lazy Loading**
    - Eager loading for stats queries
    - Avoids N+1 query problem

## API Endpoints

### 1. Batch Ingestion

```http
POST /events/batch
Content-Type: application/json

[
  {
    "eventId": "E-1",
    "eventTime": "2026-01-15T10:00:00Z",
    "receivedTime": "2026-01-15T10:00:01Z",
    "machineId": "M-001",
    "durationMs": 1000,
    "defectCount": 0,
    "lineId": "L-01",
    "factoryId": "F-01"
  }
]

Response:
{
  "accepted": 1,
  "deduped": 0,
  "updated": 0,
  "rejected": 0,
  "rejections": []
}
```

### 2. Machine Statistics

```http
GET /stats?machineId=M-001&start=2026-01-15T00:00:00Z&end=2026-01-15T06:00:00Z

Response:
{
  "machineId": "M-001",
  "start": "2026-01-15T00:00:00Z",
  "end": "2026-01-15T06:00:00Z",
  "eventsCount": 1200,
  "defectsCount": 6,
  "avgDefectRate": 1.0,
  "status": "Healthy"
}
```

### 3. Top Defect Lines

```http
GET /stats/top-defect-lines?factoryId=F01&from=2026-01-15T00:00:00Z&to=2026-01-15T23:59:59Z&limit=10

Response:
[
  {
    "lineId": "L-01",
    "totalDefects": 150,
    "eventCount": 5000,
    "defectsPercent": 3.0
  }
]
```

## Setup & Run Instructions

### Prerequisites

- Java 17 or higher
- Maven 3.6+

### Steps

1. **Clone/Extract the project**

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

   Application starts on `http://localhost:8080`

4. **Run tests**
   ```bash
   mvn test
   ```

5. **Access H2 Console** (for debugging)
    - URL: `http://localhost:8080/h2-console`
    - JDBC URL: `jdbc:h2:mem:factorydb`
    - Username: `sa`
    - Password: (empty)

### Quick Test

```bash
curl -X POST http://localhost:8080/events/batch \
  -H "Content-Type: application/json" \
  -d '[{"eventId":"E-1","eventTime":"2026-01-15T10:00:00Z","receivedTime":"2026-01-15T10:00:01Z","machineId":"M-001","durationMs":1000,"defectCount":0}]'
```

## Testing

### Test Coverage

8 mandatory tests implemented:

1. ✅ Identical duplicate deduplication
2. ✅ Update on newer receivedTime
3. ✅ Ignore on older receivedTime
4. ✅ Invalid duration rejection
5. ✅ Future eventTime rejection
6. ✅ DefectCount = -1 excluded from totals
7. ✅ Boundary correctness (inclusive/exclusive)
8. ✅ Thread-safety under concurrent load

### Running Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=EventServiceTest

# Run with verbose output
mvn test -X
```

### Test Results

All tests pass with 100% success rate. See test output for details.

## What I Would Improve With More Time

### Performance Enhancements

1. **Async Processing**: Use Spring `@Async` for non-blocking ingestion
2. **Bulk Upsert**: Use native SQL MERGE/UPSERT for better performance
3. **Cache Layer**: Redis for frequently accessed stats
4. **Database Sharding**: Partition by machineId or time range

### Feature Additions

1. **Event Streaming**: Kafka integration for real-time processing
2. **Alerting**: Webhook notifications when defect rate exceeds threshold
3. **Audit Trail**: Track all updates with version history
4. **Soft Deletes**: Logical deletion instead of hard delete

### Code Quality

1. **API Versioning**: /v1/events/batch for future compatibility
2. **Rate Limiting**: Prevent abuse with bucket-based limiting
3. **DTOs**: Separate request/response objects from entities
4. **Monitoring**: Prometheus metrics, distributed tracing

### Testing

1. **Integration Tests**: Test full request/response cycle
2. **Load Testing**: JMeter tests for sustained load
3. **Chaos Engineering**: Fault injection testing
4. **Contract Testing**: Pact for API contracts

### Security

1. **Authentication**: JWT-based auth for API access
2. **Authorization**: Role-based access control
3. **Input Sanitization**: Prevent injection attacks
4. **HTTPS**: TLS encryption for data in transit

### DevOps

1. **Docker**: Containerize application
2. **CI/CD**: GitHub Actions for automated testing
3. **Infrastructure as Code**: Terraform for deployment
4. **Logging**: ELK stack for centralized logging

## License

This project is submitted as part of the Backend Intern Assignment 2026.