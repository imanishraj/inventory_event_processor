# 📦 Inventory Event Processor

An event-driven inventory management system built with **Spring Boot**, **PostgreSQL**, and **React**. Implements a producer-consumer architecture with an in-memory queue (simulating Kafka) to decouple API writes from database persistence — a pattern used in high-throughput systems at companies like Target, Flipkart, and Amazon.

![Dashboard Preview](docs/dashboard.png)

---

## Architecture

```
POST /api/events
      │
      ▼
 EventController
      │  (returns immediately — no DB wait)
      ▼
 LinkedBlockingQueue   ←── simulates a Kafka topic
      │
      ▼  (every 2 seconds)
 EventProcessorJob     ←── simulates a Kafka consumer
      │
      ├── saves InventoryEvent  (immutable log)
      └── updates InventoryItem (computed state)
            │
            ▼
       PostgreSQL

GET /api/inventory
GET /api/events
GET /api/stats
      │
      ▼
 React Dashboard  (polls every 5s)
```

**Why the queue?** Decoupling the API from the DB write means the REST layer stays fast under load. 500 concurrent requests hitting the API won't create 500 simultaneous DB connections — the queue absorbs the spike and the processor handles writes at its own pace. This is the core problem Kafka solves at scale.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 3.5 |
| Database | PostgreSQL 18 |
| ORM | Hibernate / Spring Data JPA |
| Migrations | Flyway |
| Connection Pool | HikariCP |
| Scheduling | Spring `@Scheduled` |
| Frontend | React 18, Vite |
| Charts | Recharts |

---

## Features

- **Event publishing** via `POST /api/events` — events are queued and acknowledged instantly
- **Async batch processing** — `@Scheduled` background thread drains the queue every 2 seconds
- **Immutable event log** — every stock change is persisted as an `InventoryEvent` record
- **Computed inventory state** — `InventoryItem` stock levels updated after each event
- **Low stock alerts** — logged when stock falls at or below the reorder point
- **RESTful read API** — inventory, events, per-SKU history, dashboard stats
- **Live React dashboard** — stock levels chart, event history, low stock alerts, publish form
- **Global exception handling** — consistent JSON error responses with proper HTTP status codes
- **Flyway migrations** — versioned, reproducible schema management

---

## Project Structure

```
inventory-processor/
├── src/main/java/com/manish/inventory_processor/
│   ├── domain/
│   │   ├── InventoryEvent.java       # JPA entity — the immutable event log
│   │   ├── InventoryItem.java        # JPA entity — current computed stock state
│   │   └── EventType.java            # Enum: STOCK_IN, STOCK_OUT, ADJUSTMENT
│   ├── repository/
│   │   ├── InventoryEventRepository.java
│   │   └── InventoryItemRepository.java
│   ├── queue/
│   │   ├── EventQueueService.java    # LinkedBlockingQueue wrapper (simulates Kafka)
│   │   └── EventProcessorJob.java   # @Scheduled consumer thread
│   ├── service/
│   │   ├── InventoryService.java     # Business logic + entity→DTO mapping
│   │   └── ResourceNotFoundException.java
│   ├── controller/
│   │   ├── InventoryController.java  # GET endpoints
│   │   ├── EventController.java      # POST /api/events
│   │   └── GlobalExceptionHandler.java
│   ├── dto/
│   │   ├── InventoryItemDTO.java
│   │   ├── InventoryEventDTO.java
│   │   └── DashboardStatsDTO.java
│   └── config/
│       └── CorsConfig.java
├── src/main/resources/
│   ├── application.properties
│   └── db/migration/
│       ├── V1__create_inventory_items.sql
│       └── V2__create_inventory_events.sql
└── inventory-dashboard/              # React frontend
    └── src/
        ├── App.jsx
        └── api.js
```

---

## Getting Started

### Prerequisites

- Java 21+
- Maven 3.8+
- PostgreSQL 14+
- Node.js 18+

### 1. Clone the repository

```bash
git clone https://github.com/YOUR_USERNAME/inventory-processor.git
cd inventory-processor
```

### 2. Create the database

```sql
CREATE DATABASE inventory_db;
```

### 3. Configure the backend

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/inventory_db
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD
server.port=8081
```

### 4. Run the backend

```bash
mvn spring-boot:run
```

Flyway will automatically create the tables and seed 5 sample products on first run.

### 5. Run the frontend

```bash
cd inventory-dashboard
npm install
npm run dev
```

Open [http://localhost:5173](http://localhost:5173)

---

## API Reference

### Inventory

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/inventory` | All inventory items with stock status |
| GET | `/api/inventory/{sku}` | Single item by SKU |
| GET | `/api/inventory/low-stock` | Items at or below reorder point |

### Events

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/events` | Publish a new inventory event |
| GET | `/api/events` | Last 50 events across all SKUs |
| GET | `/api/events/{sku}` | Event history for a specific SKU |

### Stats

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/stats` | Dashboard summary (total products, low stock count, events today, queue size) |

### Publish Event — Request Body

```json
{
  "sku": "SKU-001",
  "eventType": "STOCK_IN",
  "quantity": 50,
  "source": "warehouse",
  "notes": "Optional note"
}
```

`eventType` must be one of: `STOCK_IN`, `STOCK_OUT`, `ADJUSTMENT`

- `STOCK_IN` — adds quantity to current stock
- `STOCK_OUT` — subtracts quantity (floors at 0)
- `ADJUSTMENT` — sets stock to the exact quantity value

---

## Key Design Decisions

**Why not write directly to the DB from the controller?**
Under high load, direct DB writes from every request create connection pool exhaustion. The queue decouples ingestion from persistence — the API layer stays responsive regardless of DB throughput.

**Why keep both `inventory_events` and `inventory_items`?**
`inventory_events` is the source of truth — an immutable log of every change. `inventory_items` is a pre-computed read model. If the computed state ever becomes inconsistent, you can replay all events to rebuild it. This is the event sourcing pattern.

**Why Flyway instead of `ddl-auto=create`?**
Flyway migrations are versioned, committed to git, and reproducible across environments. `ddl-auto=create` would silently drop and recreate tables on every restart in certain configurations — dangerous in any shared or production environment.

**What would change in production?**
Replace `LinkedBlockingQueue` with a Kafka topic. The `EventQueueService.publish()` becomes a `KafkaTemplate.send()`. The `EventProcessorJob` becomes a `@KafkaListener`. The processing logic — validation, persistence, stock update — stays identical.

---

## What I Learned

- Producer-consumer pattern and why async decoupling matters for throughput
- Spring Boot layered architecture: Controller → Service → Repository
- JPA entity design vs DTOs — never expose entities directly over HTTP
- Flyway for versioned, team-safe database migrations
- HikariCP connection pooling configuration
- `@Scheduled` for background job processing
- Global exception handling with `@RestControllerAdvice`
- CORS configuration for cross-origin React + Spring Boot setups
- React polling with `useEffect` + `setInterval` for live dashboards

---

## License

MIT
