# Database schema

Flyway migration `V1__initial_schema.sql` owns the schema; Hibernate runs in `validate` mode.

```mermaid
erDiagram
 STUDENTS ||--o{ DEVICE_ASSIGNMENTS : receives
 DEVICES ||--o{ DEVICE_ASSIGNMENTS : assigned
 DEVICES ||--o{ DEVICE_PRESENCE : observed
 GATEWAYS ||--o{ DEVICE_PRESENCE : sees
 DEVICES ||--o{ PRESENCE_SESSIONS : creates
 DEVICES ||--o{ PRESENCE_EVENTS : records
 GATEWAYS ||--o{ PRESENCE_EVENTS : receives
 GATEWAYS ||--o{ CLASS_SESSIONS : hosts
 CLASS_SESSIONS ||--o{ ATTENDANCE : calculates
 STUDENTS ||--o{ ATTENDANCE : earns
```

Tables: students, devices, device_assignments (history and nullable unassigned timestamp), gateways (hash only), device_presence (unique device/gateway current state), presence_events (observation audit), presence_sessions, faculty, class_sessions, attendance (unique class/student, seconds, percentage/status/review fields). Timestamps use UTC-oriented `Instant` values. Indexes support group listing, assignment lookup, observation time, session device/start and class date/division.

The application enforces at most one active device per student and closes an active assignment before reassignment. The active assignment uniqueness is enforced transactionally in the API; for high write concurrency add a database generated active key or dedicated constraint strategy.

