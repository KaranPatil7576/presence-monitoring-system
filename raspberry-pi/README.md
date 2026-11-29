# Raspberry Pi scanner

This service scans real BLE advertisements using Bleak. It reads manufacturer data under company identifier `0xFFFF`, takes the next eight bytes as the tag ID, normalizes to uppercase 16-character hex, and posts RSSI/UTC observations in bounded batches. The Pi has no student mapping. Failed connections retry with exponential backoff while scanning continues.

Install Python 3.10+ and BlueZ on Raspberry Pi OS, then `python -m venv .venv`, activate it, and run `pip install -r requirements.txt`. Copy `.env.example` to `.env`, set the laptop's reachable LAN IP, gateway ID, and one-time issued API key, then export those values before running `python ble_scanner.py`. Do not use localhost from the Pi. Configure MySQL and the backend first. See `../docs/installation-guide.md` for firewall instructions.

On Linux the scanner needs Bluetooth permissions and the Bluetooth service running. Validate raw advertisements using `bluetoothctl` or nRF Connect near the tag. A backend outage causes logs/retry; observations are kept in memory only and may be lost on Pi restart. Use a managed service plus local durable queue for deployment.

For a clearly separate development HTTP test, run `simulate_observations.py` only after setting `ALLOW_SIMULATED_OBSERVATIONS=true` and a registered dev `SIM_DEVICE_ID`. It posts synthetic data without opening a BLE scanner. It is not evidence of real radio reception; the normal `ble_scanner.py` never generates detections.

