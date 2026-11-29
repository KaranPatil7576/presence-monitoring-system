# Testing and verification

Run backend unit/integration checks from `backend/` with `mvn test`; this requires Java 21-compatible toolchain and dependency access. Run frontend build with `npm run build` and frontend tests with `npm test`. Hardware acceptance requires a powered tag, Pi Bluetooth adapter, both devices on the same network, and real captures visible in backend logs.

Suggested end-to-end: create a faculty credential; register a gateway and save its one-time API key; add student and device, assign them; start the Pi scanner; verify `GET /api/v1/presence` shows PRESENT and the browser updates; stop tag advertising and wait timeout; verify ABSENT; schedule/start class; allow actual presence; end class; inspect attendance and export CSV. Test two gateways by scanning the same tag from both, then stopping only one scanner and confirming the shared state remains present while the other gateway continues to report.

For backend/UI development without the tag, the separate Raspberry Pi script `simulate_observations.py` can post synthetic observations only with `ALLOW_SIMULATED_OBSERVATIONS=true` and a registered test device ID. It is deliberately not imported by the real scanner. Do not treat simulated data or manually posted requests as proof of actual BLE hardware integration.

