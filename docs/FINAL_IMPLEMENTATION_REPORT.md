# Final implementation report

## A. Completed functionality

- Established the monorepo from scratch; the workspace contained no Phase 1 files.
- Spring Boot REST backend with JPA/Flyway model, faculty Basic authentication backed by BCrypt, student/device/gateway/class/attendance APIs, gateway-key observation ingestion, presence state processing, timeout scheduler, multi-gateway aggregation, duplicate event check, and STOMP presence broadcasts.
- React/Vite dashboard reads backend data, subscribes to `/topic/presence`, lists students/devices/classes/gateways/attendance, provides basic create flows for student/device/gateway/class, and downloads attendance CSV.
- Pi Bleak scanner reads only actual company `0xFFFF` advertisements, batches observations, uses UTC timestamps, retries HTTP failures and loads credentials from environment.
- A separate development HTTP simulator requires `ALLOW_SIMULATED_OBSERVATIONS=true` and an existing registered test ID; it is never used by the real scanner.
- nRF52840 sketch example reads the FICR ID and advertises a TAG payload; setup and safety documentation supplied.
- MySQL migration and dev-only, environment-gated development seeder. No committed passwords or API secrets.

## B. Project folder structure

`backend/` Spring app and Flyway; `frontend/` React/Vite UI; `raspberry-pi/` Bleak scanner; `firmware/nrf52840/` sample tag sketch; `docs/` operational and design documents; root `.env.example`, `.gitignore`, README.

## C. Backend modules implemented

Entities: Student, BleDevice, DeviceAssignment, Gateway, DevicePresence, PresenceSession, PresenceEvent, Faculty, ClassSession, Attendance. Repositories include filtering, assignment history, duplicate-event lookup and pessimistic device locking. Controller exposes the documented v1 endpoints. Presence timeout defaults to 30 seconds. Active presence is aggregated across gateways. Attendance is calculated on scheduled interval overlap and assignment history, with configurable 75% threshold.

## D. Frontend pages implemented

Faculty login, dashboard, live presence, student directory, devices, attendance, class sessions, gateway status. The dashboard has a presence split chart and recent activity. Student/device/gateway/class create flows, student edit/deactivate, device assign/reassign/deactivate, class start/end, and CSV export are wired to APIs. Forms currently use browser prompts; advanced table sorting/pagination, daily/weekly/monthly analytics, and attendance review UI remain incomplete.

## E. Database tables and relationships

`students`, `devices`, `device_assignments`, `gateways`, `device_presence`, `presence_events`, `presence_sessions`, `faculty`, `class_sessions`, `attendance`. A student/device may have historical assignments; generated unique active keys enforce one current device per student and one current student per device in MySQL. See [database schema](database-schema.md).

## F. REST API list

Student: `POST/GET /students`, `GET/PUT/DELETE /students/{id}`. Device: `POST/GET /devices`, `GET /devices/{id}`, `POST /devices/assign`, `PUT /devices/{id}/assign`, `PATCH /devices/{id}/deactivate`. Gateway: `POST/GET /gateways`, `GET /gateways/{id}`, `GET /gateways/{id}/status`. IoT: `POST /observations`. Dashboard/presence: `GET /dashboard/summary`, `GET /presence`. Classes: `POST/GET /classes`, `GET/PUT /classes/{id}`, `POST /classes/{id}/start`, `POST /classes/{id}/end`. Attendance: `GET /attendance`. Full bodies and sample request are in [API documentation](api-documentation.md).

## G. Raspberry Pi integration details

`ble_scanner.py` continuously scans Bleak manufacturer data keyed by `0xFFFF`; first 8 payload bytes normalize to uppercase 16-hex. Repeated advertisements are rate-limited per tag, batched, timestamped, and sent with `X-Gateway-API-Key`. Network failures retry with exponential delay while the BLE scanner remains active. Pending observations are memory-only and may be lost on Pi restart or prolonged outage. `simulate_observations.py` is a separate opt-in development sender and does not inspect BLE.

## H. nRF52840 firmware details

Sketch reads FICR `DEVICEID[0..1]`, serializes eight little-endian bytes, uses manufacturer company `0xFFFF`, name `TAG`, and requests about 500 ms advertising. The precise API and interval must be confirmed against the installed Seeed nRF52 core and checked with nRF Connect before use.

## I. Security implementation

Faculty routes use HTTP Basic and BCrypt hashes in MySQL. Gateway keys are generated once, returned on creation, and stored only as SHA-256 hashes; observation route requires the key header. CORS is configured for the local Vite origin; gateway details omit the hash. Secrets are environment-provided. Basic auth is demo-grade and must run only over HTTPS outside a trusted local network. STOMP handshake authorization, secure browser credential/session storage, rate limits, and stronger key rotation are not implemented.

## J. Tests executed and actual results

