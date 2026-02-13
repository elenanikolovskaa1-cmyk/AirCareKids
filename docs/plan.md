AirCare Backend — Complete Task Plan
Status: Awaiting user approval before any code generation begins.

This document defines the full task breakdown for the AirCare Backend prototype, organized into a 3-day build plan. Each parent task includes subtasks and a Definition of Done.

Day 1 — Foundation & Data Ingestion Core
T1: Project Scaffolding (Gradle + Java 21 + Spring Boot 3.x)
 Create settings.gradle with rootProject.name = 'aircare-backend'
 Create build.gradle with Groovy DSL:
plugins: org.springframework.boot, io.spring.dependency-management, java
sourceCompatibility = '21', targetCompatibility = '21'
java toolchain targeting JDK 21
Dependencies: spring-boot-starter-web, spring-boot-starter-data-jpa, spring-boot-starter-validation, postgresql (runtimeOnly), lombok (compileOnly + annotationProcessor), spring-boot-starter-test (testImplementation)
 Generate Gradle Wrapper files (gradlew, gradlew.bat, gradle/wrapper/)
 Create main class AircareBackendApplication.java in com.aircare.backend
 Create empty package directories: config, controller, dto, entity, parser, repository, service
Definition of Done: ./gradlew build succeeds with zero errors.

T2: PostgreSQL Configuration
 Create src/main/resources/application.yml:
datasource: jdbc:postgresql://localhost:5432/aircare, user postgres, password postgres
JPA: ddl-auto: update, show-sql: true, format_sql: true, open-in-view: false
server port: 8080
Definition of Done: Application config file present and syntactically valid YAML. Application starts if PostgreSQL is running.

T3: DTO Layer
 Create dto/PulseSensorRawDTO.java
Fields: String sensorId, String stamp, String type, String position, String value
Annotations: @Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor
Definition of Done: Class compiles. Lombok generates getters/setters/constructors at compile time. ./gradlew build passes.

T4: Entity Modeling (JPA)
 Create entity/AirMeasurement.java
@Entity
@Table(name = "air_measurements", uniqueConstraints = @UniqueConstraint(columnNames = {"sensor_id", "pollutant_type", "timestamp"}))
Fields: Long id (PK, GenerationType.IDENTITY), String sensorId, String pollutantType, Double value, Double latitude, Double longitude, Instant timestamp, String city
Annotations: @Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor, @Builder
 Ensure @Column(name = "sensor_id"), @Column(name = "pollutant_type"), @Column(name = "timestamp") are explicitly set on the relevant fields to match the unique constraint column names
Definition of Done: Entity compiles. Unique constraint on (sensor_id, pollutant_type, timestamp) prevents duplicate measurement entries at database level. ./gradlew build passes. JPA auto-creates the air_measurements table on startup.

T5: Repository Layer
 Create repository/AirMeasurementRepository.java
extends JpaRepository<AirMeasurement, Long>
Add custom query method: Optional<AirMeasurement> findBySensorIdAndPollutantTypeAndTimestamp(String sensorId, String pollutantType, Instant timestamp)
Definition of Done: Interface compiles. Custom finder method present for dedup lookups. Spring Data JPA auto-implements at runtime.

T6: Parser / Mapping Layer
 Create parser/PulseDataParser.java annotated with @Component
Method: public AirMeasurement parse(PulseSensorRawDTO dto)
Logic:
Parse position string ("lat,lng") → latitude, longitude as Double
Parse stamp (ISO 8601) → Instant (UTC)
Parse value → Double
Set city to "skopje" (hardcoded for prototype)
Set pollutantType from dto.getType()
Set sensorId from dto.getSensorId()
Return null on any parse failure; log a warning with the reason (bad position, bad value, bad timestamp)
Use SLF4J Logger for warning-level logging
Definition of Done: Parser compiles. Manual mapping only (no MapStruct). Returns null safely on invalid input.

T6.5: Symptom Reporting Layer
 Create entity/SymptomReport.java
@Entity, @Table(name = "symptom_reports")
Fields: Long id (PK, GenerationType.IDENTITY), String neighborhood, String symptomType, Integer severity (1–5), Instant reportedAt
Annotations: @Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor, @Builder
 Create repository/SymptomReportRepository.java
extends JpaRepository<SymptomReport, Long>
 Create controller/SymptomController.java
@RestController, @RequestMapping("/api/symptoms")
Endpoint: POST /api/symptoms/report
Accepts @RequestBody SymptomReport
If reportedAt is null in the request, set reportedAt = Instant.now() server-side before save
Optionally reject future timestamps (reportedAt > Instant.now()) with 400 response
Persists via SymptomReportRepository.save()
Returns 200 OK
Definition of Done: Accepts JSON body, persists SymptomReport entity, returns 200 OK. reportedAt is server-controlled (defaults to Instant.now() if null, rejects future timestamps). Compiles successfully. ./gradlew build passes.

T7: Service Layer (Skeleton)
 Create service/PulseIngestionService.java annotated with @Service
