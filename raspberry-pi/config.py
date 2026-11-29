import os

BACKEND_URL = os.getenv("BACKEND_URL", "").rstrip("/")
GATEWAY_ID = os.getenv("GATEWAY_ID", "")
GATEWAY_API_KEY = os.getenv("GATEWAY_API_KEY", "")
SCAN_SECONDS = float(os.getenv("SCAN_SECONDS", "5"))
BATCH_INTERVAL_SECONDS = float(os.getenv("BATCH_INTERVAL_SECONDS", "10"))
OBSERVATION_MIN_INTERVAL_SECONDS = float(os.getenv("OBSERVATION_MIN_INTERVAL_SECONDS", "10"))
RSSI_MIN = int(os.getenv("RSSI_MIN", "-100"))

def validate():
    missing = [name for name, value in (("BACKEND_URL", BACKEND_URL), ("GATEWAY_ID", GATEWAY_ID), ("GATEWAY_API_KEY", GATEWAY_API_KEY)) if not value]
    if missing:
        raise RuntimeError("Missing required configuration: " + ", ".join(missing))
    if "localhost" in BACKEND_URL or "127.0.0.1" in BACKEND_URL:
        raise RuntimeError("BACKEND_URL on the Pi must use the laptop LAN IP, not localhost")

