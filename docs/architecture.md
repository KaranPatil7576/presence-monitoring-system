# Architecture

```mermaid
flowchart LR
 T[XIAO nRF52840 BLE tag] -->|0xFFFF + 8-byte FICR ID| P[Raspberry Pi 5 / Bleak]
 P -->|authenticated observation batches| B[Spring Boot REST API]
 B --> D[(MySQL / Flyway)]
 B -->|STOMP state transitions| F[React faculty dashboard]
```

The Pi reports hardware IDs; only the backend resolves active device assignments. Gateway keys are issued once and stored server-side as SHA-256 hashes. Each `(device,gateway)` has a latest observation; a device remains PRESENT while any gateway observation remains within the configured timeout. A single active presence session is maintained per device. Timeout closes it at latest observation plus timeout. Presence sessions are separate from class attendance. Completed class attendance sums overlap with scheduled class windows.

The initial implementation uses Spring HTTP Basic backed by BCrypt-protected faculty accounts. It is suitable for a trusted local demo network only; deploy behind HTTPS and replace browser-stored Basic credentials with short-lived token/session handling before a wider deployment. WebSocket endpoint currently accepts local frontend origins and has no message destinations exposed for writes; production deployments must add authenticated STOMP handshake authorization.

RSSI is an approximate radio measurement, not distance. Walls, body position, interference and tag battery affect detection. Multi-gateway overlap is handled by keeping independent last-seen values.

