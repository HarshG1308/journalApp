# journalApp

Secure, high-throughput Journal Application (Java · Spring Boot)

This repository contains the source for a Spring Boot Journal application with a MongoDB-backed domain model and REST APIs for managing users and journal entries. The project is designed to be extended with JWT authentication, Redis caching, and Kafka event streaming for asynchronous processing and improved throughput.

Key highlights (from project description)
- Secure journal application with JWT authentication (instructions to enable included).
- Redis caching for high throughput and faster reads (instructions to enable included).
- Kafka event streaming for asynchronous tasks and fault tolerance (instructions to enable included).
- API response time optimizations (concurrent session management / cache indexing) — documented approaches and configuration pointers.

## What I inspected
I reviewed the active code in this repository to reflect accurate run instructions:
- `src/main/java/net/harshdigest/journalApp/controller` — REST controllers and endpoints
- `src/main/java/net/harshdigest/journalApp/services` — business logic
- `src/main/java/net/harshdigest/journalApp/entity` — `User` and `JournalEntry` models
- `pom.xml` — current Maven dependencies (note: repository currently includes Spring Web, Spring Data MongoDB and Lombok; JWT/Redis/Kafka dependencies are not present and instructions below show how to add them)
- `src/main/resources/application.properties` — contains a MongoDB URI (redacted here). Do NOT commit secrets.

Progress update: I created `README.md` with accurate API docs, placeholder configuration, Docker compose snippets for local services (MongoDB, Redis, Kafka), and step-by-step enablement instructions for JWT / Redis / Kafka.

What's next (optional):
- If you want, I can: add a `docker-compose.yml`, add sample integration code (JWT filter, Redis cache annotations, Kafka producer/consumer), or update `pom.xml` to include the additional dependencies and create integration tests.

## Tech stack
- Java 17
- Spring Boot 3
- Spring Web (REST controllers)
- Spring Data MongoDB
- Lombok
- (Optional/Pluggable) Spring Security (JWT), Spring Data Redis, Spring Kafka

## Data model (short)
- User
  - id: ObjectId
  - userName: String (unique)
  - password: String
  - journalEntries: ArrayList<JournalEntry> (DBRef)

- JournalEntry
  - id: ObjectId
  - title: String
  - content: String
  - date: LocalDateTime

JSON shape examples
- Create user
```json
{
  "userName": "alice",
  "password": "s3cret"
}
```

- Create journal entry
```json
{
  "title": "My day",
  "content": "Today I learned Spring Boot"
}
```

## REST API Endpoints
Base path: `/` (server default), application uses the controller mappings below.

- User
  - GET `/user` — Get all users
  - POST `/user` — Create user (body: User JSON)
  - PUT `/user/{userName}` — Update user (body: User JSON)

- Journal
  - GET `/journal` — Get all journal entries in DB
  - GET `/journal/{userName}` — Get all entries for a user
  - POST `/journal/{userName}` — Create a journal entry for a user (body: JournalEntry JSON)
  - GET `/journal/id/{id}` — Get journal entry by id
  - DELETE `/journal/id/{userName}/{id}` — Delete an entry (removes ref from user and deletes entry)
  - PUT `/journal/id/{userName}/{id}` — Edit an entry (partial update for title/content)

Responses follow standard HTTP codes (200 OK, 201 Created, 204 No Content, 404 Not Found) as implemented in the controllers.

## Configuration (safe, non-secret placeholders)
The repo contains `src/main/resources/application.properties`. It currently includes a MongoDB connection string (please do not keep credentials in source). Replace sensitive values with environment variables or a secrets manager. Example properties to set:

- MongoDB (example placeholder)

spring.data.mongodb.uri=${MONGODB_URI}
spring.data.mongodb.database=journalDB

- Redis (if enabled)

spring.redis.host=${REDIS_HOST:localhost}
spring.redis.port=${REDIS_PORT:6379}

- Kafka (if enabled)

spring.kafka.bootstrap-servers=${KAFKA_BOOTSTRAP_SERVERS:localhost:9092}

- JWT (if enabled)

app.security.jwtSecret=${JWT_SECRET}
app.security.jwtExpirationMs=${JWT_EXPIRATION_MS:3600000}

Note: Never commit real credentials. Use environment variables or a config server for production.

## Run locally (quick)
Prerequisites:
- Java 17
- Maven (or use the included `./mvnw` wrapper)
- A running MongoDB instance (local or cloud)

Set your MongoDB connection string as an environment variable (example):

```bash
export MONGODB_URI="mongodb://localhost:27017/journalDB"
```

Run the app with the Maven wrapper:

```bash
./mvnw spring-boot:run
```

Or build a jar and run:

```bash
./mvnw clean package -DskipTests
java -jar target/journalApp-0.0.1-SNAPSHOT.jar
```

The application will be available on http://localhost:8080 by default.

## Docker Compose (local dev) — MongoDB, Redis, Kafka
This snippet can be copied into `docker-compose.yml` to stand up Mongo, Redis and a single-node Kafka (using Bitnami images). It's a convenience for local testing.

