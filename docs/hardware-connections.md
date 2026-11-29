# Hardware connections

The XIAO tag advertises the 8-byte FICR device ID in manufacturer data for company `0xFFFF`, with local name `TAG`. Keep the tag battery-powered and place one Pi scanner per room/gateway. Pi and Windows laptop must share a reachable Wi-Fi/LAN; allow inbound TCP 8080 through Windows Firewall only on the trusted Private network profile.

For firmware and battery specifics see [firmware/nrf52840/README.md](../firmware/nrf52840/README.md). Check polarity against the exact board revision. Use USB first; battery installation and charging must follow Seeed's board documentation and LiPo safety guidance. BLE reception range varies with walls, interference, people and antenna orientation; RSSI is not a reliable distance measurement.

