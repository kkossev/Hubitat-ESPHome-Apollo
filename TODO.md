# TODO - open user requests

Open requests for the ESPHome Apollo drivers, collected from the Hubitat community forum and checked against the code on the `development` branch.

Analyzed threads:

- [155982](https://community.hubitat.com/t/-/155982) - "[BETA] Apollo Automation AIR-1 Driver", 7 posts, analyzed on 2026-12-26

Work on one item at a time. Mark an item `[x]` only after it is confirmed on the hub.

## 1. New firmware (ESPHome 2026.7+)

### 1.1 `[ ]` AIR-1 with firmware 26.10.8.1: "Entity for key ... not found" - **VERIFY ON DEVICE**

Reported by `firework` on 2026-11-10 ([#7](https://community.hubitat.com/t/-/155982/7)), not answered yet. The post has two separate problems:

- **Entities not found:** the new firmware does not send `object_id`, so the new entities are not registered. Library 3.2.0 derives it from the entity name ([ESPHome-API-Library-KK-mod.groovy:1344](Libraries/ESPHome-API-Library-KK-mod.groovy#L1344)).
- **"unexpected EOF decoding protobuf message", then "expecting delimiter 0x00 but got 0x65":** a message that arrived one byte short was parsed too early. Fixed in library 3.1.0 ([ESPHome-API-Library-KK-mod.groovy:323](Libraries/ESPHome-API-Library-KK-mod.groovy#L323)).

Local simulation (2026-12-26) with the entity names from firmware 26.10.8.1:

| | AIR-1 1.0.1, library 3.0.0 | AIR-1 1.0.3, library 3.2.0 |
|---|---|---|
| New device: recognized sensors | 0 of 34 | 34 of 34 |
| Message split at each of 1551 positions | 91 with errors | 0 with errors |

Still to do:

- test with a real AIR-1 with this firmware (`firework` could be asked);
- after a successful test, change the "Supported Firmware" note in [README.md](README.md#L44);
- release: HPM does not offer the fixes yet, the manifest version is still 1.0.5 and library 3.2.0 is only on `development`.

### 1.2 `[ ]` Do not log a warning for the "Firmware Update" entity

Reported in the same post ([#7](https://community.hubitat.com/t/-/155982/7)). Message types 116 (`ListEntitiesUpdateResponse`) and 117 (`UpdateStateResponse`) are not known to the library, so they are logged as "unhandled message type" ([ESPHome-API-Library-KK-mod.groovy:922](Libraries/ESPHome-API-Library-KK-mod.groovy#L922)). It is harmless and visible only with "Enable warning logging", but type 117 puts the complete release notes in the log as a list of bytes.

Proposal: skip both types silently.

## 2. AIR-1

### 2.1 `[ ]` Optional: new attributes from firmware 26.10.8.1

Not requested by a user, found while checking 1.1. The driver does not use some entities of this firmware ([Apollo AIR-1.groovy:125](Apollo%20AIR-1.groovy#L125)). `NowCast AQI` (US EPA air quality index) looks the most useful. Others are `Air Quality LED Source`, `Air Quality LED Brightness`, `Bluetooth Proxy` and `CO2 Auto Calibration`.

## 3. MTR-1

### 3.1 `[ ]` Low priority: graph of the radar targets

`Kulfsson` liked the graph with the detections on the Apollo page and was not sure that Hubitat can show something like that ([#5](https://community.hubitat.com/t/-/155982/5)). The MTR-1 driver reports the X and Y position of each target when "Target Reporting" is on ([Apollo MTR-1.groovy:143](Apollo%20MTR-1.groovy#L143)), but there is no graph. It would probably need a dashboard tile or an app, not a change in the driver.

## Already covered elsewhere (do not duplicate)

- PUMP-1: the posts were moved to thread [167030](https://community.hubitat.com/t/-/167030). That driver is by another author (`languy99`).
