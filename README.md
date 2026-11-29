# Student Presence Monitoring

IoT attendance project for BLE tags (Seeed Studio XIAO nRF52840), Raspberry Pi 5 scanners, a Spring Boot API, MySQL/Flyway, and a React faculty dashboard.

## Current state

This workspace did not contain the reported Phase 1 implementation. This repository is being established from scratch. The system design keeps device identity resolution on the backend, separates BLE presence from class attendance, and uses gateway-specific last-seen records so one gateway losing a tag does not immediately make it absent.

See [docs/FINAL_IMPLEMENTATION_REPORT.md](docs/FINAL_IMPLEMENTATION_REPORT.md) for implemented scope, verification results, hardware tasks, and limitations. Begin with [docs/installation-guide.md](docs/installation-guide.md).

## Components

- `backend/`: Java 21, Spring Boot, JPA, MySQL, Flyway, REST and STOMP WebSocket.
- `frontend/`: Vite, React, Tailwind, Axios, Recharts and STOMP.
- `raspberry-pi/`: Bleak continuous scanner and batched authenticated HTTP client.
- `firmware/nrf52840/`: Arduino-compatible tag sketch and board setup notes.
- `docs/`: architecture, schema, API, hardware, operation, testing and user guides.

## Hardware data path

The tag advertises company ID `0xFFFF` plus its eight-byte FICR ID. A Pi extracts the 8 bytes, sends the normalized 16-character hex string and RSSI with UTC time. The backend authenticates the gateway key hash, resolves the active device assignment, records a gateway observation, and publishes only meaningful presence transitions. Attendance is calculated from presence-session overlap with a scheduled class interval.

## Local development

Configure MySQL and environment variables as described in `docs/installation-guide.md`. Start the backend from `backend/`, then the Vite app from `frontend/`. The Pi must use the laptop's LAN address, not localhost. Hardware and network setup are required for real BLE verification.