Inject: PulseDataParser, AirMeasurementRepository
Method: public void ingest(List<PulseSensorRawDTO> rawData)
Loop through DTOs
Parse each via PulseDataParser.parse()
Skip null results (invalid input)
Save valid AirMeasurement entities via repository
Log summary: total received, successfully parsed, skipped
Definition of Done: Service compiles. Handles null-parse results gracefully. ./gradlew build passes.

T8: Controller Layer (REST API Skeleton)
 Create controller/PulseController.java
@RestController, @RequestMapping("/api/pulse")
Inject: PulseIngestionService
Endpoints:
GET /api/pulse/health → returns "AirCare Backend Running"
POST /api/pulse/import → accepts @RequestBody List<PulseSensorRawDTO>, calls ingest(), returns 200 OK
Definition of Done: Endpoints compile. Health endpoint returns string. Import endpoint accepts JSON body.

T9: Day 1 Build Validation
 Run ./gradlew clean build — must pass with zero errors
 Verify project structure matches specification
 Confirm all 7 Java files are present and compilable
Definition of Done: Clean build succeeds. All classes present in correct packages.

Day 2 — Data Enrichment, Validation & Error Handling
T10: Validation & Error Handling
 Add @Valid and Bean Validation annotations to PulseSensorRawDTO (e.g., @NotBlank on sensorId, stamp, type, position, value)
 Create dto/ApiErrorResponse.java — standard error response DTO with timestamp, status, message, details
 Create config/GlobalExceptionHandler.java (@RestControllerAdvice)
Handle MethodArgumentNotValidException → 400 with field errors
Handle HttpMessageNotReadableException → 400 with "Malformed JSON"
Handle generic Exception → 500 with safe message
Log all exceptions at appropriate levels
Definition of Done: Invalid JSON payloads return clean 400 responses. Unhandled exceptions return 500 with no stack trace leakage. ./gradlew build passes.

T11: Logging Strategy
 Add logback-spring.xml for structured logging configuration
Console appender with pattern: %d{ISO8601} [%level] %logger{36} — %msg%n
Root level: INFO
com.aircare.backend level: DEBUG
 Ensure all services/parsers use SLF4J LoggerFactory
 Add ingestion summary logging in PulseIngestionService:
total rows received
rows successfully parsed
rows skipped (with reasons)
Definition of Done: Logs are structured, parsers warn on bad data, ingestion service logs summary.

T12: Data Ingestion Robustness
 Add deduplication logic in PulseIngestionService:
Dedup uses AirMeasurementRepository.findBySensorIdAndPollutantTypeAndTimestamp(...) before saving
If a matching record already exists, skip the duplicate (log at DEBUG level)
 Add metric-type filtering in PulseDataParser or PulseIngestionService:
Keep only: pm25, pm10, temperature, humidity (per PRD rule R1)
Skip unknown types with warning log
 Add geographic bounding-box filter (per PRD rule R3):
lat: 41.90 – 42.10
lng: 21.30 – 21.60
Skip out-of-bounds sensors with warning log
 Improve timestamp parsing:
Handle multiple ISO 8601 formats (Z suffix, +00:00 offset)
Always store as Instant (UTC)
Definition of Done: Duplicate rows are skipped. Invalid types are filtered. Out-of-bounds sensors are excluded. Timestamp edge cases are handled. ./gradlew build passes.

T12.5: Neighborhood Aggregation Layer
 Create dto/NeighborhoodAirSummaryDTO.java
Fields: String neighborhood, Double avgPm25, Double avgPm10, Integer measurementCount, Instant calculatedAt
Annotations: @Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor, @Builder
 Create service/NeighborhoodAggregationService.java annotated with @Service
Inject: AirMeasurementRepository
Responsibilities:
Fetch all AirMeasurement records from repository
Group by neighborhood using simple geographic grid clustering (lat/lng ranges)
For prototype: define neighborhoods as fixed grid cells (0.01° increments)
Compute per neighborhood: average PM2.5, average PM10, measurement count
Set calculatedAt to Instant.now()
Neighborhood is NOT stored in AirMeasurement — it is derived dynamically from latitude/longitude
Neighborhood key formula: neighborhoodKey = (Math.floor(lat * 100) / 100) + "_" + (Math.floor(lng * 100) / 100)
Method: public List<NeighborhoodAirSummaryDTO> aggregate()
All computation is in-memory — no database writes required
Definition of Done: Aggregation works in-memory using repository data. Returns grouped NeighborhoodAirSummaryDTO list. Neighborhood derived dynamically from lat/lng (no DB column added to AirMeasurement). No database writes. Compiles successfully. ./gradlew build passes.

T13: External API Integration (Pulse.eco REST Client)
 Create config/RestClientConfig.java — configure a RestTemplate bean with reasonable timeouts (connect: 5s, read: 10s)
 Create service/PulseEcoClient.java (@Service)
Method: public List<PulseSensorRawDTO> fetchCurrentData()
Calls GET https://skopje.pulse.eco/rest/current
Maps JSON array → List<PulseSensorRawDTO>
Handles HTTP errors gracefully (log + return empty list)
 Add debug endpoint POST /api/debug/pulse/fetch-current (per PRD):
