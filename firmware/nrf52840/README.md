# XIAO nRF52840 tag firmware

The sketch uses the Nordic FICR `DEVICEID[0]` and `[1]` factory words; it does not invent a random ID. The ID is serialized little-endian as eight bytes. Bluefruit's manufacturer-data helper adds company identifier `0xFFFF`; the Pi obtains the remaining bytes through Bleak's manufacturer-data mapping and uses the first eight bytes. Name is `TAG`.

Install Arduino IDE and Seeed's nRF52 board support, select the Seeed XIAO nRF52840, connect by USB, compile, and upload. Verify in nRF Connect that the local name is TAG and manufacturer data shows company ID FFFF followed by eight bytes. Register the displayed ID in the faculty API and assign it to a student.

The sketch's advertising interval call uses the Bluefruit library's interval units; confirm the exact unit for the installed Seeed core and tune it to approximately 500 ms (BLE interval units are commonly 0.625 ms, so 800 units is 500 ms). If the shipped tag firmware already emits a compatible format, preserve it and verify the payload before flashing this example.

Power via USB for initial validation. For battery use only a protected, correctly rated LiPo connected to the board's documented BAT pads with polarity checked; never reverse polarity, short the cell, charge unattended, or use a swollen/damaged battery. Follow the board manufacturer's charging limits. Validate battery wiring and charger behavior before field installation.

