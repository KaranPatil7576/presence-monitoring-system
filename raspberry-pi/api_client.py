import asyncio
import logging
import random
from datetime import datetime, timezone
import aiohttp
from config import BACKEND_URL, GATEWAY_API_KEY, GATEWAY_ID

log = logging.getLogger("presence.api")

async def send_batch(session: aiohttp.ClientSession, batch: list[dict]) -> bool:
    if not batch:
        return True
    url = f"{BACKEND_URL}/api/v1/observations"
    headers = {"X-Gateway-API-Key": GATEWAY_API_KEY}
    payload = [{**item, "gatewayId": GATEWAY_ID, "observedAt": item.get("observedAt") or datetime.now(timezone.utc).isoformat()} for item in batch]
    delay = 1.0
    for attempt in range(6):
        try:
            async with session.post(url, json=payload, headers=headers) as response:
                if response.status in (200, 202):
                    log.info("Backend accepted %d observation(s)", len(batch))
                    return True
                body = await response.text()
                log.warning("Backend returned HTTP %s: %s", response.status, body[:300])
                if response.status in (400, 401, 403):
                    return False
        except (aiohttp.ClientError, asyncio.TimeoutError) as exc:
            log.warning("Backend unavailable (attempt %d/6): %s", attempt + 1, exc)
        await asyncio.sleep(min(delay, 30) + random.random() * 0.3)
        delay *= 2
    return False