Calls PulseEcoClient.fetchCurrentData()
Passes to parser/service
Returns grouped summary: totalRows, keptRows, groupCount, sampleGroups
Definition of Done: Live Pulse.eco fetch works. HTTP errors don't crash the app. Debug endpoint returns parsed summary. ./gradlew build passes.

T14: Day 2 Build Validation
 Run ./gradlew clean build — must pass
 Manual test via Postman/curl:
GET /api/pulse/health → 200
POST /api/pulse/import with sample JSON → 200
POST /api/pulse/import with invalid JSON → 400 with clean error
POST /api/debug/pulse/fetch-current → live data summary
Definition of Done: All endpoints respond correctly. Validation errors return structured JSON. Live Pulse fetch returns data.

Day 3 — Testing, Forecasting Prep & Future Scalability
T15: Testing Structure (Unit Tests)
 Create test/.../parser/PulseDataParserTest.java
Test valid DTO → correct AirMeasurement fields
Test invalid position string → returns null
Test invalid value string → returns null
Test invalid timestamp → returns null
Test missing fields → returns null
 Create test/.../service/PulseIngestionServiceTest.java
Test with mixed valid/invalid DTOs → only valid ones saved
Test with empty list → no saves
Test deduplication (if implemented) → skip duplicates
Mock AirMeasurementRepository and PulseDataParser
 Create test/.../controller/PulseControllerTest.java
Use @WebMvcTest for slice testing
Test GET /api/pulse/health → 200 + expected body
Test POST /api/pulse/import with valid body → 200
Test POST /api/pulse/import with malformed body → 400
Definition of Done: All unit tests pass via ./gradlew test. Parser edge cases covered. Service logic verified with mocks.

T16: Forecasting Preparation (Structure Only)
 Create entity/RiskForecast.java (placeholder entity, no logic):
Fields: Long id, String neighborhood, Instant forecastTime, Double riskScore, String riskLevel, Instant createdAt
@Entity, @Table(name = "risk_forecasts")
 Create repository/RiskForecastRepository.java (empty, extends JpaRepository)
 Create service/ForecastService.java (skeleton with TODO comments)
Method stub: public void generateForecast() → logs "Forecast not yet implemented"
 Create dto/RiskForecastDTO.java (placeholder fields matching entity)
⚠️ No ML logic, no training, no actual forecasting. Only structural preparation for future integration.

Definition of Done: Placeholder classes compile. No runtime logic. ./gradlew build passes.

T17: Future Scalability Tasks (Structure Only)
 Create config/SchedulerConfig.java (placeholder, disabled by default)
Contains @EnableScheduling commented out
Contains TODO for cron-based Pulse.eco fetch
 Create service/AlertService.java (skeleton)
Method stub: public void evaluateAlerts() → logs "Alert system not yet implemented"
 Add TODO comments in PulseIngestionService for:
Batch saving (saveAll() optimization)
Async ingestion (@Async)
Caching layer for recent readings
⚠️ None of these are functional yet. Only placeholders and TODOs for future work.

Definition of Done: Placeholder files compile. TODOs are documented. No runtime side effects.

T18: Day 3 Build Validation & Final Verification
 Run ./gradlew clean build — full build must pass
 Run ./gradlew test — all tests pass
 Verify complete project structure matches specification
 Review all logging is consistent (SLF4J, no System.out.println)
 Verify no Maven files exist (no pom.xml)
 Confirm all time handling uses Instant (UTC)
Definition of Done: Clean build + all tests green. Project structure verified. Codebase is clean and consistent.

Summary Matrix
Day	Tasks	Focus
1	T1 – T6.5, T7 – T9	Scaffolding, DTO, Entity, Parser, Symptom Reporting, Service, Controller, Build
2	T10 – T12.5, T13 – T14	Validation, Logging, Dedup, Neighborhood Aggregation, Pulse.eco Client, Error Handling
3	T15 – T18	Testing, Forecast Prep, Future Placeholders, Final Validation
Constraints (apply to all tasks)
Java 21 only
Gradle only (NO Maven)
Manual mapping only (NO MapStruct)
No forecasting logic (only structure prep)
No scheduler (only placeholder)
No security / auth
Must compile at every checkpoint
All timestamps in UTC (Instant)
Clean code, SLF4J logging, no System.out
Verification Plan
Automated Tests
./gradlew clean build — run after every parent task completes
./gradlew test — run after T15 to verify all unit tests pass
Commands are run from the AirCareBackEnd project root
Manual Verification
After Day 1:

Start app with ./gradlew bootRun (requires local PostgreSQL on port 5432 with database aircare)
curl http://localhost:8080/api/pulse/health → expect "AirCare Backend Running"
curl -X POST http://localhost:8080/api/pulse/import -H "Content-Type: application/json" -d '[{"sensorId":"1001","stamp":"2026-02-13T12:00:00Z","type":"pm25","position":"42.0,21.4","value":"35.5"}]' → expect 200 OK