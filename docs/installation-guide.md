# Installation and local run

## Prerequisites

- Java 21 JDK, Maven 3.9+, MySQL 8, Node.js 20+, npm, Python 3.10+ on Raspberry Pi OS.
- Create MySQL database `presence_monitoring` and a least-privileged user. Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `GATEWAY_TIMEOUT_SECONDS`, `ATTENDANCE_THRESHOLD`, and `FRONTEND_ORIGIN` in the backend environment. Never use sample secrets in a shared environment.
- Flyway creates tables on backend startup; Hibernate validates them.

## Backend

From `backend/`: `mvn spring-boot:run`. The server binds to `0.0.0.0:8080`. Provision a faculty row with a BCrypt password hash before login (generate a hash with Spring's `BCryptPasswordEncoder` in a trusted local utility; do not store plaintext). Environment vars are read by Spring.

Register a gateway as authenticated faculty: `POST /api/v1/gateways` JSON `{"id":"RPI_CLASS_01","name":"Room 1 Pi","location":"Classroom 1"}`. Save the returned API key securely; it is displayed once.

## Frontend

From `frontend/`: `npm install`, set `VITE_API_BASE_URL=http://localhost:8080/api/v1` and `VITE_WS_URL=http://localhost:8080/ws`, then `npm run dev`. Open `http://localhost:5173`. Build with `npm run build`.

## Raspberry Pi LAN connection

Determine the laptop Wi-Fi IPv4 address using `ipconfig`; configure Windows Firewall to allow TCP 8080 on Private network only. Set Pi `BACKEND_URL=http://<laptop-lan-ip>:8080`, `GATEWAY_ID`, and `GATEWAY_API_KEY`, then install requirements and run the scanner. Do not set localhost on the Pi.

## Deployment

Use HTTPS termination, production-grade secret storage, MySQL backups, service supervision, log rotation, and locked-down network rules. Restrict CORS and firewall rules. Replace local demo Basic auth storage with an authenticated session or short-lived token and secure the STOMP handshake before exposure beyond the demo LAN.

