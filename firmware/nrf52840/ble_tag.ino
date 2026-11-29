#include <bluefruit.h>

// XIAO nRF52840 FICR device ID is a two-word (64-bit) factory value.
static uint8_t tagId[8];

void setup() {
  // Nordic FICR DEVICEID registers are exposed by the Seeed nRF52 Arduino core.
  const uint32_t word0 = NRF_FICR->DEVICEID[0];
  const uint32_t word1 = NRF_FICR->DEVICEID[1];
  for (int i = 0; i < 4; ++i) {
    tagId[i] = (word0 >> (8 * i)) & 0xFF;
    tagId[i + 4] = (word1 >> (8 * i)) & 0xFF;
  }

  Bluefruit.begin();
  Bluefruit.setName("TAG");
  Bluefruit.Advertising.stop();
  Bluefruit.Advertising.clearData();
  Bluefruit.Advertising.addFlags(BLE_GAP_ADV_FLAGS_LE_ONLY_GENERAL_DISC_MODE);
  Bluefruit.Advertising.addTxPower();
  Bluefruit.Advertising.addName();
  // Bluefruit helper writes company ID 0xFFFF (little endian) followed by these 8 bytes.
  Bluefruit.Advertising.addManufacturerData(0xFFFF, tagId, sizeof(tagId));
  Bluefruit.Advertising.setType(BLE_GAP_ADV_TYPE_NONCONNECTABLE_SCANNABLE_UNDIRECTED);
  Bluefruit.Advertising.setInterval(800, 800); // 800 * 0.625ms = 500 ms
  Bluefruit.Advertising.start(0);
}

void loop() { delay(1000); }

