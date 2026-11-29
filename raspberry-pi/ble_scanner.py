"""Real BLE scanner for XIAO tags; no simulated detections are generated."""
import asyncio
import logging
from datetime import datetime, timezone
import aiohttp
from bleak import BleakScanner
from api_client import send_batch
from config import BATCH_INTERVAL_SECONDS, OBSERVATION_MIN_INTERVAL_SECONDS, RSSI_MIN, SCAN_SECONDS, validate

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(name)s: %(message)s")
log = logging.getLogger("presence.scanner")
COMPANY_ID = 0xFFFF

async def main():
    validate()
    last_seen: dict[str, float] = {}
    pending: dict[str, dict] = {}
    lock = asyncio.Lock()

    def detected(device, advertisement):
        payload = advertisement.manufacturer_data.get(COMPANY_ID)
        if payload is None or len(payload) < 8:
            return
        device_id = bytes(payload[:8]).hex().upper()
        rssi = advertisement.rssi if advertisement.rssi is not None else device.rssi
        if rssi is not None and rssi < RSSI_MIN:
            return
        now = asyncio.get_running_loop().time()
        if now - last_seen.get(device_id, 0) < OBSERVATION_MIN_INTERVAL_SECONDS:
            return
        last_seen[device_id] = now
        pending[device_id] = {"deviceId": device_id, "rssi": rssi, "observedAt": datetime.now(timezone.utc).isoformat()}
        log.info("Detected tag %s at RSSI %s dBm", device_id, rssi)

    timeout = aiohttp.ClientTimeout(total=10)
    async with aiohttp.ClientSession(timeout=timeout) as session:
        scanner = BleakScanner(detected)
        await scanner.start()
        log.info("Scanning BLE advertisements for company 0xFFFF")
        try:
            while True:
                await asyncio.sleep(BATCH_INTERVAL_SECONDS)
                async with lock:
                    batch = list(pending.values())
                    pending.clear()
                if batch:
                    await send_batch(session, batch)
        finally:
            await scanner.stop()

if __name__ == "__main__":
    try:
        asyncio.run(main())
    except KeyboardInterrupt:
        log.info("Scanner stopped")

