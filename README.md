# Data Pipeline Orchestrator

A Spring Boot application that coordinates the end-to-end execution of the Brazilian E-commerce Analytics pipeline. It drives Bronze → Silver → Gold Spark jobs across 774 historical processing dates, tracks per-date status with retry logic in SQLite, and exposes a web dashboard for viewing aggregated gold-layer results.

---

## Overview

On startup, the orchestrator runs a full backfill of the `brazilian-ecommerce-analytics` Spark pipeline:

1. Processes **reference data** once (customers, products, sellers, geolocation)
2. Iterates through **all 774 dates** from 2016-09-04 to 2018-08-29
3. For each date, runs three Spark jobs sequentially: **Bronze → Silver → Gold**
4. Persists processing status, retry counts, and record counts to SQLite
5. Retries failed dates up to **3 times** automatically
6. Resumes where it left off on restart (skip already-completed dates)

A lightweight web dashboard at `/gold` displays the latest aggregated daily sales by state.

---

## System Context

```
┌───────────────────────────────────────────────────────┐
│              data-pipeline-orchestrator               │
│                                                       │
│  StartupRunner ──► runBackfill()                      │
│       │                                               │
│       ├── runRefBronze() ──► spark-submit             │
│       ├── runRefSilver() ──► spark-submit             │
│       │                                               │
│       └── for each date (774 dates):                  │
│           ├── runBronze(date) ──► spark-submit        │
│           ├── runSilver(date) ──► spark-submit        │
│           └── runGold(date)   ──► spark-submit        │
│                                                       │
│  SQLite (processing.db) — tracks per-date state       │
│  Web dashboard (/gold)  — serves gold layer data      │
└───────────────────────────────────────────────────────┘
         ▲
         │ invokes
         ▼
  brazilian-ecommerce-analytics-1.0.0.jar (Spark jobs)
```

---

## Tech Stack

| Component    | Technology             | Version  |
|--------------|------------------------|----------|
| Language     | Java                   | 17       |
| Framework    | Spring Boot            | 3.2.0    |
| Build Tool   | Maven                  | 3.x      |
| Database     | SQLite                 | (xerial) |
| Templating   | Thymeleaf              | (Spring) |
| External Job | Apache Spark           | 3.4.0    |

---

## Project Structure

```
data-pipeline-orchestrator/
├── src/main/java/com/ecommerce/
│   ├── OrchestratorApplication.java          # Spring Boot entry point
│   ├── config/
│   │   └── DatabaseConfig.java               # SQLite datasource config
│   ├── controller/
│   │   └── GoldDataController.java           # GET /gold dashboard endpoint
│   └── orchestrator/
│       ├── model/
│       │   └── ProcessingLog.java            # Per-date processing state
│       ├── repository/
│       │   └── ProcessingLogRepository.java  # SQLite data access
│       ├── service/
│       │   ├── OrchestratorService.java      # Core backfill orchestration logic
│       │   └── SparkJobRunner.java           # Invokes spark-submit per job type
│       └── util/
│           └── DateRangeUtil.java            # Generates the 774-date range
├── src/main/resources/
│   ├── application.properties                # Spring/DB/server config
│   └── templates/
│       └── gold.html                         # Thymeleaf dashboard template
├── data/
│   ├── raw/                                  # Raw source data
│   ├── bronze/                               # Bronze layer outputs
│   └── silver/                              # Silver layer outputs
├── processing.db                             # SQLite state database
└── pom.xml                                   # Maven build config
```

---

## Prerequisites

- Java 17+
- Maven 3.x
- Apache Spark installed; `spark-submit.cmd` available on PATH
- `SPARK_HOME` environment variable set
- `brazilian-ecommerce-analytics-1.0.0.jar` built and present at:
  `C:\Code_Base_P\BDPETE\brazilian-ecommerce-analytics\target\brazilian-ecommerce-analytics-1.0.0.jar`
- Port **8081** available

---

## Environment Variables

| Variable     | Required | Description                              |
|--------------|----------|------------------------------------------|
| `SPARK_HOME` | Yes      | Path to Spark installation directory     |

---

## Build

```bash
mvn clean package
```

---

## Run

```bash
# Via Maven
mvn spring-boot:run

# Or as a JAR
java -jar target/data-pipeline-orchestrator-1.0.0.jar
```

On startup the backfill begins automatically. Progress is logged to console and stored in `processing.db`.

---

## Web Dashboard

After starting, navigate to:

```
http://localhost:8081/gold
```

Displays the last 50 rows of gold-layer daily sales by state (order date, state, total revenue, order count, average order value).

Spring Actuator endpoints are also available at `http://localhost:8081/actuator`.

---

## Processing State Model

Each date is tracked in SQLite (`processing_log` table):

| Column            | Description                                    |
|-------------------|------------------------------------------------|
| `processing_date` | The date being processed (YYYY-MM-DD)          |
| `status`          | `PENDING` → `RUNNING` → `SUCCESS` / `FAILED`  |
| `retries`         | Number of retry attempts (max 3)               |
| `start_time`      | Job start timestamp                            |
| `end_time`        | Job completion timestamp                       |
| `bronze_count`    | Records written to bronze layer                |
| `silver_count`    | Records written to silver layer                |
| `gold_count`      | Records written to gold layer                  |
| `error_message`   | Last error message if status is FAILED         |

On restart, dates already in `SUCCESS` status are skipped automatically.

---

## Configuration

Key settings in `application.properties`:

```properties
server.port=8081
logging.level.com.ecommerce=DEBUG
spring.datasource.url=jdbc:sqlite:processing.db
spring.datasource.driver-class-name=org.sqlite.JDBC
```

Reference data processed flag:
- Written to `data/ref_data_processed.flag` after first successful reference run
- Prevents redundant re-processing of dimension tables on subsequent runs

---

## Date Range

The orchestrator processes the full historical range of the Olist dataset:

- **Start**: 2016-09-04
- **End**: 2018-08-29
- **Total dates**: 774

---

## License

Apache 2.0