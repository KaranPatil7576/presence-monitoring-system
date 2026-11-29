"""Explicit development-only HTTP observation simulator; it does not scan BLE."""
import asyncio
import logging
import os
from datetime import datetime, timezone
import aiohttp
from api_client import send_batch
from config import BATCH_INTERVAL_SECONDS, GATEWAY_ID, validate

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(name)s: %(message)s")
log = logging.getLogger("presence.simulator")

async def main():
    if os.getenv("ALLOW_SIMULATED_OBSERVATIONS") != "true":
        raise RuntimeError("Set ALLOW_SIMULATED_OBSERVATIONS=true to explicitly enable this development simulator")
    device_id = os.getenv("SIM_DEVICE_ID", "").replace(":", "").replace("-", "").upper()
    if len(device_id) != 16 or any(c not in "0123456789ABCDEF" for c in device_id):
        raise RuntimeError("Set SIM_DEVICE_ID to a registered 16-character development device ID")
    validate()
    log.warning("SIMULATION ONLY: sending synthetic observations for device %s via gateway %s", device_id, GATEWAY_ID)
    timeout = aiohttp.ClientTimeout(total=10)
    async with aiohttp.ClientSession(timeout=timeout) as session:
        while True:
            await send_batch(session, [{"deviceId": device_id, "rssi": -55, "observedAt": datetime.now(timezone.utc).isoformat()}])
            await asyncio.sleep(BATCH_INTERVAL_SECONDS)

if __name__ == "__main__":
    try:
        asyncio.run(main())
    except KeyboardInterrupt:
        log.info("Simulator stopped")
