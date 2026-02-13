# PRD — PediaSense Prototype (Day 1 Scope)
Version: 0.1  
Date: 2026-02-13  
Owner: (Your Name)  
Stage: Prototype (10-day build)

## 1) Product Goal (Prototype)
Build a prototype-stage anticipatory health system for Skopje that combines:
- environmental sensing (Pulse.eco public measurements)
- parent symptom reporting (added later)
to generate neighborhood-level pediatric respiratory risk forecasts (added later).

**Day 1 focus:** backend foundation + Pulse.eco data mapping + database readiness.

---

## 2) Users (Prototype)
Primary user (future): Parent/caregiver of babies and children (0–6 years) in Skopje.  
Secondary user (future): Public health / clinic stakeholders viewing trends.

**Day 1:** no end-user flows required.

---

## 3) Problem Statement (Prototype framing)
Parents and clinics lack early warning signals that local air conditions are trending toward higher pediatric respiratory risk. Environmental signals exist (Pulse.eco) but are not aggregated into pediatric-focused, neighborhood-level risk signals.

**Day 1:** establish reliable data ingestion groundwork.

---

## 4) MVP Feature Set (10-day plan context)
Day 1 will only implement the foundations required for:
- ingesting Pulse.eco data
- storing and querying it later
- enabling symptom reporting and forecasting later

No UI or forecasting is required on Day 1.

---

## 5) Data Sources (Day 1)
### Pulse.eco REST endpoint
- City: `skopje`
- Endpoint: `GET https://skopje.pulse.eco/rest/current`
- Data format: array of measurement rows:
  - `sensorId` (string)
  - `stamp` (ISO UTC string, e.g. `2026-02-13T11:49:07Z`)
  - `type` (string: pm25, pm10, temperature, humidity, etc.)
  - `position` (string: `"lat,lng"`)
  - `value` (string numeric)

### Day 1 data handling rules
**R1: Filter metrics**
Keep only:
- `pm25`, `pm10`, `temperature`, `humidity`

Ignore (for now):
- `no2`, `o3`, `pressure`, `noise_dba`, any unknown types

**R2: Grouping**
Pulse rows must be grouped into a single reading record by:
- `(sensorId + stamp)`
to produce one combined `EnvironmentReading` with nullable fields.

**R3: Geographic filtering**
Exclude obviously non-Skopje sensors using a simple bounding box filter:
- lat between `41.90` and `42.10`
- lng between `21.30` and `21.60`

**R4: Numeric parsing**
- `value` strings must be parsed to `double`
- invalid values are dropped (log warning) and do not break ingestion

---

## 6) Technical Scope (Day 1)
### Backend
- Spring Boot 3.x REST API
- Java 17+
- Postgres database
- JPA/Hibernate
- Lombok
- Bean Validation
- Flyway optional (if time), otherwise `ddl-auto=update` for prototype

### Out of scope (Day 1)
- Authentication
- Parent symptom reporting endpoints
- Forecast model
- Notifications
- Mobile or web UI
- Production deployment

---

## 7) Database Model (Day 1)
### Table: pulse_sensor
Purpose: one row per unique Pulse sensorId.

Fields:
- `id` UUID (PK)
- `pulse_id` VARCHAR unique not null
- `city` VARCHAR default `skopje`
- `lat` DOUBLE
- `lng` DOUBLE
- `created_at` TIMESTAMP
- `updated_at` TIMESTAMP

### Table: environment_reading
Purpose: one row per `(sensor + timestamp)` aggregated reading.

Fields:
- `id` UUID (PK)
- `pulse_sensor_id` UUID (FK -> pulse_sensor.id)
- `timestamp` TIMESTAMP (UTC)
- `pm25` DOUBLE NULL
- `pm10` DOUBLE NULL
- `temperature` DOUBLE NULL
- `humidity` DOUBLE NULL
- `created_at` TIMESTAMP

Constraints:
- Unique `(pulse_sensor_id, timestamp)`

Indexes:
- `(timestamp)`
- `(pulse_sensor_id, timestamp)`

### Future tables (not implemented Day 1)
- `symptom_report`
- `neighborhood`
- `risk_forecast`

---

## 8) API Endpoints (Day 1)
### Required
1) `GET /api/health`
Response: `{ "status": "ok" }`

2) `POST /api/debug/pulse/parse`
Purpose: Validate grouping + filtering without scheduler.
Input: raw JSON array (Pulse `/current` response)
Output:
- `totalRows`
- `keptRows`
- `groupCount`
- `sampleGroups` (max 3 aggregated objects)

3) `POST /api/debug/pulse/fetch-current`
Purpose: Fetch live from Pulse and parse.
Output: same as above.

> Note: persistence is optional Day 1; if implemented, add `persistedReadingsCount`.

---

## 9) Logging + Observability (Day 1)
- Log warnings when:
  - unknown `type`
  - bad `position` parse
  - bad numeric `value`
- Log summary per parse:
  - rows received
  - rows kept
  - groups created
  - sensors upserted
  - readings inserted/updated

---

## 10) Definition of Done (Day 1)
Day 1 is complete when:

### Setup
- [ ] Spring Boot project builds and runs locally
- [ ] Postgres runs locally and app connects successfully

### Data correctness
- [ ] Parser filters only pm25/pm10/temperature/humidity
- [ ] Parser groups rows by `(sensorId + stamp)` into combined reading objects
- [ ] Bounding box filter removes non-Skopje sensors

### DB readiness
- [ ] Entities + repositories exist for `PulseSensor` and `EnvironmentReading`
- [ ] Unique constraint on `(sensor, timestamp)` is in place
- [ ] Tables are created successfully in Postgres

### API readiness
- [ ] `GET /api/health` works
- [ ] `POST /api/debug/pulse/fetch-current` returns grouped output

### Documentation
- [ ] `docs/pulse_mapping.md` created with mapping + rules

---

## 11) Risks / Assumptions (Day 1)
- Pulse schema could change; keep parser tolerant to missing fields
- Some sensors may have stale stamps; do not assume uniform cadence
- Prototype must avoid personal data; Day 1 stores only environmental data