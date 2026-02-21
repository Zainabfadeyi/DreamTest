# 🚀 DreamTest Analytics Engine

**Developed by:** [FADEYI ZAINAB OMOLOLA]  
**Date:** February 2026

## 📌 Project Overview

A Spring Boot analytics platform for ingesting, storing, and querying merchant activity data across multiple product lines.

Built with **Spring Boot 4** · **PostgreSQL 16** · **Java 17**

---

## Table of Contents

- [Prerequisites](#prerequisites)
- [Dependencies](#dependencies)
- [Project Structure](#project-structure)
- [Database Schema](#database-schema)
- [CSV Data Import](#csv-data-import)
- [Configuration](#configuration)
- [Running the App](#running-the-app)
- [API Endpoints](#running-the-app)
- [Comprehensive Project Assumptions & Business Logic](#common-issues)

---

## Prerequisites

### 1. Java 17

This project requires JDK 17. It will not compile on earlier versions.

1. Download from [https://adoptium.net](https://adoptium.net) (Eclipse Temurin JDK 17 recommended)
2. Run the installer for your OS
3. Verify installation:
   ```bash
   java -version
   # Expected: openjdk version "17.0.x"
   ```
4. Set `JAVA_HOME` environment variable to your JDK path
    - Windows: System Properties → Environment Variables → New → `JAVA_HOME = C:\Program Files\Eclipse Adoptium\jdk-17`

---

### 2. PostgreSQL 16

1. Download from [https://www.postgresql.org/download/](https://www.postgresql.org/download/)
2. During installation, set a password for the `postgres` superuser — **remember this**
3. Keep the default port: `5432`
4. Install **pgAdmin 4** (bundled with the installer) for a database GUI
5. Create the database:
   ```sql
   CREATE DATABASE "dreamTest";
   ```

---

### 3. IntelliJ IDEA

1. Download from [https://www.jetbrains.com/idea/download/](https://www.jetbrains.com/idea/download/)
2. Install the **Lombok plugin**: `File → Settings → Plugins → search Lombok`
3. Enable annotation processing: `File → Settings → Build, Execution, Deployment → Compiler → Annotation Processors → ✅ Enable annotation processing`

---

## Dependencies

All dependencies are declared in `pom.xml`. Here's what each one does:

### Core

| Dependency | Purpose |
|---|---|
| `spring-boot-starter-data-jpa` | JPA/Hibernate ORM — enables `@Entity`, `@Repository`, schema generation |
| `spring-boot-starter-webmvc` | Spring MVC — REST API support via `@RestController` |
| `spring-boot-devtools` | Hot reload during development (runtime only) |
| `postgresql` (42.5.0) | PostgreSQL JDBC driver |
| `opencsv` (5.9) | CSV parsing library used by `CsvImportService` |
| `lombok` | Reduces boilerplate — `@Getter`, `@Setter`, `@Builder`, `@NoArgsConstructor` etc. |

### Test

| Dependency | Purpose |
|---|---|
| `spring-boot-restdocs` | Generates API docs from Spring MVC tests |
| `spring-boot-starter-data-jpa-test` | JPA test slice support with `@DataJpaTest` |
| `spring-boot-starter-security-test` | Security test utilities including `@WithMockUser` |
| `spring-boot-starter-webmvc-test` | `@WebMvcTest` slice and MockMvc for controller tests |
| `spring-restdocs-mockmvc` | Integrates REST Docs with MockMvc |

> **Adding dependencies in IntelliJ:** Paste into `pom.xml` inside `<dependencies>`, then click the Maven reload button (🐘 elephant icon) in the top-right toolbar.

---

## Project Structure

```
DreamTest/
├── src/
│   ├── main/
│   │   ├── java/com/example/dreamtest/
│   │   │   ├── DreamTestApplication.java        
│   │   │   ├── DataLoader.java                  
│   │   │   ├── model/
│   │   │   │   ├── Analytics.java               
│   │   │   │   └── enums/
│   │   │   │       ├── Channel.java             
│   │   │   │       ├── EventStatus.java         
│   │   │   │       ├── EventType.java           
│   │   │   │       ├── MerchantTier.java        
│   │   │   │       └── Product.java             
│   │   │   ├── repository/
│   │   │   │   └── AnalyticsRepository.java     
│   │   │   ├── service/
│   │   │   │   ├── CsvImportService.java        ← Handles file I/O & parsing
│   │   │   │   └── AnalyticsService.java        ← NEW: Handles business logic/math
│   │   │   └── controller/
│   │   │       └── AnalyticsController.java      ← NEW: Exposes REST endpoints
│   │   └── resources/
│   │       └── application.properties           
│   └── test/                                    
├── pom.xml                                      
└── data/                                        
    ├── activities_20240101.csv
    └── ... (all 20 files)
```

---

## Database Schema

The `analytics` table is auto-created by Hibernate on startup.

| Column | Type | Constraints | Description |
|---|---|---|---|
| `event_id` | UUID | PRIMARY KEY | Auto-generated unique event identifier |
| `merchant_id` | VARCHAR(20) | NOT NULL | Merchant ID in format `MRC-XXXXXX` |
| `event_timestamp` | TIMESTAMP | NOT NULL | When the event occurred (ISO 8601) |
| `product` | VARCHAR(50) | NOT NULL, CHECK | POS, AIRTIME, BILLS, CARD_PAYMENT, SAVINGS, MONIEBOOK, KYC |
| `event_type` | VARCHAR(100) | NOT NULL, CHECK | Activity type — must be valid for the given product |
| `amount` | NUMERIC(38,2) | NOT NULL | Transaction amount in NGN. Use `0.00` for non-monetary events |
| `status` | VARCHAR(20) | NOT NULL, CHECK | SUCCESS, FAILED, PENDING |
| `channel` | VARCHAR(20) | NOT NULL, CHECK | POS, APP, USSD, WEB, OFFLINE |
| `region` | VARCHAR(100) | nullable | Merchant's operating region |
| `merchant_tier` | VARCHAR(20) | NOT NULL, CHECK | STARTER, VERIFIED, PREMIUM |

### Indexes

Run these in pgAdmin's Query Tool after first startup:

```sql
-- Single column indexes
CREATE INDEX idx_merchant_id      ON analytics(merchant_id);
CREATE INDEX idx_product          ON analytics(product);
CREATE INDEX idx_status           ON analytics(status);
CREATE INDEX idx_channel          ON analytics(channel);
CREATE INDEX idx_merchant_tier    ON analytics(merchant_tier);
CREATE INDEX idx_event_timestamp  ON analytics(event_timestamp);
CREATE INDEX idx_region           ON analytics(region);

-- Composite indexes for common query patterns
CREATE INDEX idx_merchant_product   ON analytics(merchant_id, product);
CREATE INDEX idx_merchant_timestamp ON analytics(merchant_id, event_timestamp);
CREATE INDEX idx_product_status     ON analytics(product, status);
CREATE INDEX idx_product_timestamp  ON analytics(product, event_timestamp);
```

Verify indexes were created:
```sql
SELECT indexname, indexdef FROM pg_indexes WHERE tablename = 'analytics' ORDER BY indexname;
```

---

## CSV Data Import

The app automatically imports all CSV files from the configured directory on startup of the application

### File Format

Each CSV must have this exact header:

```
event_id,merchant_id,event_timestamp,product,event_type,amount,status,channel,region,merchant_tier
```

Example row:
```
550e8400-e29b-41d4-a716-446655440000,MRC-123456,2024-01-15T14:30:00,POS,CARD_TRANSACTION,1500.00,SUCCESS,APP,Lagos,VERIFIED
```

### Product → Event Type Mapping

| Product | Valid Event Types |
|---|---|
| `POS` | CARD_TRANSACTION, CASH_WITHDRAWAL, TRANSFER |
| `AIRTIME` | AIRTIME_PURCHASE, DATA_PURCHASE |
| `BILLS` | ELECTRICITY, CABLE_TV, INTERNET, WATER, BETTING |
| `CARD_PAYMENT` | SUPPLIER_PAYMENT, INVOICE_PAYMENT |
| `SAVINGS` | DEPOSIT, WITHDRAWAL, INTEREST_CREDIT, AUTO_SAVE |
| `MONIEBOOK` | SALE_RECORDED, INVENTORY_UPDATE, EXPENSE_LOGGED |
| `KYC` | DOCUMENT_SUBMITTED, VERIFICATION_COMPLETED, TIER_UPGRADE |

### File Location

Place all CSV files in a single directory and update `DataLoader.java`:

```java
csvImportService.importAllFromDirectory("C:./DreamTest/data");
```

> Use forward slashes `/` in the path even on Windows.

### How It Works

1. `DataLoader` fires on app startup via `ApplicationRunner`
2. `CsvImportService` scans the directory and finds all `.csv` files
3. Files are sorted alphabetically and processed one by one
4. Each row is validated — enums must match exactly, UUID must be valid, timestamp must be ISO 8601
5. Valid records are batch-inserted in groups of 500
6. Invalid rows are **skipped and logged** — they do not crash the import
7. A summary is printed at the end

### Expected Console Output

```
All files processed.
```

### Verifying the Import

```sql
-- Total records
SELECT COUNT(*) FROM analytics;

-- By product
SELECT product, COUNT(*) FROM analytics GROUP BY product ORDER BY COUNT(*) DESC;

-- By status
SELECT status, COUNT(*) FROM analytics GROUP BY status;
```

---

## Configuration

Update `src/main/resources/application.properties`:

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/dreamTest
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD_HERE
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA / Hibernate
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# Batch insert optimisation
spring.jpa.properties.hibernate.jdbc.batch_size=500
spring.jpa.properties.hibernate.order_inserts=true
spring.jpa.properties.hibernate.order_updates=true
```

> ⚠️ Change `ddl-auto` to `validate` or `update` after the first run to stop the table being dropped and recreated on every restart.

---

## Running the App

1. Clone or open the project in IntelliJ IDEA
2. Ensure PostgreSQL is running and `dreamTest` database exists
3. Update `application.properties` with your database password
4. Place your 20 CSV files in the configured data directory
5. Run `DreamTestApplication.java` — right-click → Run, or use the green ▶️ button
6. Monitor the console — the CSV import starts automatically
7. Verify data in pgAdmin using the queries above

---

## 📡 API Endpoints

All endpoints are prefixed with `/api/analytics` (adjust based on your controller mapping).

---

### 🏆 GET `/top-merchant`

Returns the single merchant with the highest total transaction volume across all successful events.

**Response**
```json
{
  "merchant_id": "MRC-000101",
  "total_volume": 9823450.75
}
```

| Field | Type | Description |
|---|---|---|
| `merchant_id` | `String` | The ID of the top-performing merchant |
| `total_volume` | `Number` | Sum of all transaction amounts for that merchant |

---

### 📅 GET `/monthly-active-merchants`

Returns the number of distinct active merchants per month, ordered chronologically. Useful for tracking merchant engagement trends over time.

**Response**
```json
{
  "2024-01": 142,
  "2024-02": 178,
  "2024-03": 195
}
```

| Field | Type | Description |
|---|---|---|
| `YYYY-MM` (key) | `String` | Year and month |
| value | `Long` | Number of distinct active merchants that month |

---

### 📦 GET `/product-adoption`

Returns the count of transactions per product type. Shows which products (e.g. POS, SAVINGS, BILLS) are most actively used across the merchant base.

**Response**
```json
{
  "POS": 4821,
  "BILLS": 1342,
  "SAVINGS": 987,
  "KYC": 430,
  "AIRTIME": 211
}
```

| Field | Type | Description |
|---|---|---|
| product name (key) | `String` | Product enum value |
| value | `Long` | Total number of transactions for that product |

---

### 🪜 GET `/kyc-funnel`

Returns the KYC progression funnel showing how many merchants moved through each stage of the KYC process — from document submission through to tier upgrade. Only `SUCCESS` status events are counted.

**Response**
```json
{
  "documents_submitted": 520,
  "verifications_completed": 341,
  "tier_upgrades": 198
}
```

| Field | Type | Description |
|---|---|---|
| `documents_submitted` | `Long` | Count of `DOCUMENT_SUBMITTED` success events |
| `verifications_completed` | `Long` | Count of `VERIFICATION_COMPLETED` success events |
| `tier_upgrades` | `Long` | Count of `TIER_UPGRADE` success events |

The funnel naturally decreases at each step — a significant drop between stages can indicate friction or failure points in the KYC flow.

---

### ❌ GET `/failure-rates`

Returns the failure rate per product, calculated as the percentage of failed transactions out of all `SUCCESS` + `FAILED` events. Results are sorted by failure rate in descending order (highest failure first).

**Response**
```json
[
  {
    "product": "BILLS",
    "failure_rate": 18.4
  },
  {
    "product": "AIRTIME",
    "failure_rate": 11.2
  },
  {
    "product": "POS",
    "failure_rate": 4.7
  }
]
```

| Field | Type | Description |
|---|---|---|
| `product` | `String` | Product enum value |
| `failure_rate` | `Double` | Percentage of failed transactions (1 decimal place) |

> `PENDING` transactions are excluded from this calculation — only `SUCCESS` and `FAILED` statuses are considered.

---
## 📋 Comprehensive Project Assumptions & Business Logic

The following technical and business assumptions were applied during the development of the DreamTest Analytics Engine. These ensure that the system remains stable even when encountering malformed data or empty datasets.

---

### 1. Data Ingestion & Malformed Records

**Graceful Recovery** — The ingestion service uses a row-level `try-catch` block. If a specific row in a CSV is corrupt (e.g., a text string in a numeric column), the system logs the error and skips only that row, continuing to process the remaining records.

**Missing IDs** — Since CSV files can contain duplicate or missing `event_id` values, the system ignores the CSV ID column and allows the database to generate a unique `UUID` for every record. This ensures data integrity and prevents primary key conflicts.

**Malformed Dates** — Date values labelled `"NOT-A-DATE"` or empty strings are automatically assigned the current system timestamp (`LocalDateTime.now()`) to prevent `DateTimeParseException` and ensure the record is still trackable.

**Numeric Sanitization** — Monetary values are stripped of any non-numeric characters (like currency symbols or commas) before being parsed into `BigDecimal`.

---

### 2. Analytical Calculations

#### A. Top Merchant

- **Precision:** Monetary values are strictly formatted to 2 decimal places using `RoundingMode.HALF_UP` to match standard financial reporting.
- **Scope:** Only successful transactions are aggregated. If the database is empty, the API returns a default response (`{"merchant_id": "N/A", "total_volume": 0.00}`) rather than an error.

#### B. Monthly Active Merchants (MAM)

- **Definition of "Active":** Activity is defined as having at least one `SUCCESS` status event. `FAILED` or `PENDING` events are excluded from the active count.
- **Timezone Consistency:** The system assumes all timestamps in the CSV are in UTC and groups them based on the `YYYY-MM` format derived directly from the database server time.

#### C. Product Adoption

- **Distinct Counting:** `COUNT(DISTINCT merchant_id)` is used to ensure that even if a merchant performs 1,000 transactions on one product, they are only counted as one unique adopter for that product.

#### D. KYC Conversion Funnel

- **Stages Mapping:** The funnel is strictly mapped to the following `EventType` sequence:

  | Step | EventType |
    |---|---|
  | 1 | `DOCUMENT_SUBMITTED` |
  | 2 | `VERIFICATION_COMPLETED` |
  | 3 | `TIER_UPGRADE` |

- **Linear Assumption:** The funnel assumes a linear progression. Only `SUCCESS` events are counted for these stages. If a merchant fails a verification, they do not appear in the "completed" stage until a successful retry is recorded.

#### E. Failure Rates

- **Formula:**

$$\text{Failure Rate} = \frac{\text{Total FAILED}}{\text{Total SUCCESS} + \text{Total FAILED}} \times 100$$

- **Precision:** All rates are rounded to exactly 1 decimal place (e.g., `5.2%`).
- **Exclusion Policy:** `PENDING` transactions are entirely excluded from the calculation. Only finalized outcomes (`SUCCESS` / `FAILED`) are measured to avoid skewing the rate with transactions still in progress.

---