- Backend: `mvn "-Dmaven.repo.local=D:/Mega_project/.m2/repository" test` — **BUILD SUCCESS**, 2 tests, 0 failures/errors/skips. Tests cover malformed IDs and unknown-device handling.
- Frontend: `npm.cmd test` — **PASS**, 2 tests for WebSocket presence merge/add behavior.
- Frontend production build: `npm.cmd run build` — **PASS**. Vite reports a 649 kB minified JS chunk (>500 kB advisory); build is successful.
- No physical BLE test has been run; MySQL migration was not applied to a live MySQL instance. The local MySQL80 service is stopped and Python is not installed on the Windows development host.

## K. Build status

Backend tests and compilation pass on available Java 22 with Maven compiling using `--release 21`. Frontend production build passes. MySQL migration has not been applied against a live MySQL server; runtime schema validation and complete integration therefore remain unverified.

## L. Known bugs and limitations

- Only 2 focused backend unit tests; no integration test suite or frontend test cases yet.
- Class attendance is finalized at class end and computes presence overlaps, but concurrent schedules for the same division, manual audited corrections, and per-subject reporting need more work.
- Dashboard create/edit flows use prompts; no advanced forms, sorting, or pagination.
- No JWT/session auth; Basic is held in browser session storage. STOMP authentication is not enforced.
- No durable Pi queue, rate limiting, or production observability.
- RSSI does not estimate exact distance. BLE packet loss and short signal interruptions can affect times. Timeout defaults to 30 seconds.
- The example firmware must be compiled/verified against the user's exact board package and existing tag advertising must be preserved if it already matches.

## M. Exact commands to start components

Backend (PowerShell from `backend/`): `mvn "-Dmaven.repo.local=D:/Mega_project/.m2/repository" spring-boot:run`. For development fixtures, set `SPRING_PROFILES_ACTIVE=dev`, `FACULTY_EMAIL`, `FACULTY_PASSWORD`, `GATEWAY_ID`, and `GATEWAY_API_KEY` first. Without dev profile, provision a faculty record via a trusted administrative SQL process using a BCrypt hash.

Frontend from `frontend/`: `npm install`; set `VITE_API_BASE_URL=http://localhost:8080/api/v1` and `VITE_WS_URL=http://localhost:8080/ws`; `npm run dev`. Build: `npm run build`.

Pi from `raspberry-pi/`: `python3 -m venv .venv`; activate; `pip install -r requirements.txt`; export `BACKEND_URL`, `GATEWAY_ID`, `GATEWAY_API_KEY`; `python ble_scanner.py`.

## N. Configuration values user must provide

MySQL URL/username/password; faculty email/password for dev seeding; gateway ID and API key (or register gateway through API and save one-time key); laptop LAN IP for Pi; frontend API/WS URLs; optional gateway timeout and attendance threshold. Never commit actual secrets. JWT is not used; faculty authentication is HTTP Basic with BCrypt-backed account hashes.

## O. Physical hardware connections and setup tasks

Install Seeed nRF52 Arduino support, select XIAO nRF52840, inspect/upload firmware only after checking current tag behavior; power tag via USB initially; validate battery polarity/rating and charging safety; install Raspberry Pi OS/BlueZ; enable Pi Bluetooth and Wi-Fi; install Bleak; place Pi in classroom and verify RSSI captures.

## P. End-to-end testing procedure

1. Start MySQL and backend; verify Flyway startup.
2. Configure dev faculty credentials and sign in.
3. Register gateway, store its one-time API key, and set Pi environment.
4. Register a student, register the observed hardware ID, and assign device.
5. Start Pi scanner near the actual tag; confirm dashboard and `GET /presence` transition to PRESENT.
6. Stop/disable tag advertising and wait beyond configured timeout; confirm ABSENT and session closure.
7. Create and start a class interval, collect real tag presence, end class after schedule, inspect attendance and export CSV.
8. With two gateways, stop one and confirm the other keeps device PRESENT.
9. Test unauthorized gateway key and faculty credentials; verify rejected requests.

## Q. Remaining manual work

Install/run MySQL, provision secrets and faculty identity, install frontend packages if network allows, configure Windows firewall and LAN address, install Pi dependencies and service, flash/verify hardware firmware, perform real BLE and two-gateway tests, review security before any non-demo exposure.

## R. Future improvements

Authenticated STOMP handshake, short-lived login sessions, audited faculty corrections, durable Pi queue, complete CRUD forms, export filters, optimized aggregate attendance queries, scheduled class close jobs, broad integration/UI tests, deployment manifests and gateway provisioning/rotation workflow.

## Final checklist

1. **Completed by Codex:** repository scaffold, backend model/APIs, migration, presence and attendance path, React data views/basic create UI, Pi scanner, firmware example and documentation.
2. **Requires user:** configure MySQL and secrets; provision faculty; run installation commands; review the report's incomplete UI/security items.
3. **Requires physical hardware:** flash/inspect the XIAO, power tag safely, install Pi/BlueZ and prove real advertisements.
4. **Requires network configuration:** laptop LAN address, Private-profile firewall allowance for 8080, Pi Wi-Fi reachability, HTTPS for any deployment beyond a trusted demo LAN.
5. **Before final demonstration:** complete Maven/npm verification, apply migration, sign in, capture a real tag, show PRESENT/ABSENT timeout, create class, calculate attendance, export CSV, and verify multi-gateway behavior.