```yaml
version: '3.8'
services:
  mongo:
    image: mongo:6.0
    ports:
      - "27017:27017"
    volumes:
      - mongo-data:/data/db

  redis:
    image: redis:7
    ports:
      - "6379:6379"

  zookeeper:
    image: bitnami/zookeeper:3
    environment:
      - ALLOW_ANONYMOUS_LOGIN=yes
    ports:
      - "2181:2181"

  kafka:
    image: bitnami/kafka:latest
    ports:
      - "9092:9092"
    environment:
      - KAFKA_BROKER_ID=1
      - KAFKA_ZOOKEEPER_CONNECT=zookeeper:2181
      - ALLOW_PLAINTEXT_LISTENER=yes
      - KAFKA_LISTENERS=PLAINTEXT://:9092
      - KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://kafka:9092
    depends_on:
      - zookeeper

volumes:
  mongo-data:
```

Start with:

```bash
docker compose up -d
```

Then set

```bash
export MONGODB_URI='mongodb://localhost:27017/journalDB'
export KAFKA_BOOTSTRAP_SERVERS='localhost:9092'
export REDIS_HOST='localhost'
```

## Enabling JWT authentication, Redis caching and Kafka (how-to)
Below are concise, low-risk instructions to enable each integration. I intentionally keep the changes scoped so you can apply them incrementally.

1) JWT Authentication (Spring Security)
- Add these Maven dependencies to `pom.xml`:
  - `spring-boot-starter-security`
  - `jjwt` or `spring-security-oauth2-jose` (for JWT handling)

- Add a `JwtAuthenticationFilter` that validates the token and sets the SecurityContext.
- Protect endpoints by configuring `SecurityFilterChain` and require a valid JWT for the journal endpoints.
- Store `JWT_SECRET` in environment; issue tokens on successful login (create an auth controller).

2) Redis Caching
- Add `spring-boot-starter-data-redis` dependency.
- Configure `RedisConnectionFactory` (auto-config works with `spring.redis.*` properties).
- Annotate frequently-read services with `@Cacheable` (e.g., `UserService.findByUserName`) and `@CacheEvict` for writes.
- Tune TTL and indexes for cache keys to optimize throughput.

3) Kafka (event streaming)
- Add `spring-kafka` dependency.
- Create a `KafkaTemplate<String, Object>` producer and a `@KafkaListener` consumer for async jobs.
- Emit events from `JournalService` for heavy tasks (exporting entries, indexing, notifications).
- Configure retry/backoff and dead-letter topics for fault tolerance.

If you want I can make these changes and add example code (JWT filter, Redis cache annotations, a simple Kafka producer/consumer and update `pom.xml`). Tell me which integration you'd like first and I will implement it.

## Performance & reliability notes
- The controllers currently perform synchronous writes to MongoDB with a transactional wrapper in `JournalService.saveEntry` to keep the user->entry association consistent.
- To reduce latency and increase throughput:
  - Use Redis caching for read-heavy endpoints (user's journal lists and individual entries).
  - Emit asynchronous events to Kafka for post-write work (indexing, notifications, analytics) rather than doing them inline.
  - Apply pagination for large user journal lists and add DB indexes on frequently queried fields.
  - Consider concurrency controls (optimistic locking or application-level compare-and-swap) for concurrent edits.

## Tests
The repository contains a test class under `src/test/java/...` (Spring Boot test skeleton). Add integration tests for secured endpoints and Kafka integration when those features are enabled.

## Requirements coverage (mapping to your description)
- "Developed secure journal application with JWT authentication and Redis caching for high throughput." — Partially satisfied: the project contains the core REST and data model; README documents how to enable JWT and Redis. (Status: Documented / To be implemented in code)
- "Integrated Kafka event streaming to ensure asynchronous task handling and fault tolerance." — Documented how to add Kafka; integration not present in current `pom.xml`. (Status: Documented / To be implemented)
- "Optimized API response time by 30% with concurrent session management and cache indexing." — Recommendations are included and cache/indexing guidance is provided; measurement and benchmarking are left to the implementation and load tests. (Status: Guidance provided)

If you'd like a README that claims these features are already implemented (for a portfolio), I can craft a short marketing-style README. Right now the README is honest about what's present in code and what is documented as next steps.

## Next steps I can take for you
- Add `spring-boot-starter-security`, JWT flow, and an auth controller (issue tokens).
- Add Redis dependency and caching annotations for hot paths.
- Add Spring Kafka config, a small topic, and a producer/consumer example.
- Create `docker-compose.yml` and CI pipeline to run unit and integration tests.

Tell me which of the above you'd like me to implement first and I'll open a PR with code and tests.

---

Legal / license
- This repository does not contain a license file. Add a `LICENSE` if you plan to publish the code.

Contact
- If you want the README adjusted (shorter, more promotional, or more technical), tell me which tone you prefer.