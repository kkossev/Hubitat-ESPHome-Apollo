## Apollo Automation MTR-1 Driver for Hubitat Elevation (beta)

This driver connects your [Apollo Automation MTR-1](https://apolloautomation.com/products/mtr-1) sensor **directly to your HE hub** thanks to the great work done by Jonathan Bradshaw (@jonathanb) - the [ESPHome Hubitat Toolkit](https://github.com/bradsjm/hubitat-public/tree/main/ESPHome).

The driver can be installed using the community [Hubitat Package Manager](https://community.hubitat.com/t/release-hubitat-package-manager-hpm-hubitatcommunity/94471/1) app or manually as a Bundle archive from [GitHub](https://github.com/kkossev/Hubitat-ESPHome-Apollo).

- **🚫 No Home Assistant Needed**: Direct WiFi connection to your Hubitat hub
- **🚫 No YAML Files to Edit**: Simple IP address configuration - that's it!
- **🚫 No Cloud Dependencies**: Everything runs locally on your network
- **⚡ Easy Setup**: Install this driver package from HPM (Hubitat Package Manager), connect the device to your WiFi network, configure the IP address in the driver - done.
- **🔧 Zero Configuration**: Motion, target count and environmental sensors work out-of-the-box. Only the zones need to be set up on the device.
- **🏠 Native Hubitat Integration**: Full support for Hubitat automations, dashboards, and apps

⚠️ This is a **beta** version. It works with a real MTR-1, but the detection zones are not fully tested yet.


------

<details>
<summary><b>Technical Specifications</b> (click to expand)</summary>

- **Microcontroller**: ESP32-C3 with WiFi and Bluetooth
- **Power**: USB-C 5V (mains powered)
- **Radar Sensor**: LD2450 mmWave radar, tracks up to 3 targets at the same time
- **Detection Range**: Up to 6 meters
- **Target Data**: Position (X and Y), distance, speed, angle and direction of each target
- **Zone Detection**: 3 configurable rectangular zones
- **Environmental Sensors**: DPS310 air pressure and temperature sensor, LTR390 light/UV sensor
- **CO₂ Sensor**: Optional SCD40 module (CO₂, temperature and humidity)
- **Indicators**: RGB LED and buzzer (the buzzer is not supported by the driver yet)
- **Connectivity**: WiFi
- **Dimensions**: 49 x 32 x 15 mm
- **Mounting**: On a wall at chest height, or high on a wall or in a ceiling corner, tilted down

A small number of MTR-1 devices are made without the DPS310 sensor. They do not report `temperature` and `pressure`.

</details>


<details>
<summary><b>Use Cases</b> (click to expand)</summary>

The Apollo Automation MTR-1 is ideal for:

- **Room Automation**: Automate lights, HVAC, and devices based on room occupancy
- **People Counting**: Different actions for one, two or three people in the room
- **Zone-Based Control**: Control different areas, for example the desk, the sofa or the door, based on the number of targets in each zone
- **Direction Detection**: Know if a target is approaching or moving away from the sensor
- **Energy Saving**: Turn off devices when rooms are unoccupied
- **Smart Lighting**: Combine the presence and the measured light level
- **Air Quality**: Control the ventilation based on the CO₂ level (with the optional SCD40 module)

</details>


### Apollo Automation MTR-1

|               |                 |
|---------------|-----------------|
| [![MTR-1 Main Device](https://apolloautomation.com/cdn/shop/files/2025_MTR-1_W_E_adn_H.png?v=1763054477&width=960)](https://apolloautomation.com/products/mtr-1) | **Apollo MTR-1 Features:**<br/>• ESP32-based platform with WiFi and Bluetooth connectivity<br/>• Mains-powered operation (USB-C 5V)<br/>• LD2450 mmWave Radar: Up to 3 targets with position, distance and speed<br/>• 3-Zone Detection: Configurable zones with target count for each zone<br/>• DPS310 Pressure Sensor: Barometric pressure and temperature<br/>• LTR390 Light/UV Sensor: Illuminance and UV index measurement<br/>• Optional SCD40 module: CO₂, temperature and humidity<br/>• RGB LED indicator<br/>• Detection Range: Up to 6 meters |

-----

[Apollo Automation](https://apolloautomation.com/) is a local tech startup building advanced hardware and software in Lexington, KY. 

![Made for ESPHome](https://esphome.io/_images/made-for-esphome-black-on-white.svg)

✨Apollo Automation devices come **pre-flashed with ESPHome firmware** - just connect your MTR-1 to your WiFi network and add the device IP address in the Preferences tab of this driver. No additional software, bridges, or complex configurations required.

## Driver Description

The Apollo Automation MTR-1 driver provides motion detection, target counting and environmental monitoring. The driver displays only the essential attributes by default, keeping your device interface clean and focused. The data of each radar target and the diagnostic attributes can be enabled through the preferences when needed.

#### Main Attributes
- **`motion`**: Presence detected by the radar, moving or still ['active', 'inactive']
- **`targetCount`**: Number of all targets (0-3)
- **`zone1TargetCount`**: Number of targets in zone 1
- **`zone2TargetCount`**: Number of targets in zone 2
- **`zone3TargetCount`**: Number of targets in zone 3
- **`illuminance`**: Light level measurement from LTR390 sensor (lx)
- **`ultravioletIndex`**: UV index from LTR390 sensor
- **`temperature`**: Temperature reading from DPS310 sensor
- **`pressure`**: Barometric pressure from DPS310 sensor (hPa)
- **`carbonDioxide`**: CO₂ concentration (ppm) - only with the optional SCD40 module
- **`humidity`**: Relative humidity - only with the optional SCD40 module
- **`networkStatus`**: Connection status ['connecting', 'online', 'offline']
- **`rgbLight`**: RGB LED control ['on', 'off']

### Target Attributes
These attributes are reported only when **Target Reporting** is enabled in the preferences. Replace `N` with the number of the target: 1, 2 or 3.

| Attribute | Type | Description |
|-----------|------|-------------|
| `targetNX` | number | Position to the left (negative) or to the right (positive) of the sensor (mm) |
| `targetNY` | number | Position in front of the sensor (mm) |
| `targetNDistance` | number | Distance from the sensor (mm) |
| `targetNSpeed` | number | Speed (mm/s) |
| `targetNAngle` | number | Angle relative to the sensor (°) |
| `targetNResolution` | number | Distance resolution of the radar (mm) |
| `targetNDirection` | string | Direction: Stationary, Approaching, Moving away or NA |

### Advanced Attributes
These advanced attributes, disabled by default, provide additional insights for power users.

<details>
<summary><b>Diagnostic Attribute List</b> (click to expand)</summary>

| Attribute | Type | Description |
|-----------|------|-------------|
| `radarMovingTarget` | string | Moving target detected ['true', 'false'] |
| `radarStillTarget` | string | Still target detected ['true', 'false'] |
| `movingTargetCount` | number | Number of moving targets |
| `stillTargetCount` | number | Number of still targets |
| `zone1MovingTargetCount`, `zone2MovingTargetCount`, `zone3MovingTargetCount` | number | Number of moving targets in each zone |
| `zone1StillTargetCount`, `zone2StillTargetCount`, `zone3StillTargetCount` | number | Number of still targets in each zone |
| `zone1X1`, `zone1Y1`, `zone1X2`, `zone1Y2` | number | Zone 1 corners (mm) |
| `zone2X1`, `zone2Y1`, `zone2X2`, `zone2Y2` | number | Zone 2 corners (mm) |
| `zone3X1`, `zone3Y1`, `zone3X2`, `zone3Y2` | number | Zone 3 corners (mm) |
| `zoneType` | string | Zone type: Disabled, Detection or Filter |
| `presenceTimeout` | number | Time before the presence is cleared (s) |
| `multiTargetTracking` | enum | Multi target tracking ['on', 'off'] |
| `ld2450Bluetooth` | enum | Bluetooth of the radar module ['on', 'off'] |
| `ld2450Firmware` | string | Firmware version of the radar module |
| `scd40Temperature` | number | Temperature from the optional SCD40 module (°C/°F) |
| `dps310TemperatureOffset` | number | DPS310 temperature calibration offset |
| `dps310PressureOffset` | number | DPS310 pressure calibration offset (hPa) |
| `scd40TemperatureOffset` | number | SCD40 temperature calibration offset |
| `scd40HumidityOffset` | number | SCD40 humidity calibration offset (%) |
| `ltr390UpdateInterval` | number | Update interval of the light and UV sensor (s) |
| `espTemperature` | number | ESP32 chip temperature |
| `rssi` | number | WiFi signal strength (dBm) |
| `uptime` | string | Device uptime since last restart |
| `online` | enum | Device online status from ESPHome |
| `esphomeVersion` | string | ESPHome version |
| `apolloFirmwareVersion` | string | Apollo firmware version |

The `rtt` attribute (round-trip time in ms) is updated by the `ping` command and does not depend on the diagnostic reporting.

</details>

### Commands

- **`initialize()`** - Establishes connection to the device and starts monitoring. Automatically called when the preferences are saved, or manually from device commands.
- **`refresh()`** - Requests updated information from the device and reloads the list of its sensors.
- **`setRgbLight(value)`** - Control the RGB LED indicator. Parameters: `value` ['off', 'on']. Usage: `setRgbLight('on')` or `setRgbLight('off')`
- **`restart(value)`** - Restart the ESP32 device. Parameters: `value` ['restart']. Usage: `restart('restart')`
- **`espReboot(value)`** - Same as `restart`. Parameters: `value` ['reboot']. Usage: `espReboot('reboot')`
- **`ping(value)`** - Measure network round-trip time to device. Parameters: `value` ['ping']. Usage: `ping('ping')`. Updates `rtt` attribute with response time in milliseconds.

The factory reset and the SCD40 calibration are not available as driver commands on purpose. Use the web page of the device for them.

### Preferences

#### Basic Settings
- **`logEnable`** (false) - Enable debug logging for troubleshooting (turned off automatically after 30 minutes)
- **`txtEnable`** (true) - Enable descriptive text logging
- **`ipAddress`** (required) - Device IP address for ESPHome API connection

#### Reporting & Thresholds
- **`maxReportingInterval`** (1800) - Maximum time between sensor reports in seconds (60-14400, default: 30 minutes)
- **`temperatureChangeThreshold`** (0.3) - Minimum temperature change to report in degrees (0-2°)
- **`humidityChangeThreshold`** (1.0) - Minimum humidity change to report in percent (0-5%)
- **`pressureChangeThreshold`** (0.5) - Minimum pressure change to report in hPa (0-2)
- **`illuminanceChangeThreshold`** (10) - Minimum illuminance change to report in lx (1-100)
- **`co2ChangeThreshold`** (10) - Minimum CO₂ change to report in ppm (5-50)

#### Target Reporting
- **`targetReporting`** (false) - Enable reporting of the position, distance, speed, angle and direction of each radar target. It increases the hub load, so disable it if you do not use these attributes in automations.
- **`targetReportingInterval`** (5) - Minimum time between the reports of each target attribute in seconds (1-3600)
- **`targetChangeThreshold`** (100) - Minimum change of the target X, Y and distance to report in mm (0-5000)

The last two settings are visible only when `targetReporting` is enabled. Click "Save Preferences" to see them.

#### Advanced Options
- **`password`** (optional) - Device password if required
- **`diagnosticsReporting`** (false) - Enable reporting of diagnostic attributes
- **`logWarnEnable`** (false) - Enable warning and info logging

### Zone Setup

The zones are stored in the device. The driver shows them, but it can not change them:

1. Open the web page of the device: `http://` followed by the IP address of your MTR-1
2. Enter X1, Y1, X2 and Y2 of each zone in millimeters. X is negative to the left of the sensor and positive to the right (-4860 to 4860). Y is the distance in front of the sensor (0 to 7560). X1 must be smaller than X2, and Y1 smaller than Y2. The zones must not overlap
3. Select the **Zone Type**:
   - **Disabled** - the zones do not limit the radar
   - **Detection** - only targets inside the zones are detected. Without any zones the radar detects nobody!
   - **Filter** - targets inside the zones are ignored, for example a fan
4. Check the result in the `zone1TargetCount`, `zone2TargetCount` and `zone3TargetCount` attributes

Tip: enable **Target Reporting** for a while, stand in the corners of the area and use the `target1X` and `target1Y` values. The HLKRadarTool phone app can be used too, when the Bluetooth of the radar is on.

### Intelligent Reporting System

The driver features a threshold-based reporting system that prevents log spam while ensuring important changes are captured:

#### Threshold-Based Reporting
- **Immediate Reports**: Motion and target counts are reported as soon as they change
- **Smart Filtering**: Temperature, humidity, pressure, illuminance and CO₂ are reported only when the change reaches the configurable threshold
- **Maximum Interval**: If the change is smaller than the threshold, a new value is still reported every 30 minutes (configurable), marked with `[MaxReportingInterval]`
- **Target Limits**: Each target attribute is reported at most once in 5 seconds (configurable), except when the target disappears - then the driver reports 0 or NA immediately

#### Benefits
- **Reduced Hub Load**: The radar sends many messages per second. The disabled ones are skipped as early as possible
- **Reduced Log Spam**: The target attributes are logged only when debug logging is on
- **Important Changes Captured**: Significant sensor changes are always reported

### More info on this driver

<details>
<summary><b>Driver Features & Technical Details</b> (click to expand)</summary>

The driver uses an intelligent entity management system that:

- **Automatically discovers** all available ESPHome entities
- **Maps entities** to appropriate Hubitat attributes
- **Handles missing entities** gracefully (the SCD40 module is optional)
- **Provides diagnostic control** - technical attributes can be hidden from main device view
- **Cleans up** - the target and diagnostic attributes are removed when their reporting is disabled
- **Common Library Integration** - leverages the Apollo Common Library for shared functionality across all Apollo device drivers, ensuring consistent behavior and simplified maintenance

### Motion Detection

- **mmWave Radar**: LD2450 sensor for moving and still targets
- **Standard Compliance**: Uses Hubitat standard motion capability for seamless integration
- **Presence Timeout**: `motion` stays active for some time after the last target disappears. The time is the **Timeout** setting on the web page of the device (5 seconds by default)
- **No Sensitivity Setting**: The LD2450 radar does not have one. The place and the direction of the sensor matter most, then the zones
- **False Detections**: Moving objects such as fans and curtains can be detected as targets. Use a zone of type Filter for them

### Environmental Monitoring

- **Light Detection**: LTR390 sensor for illuminance and UV index, updated every 60 seconds by default
- **Barometric Pressure**: DPS310 sensor for pressure monitoring
- **Temperature**: DPS310 sensor, with automatic conversion to Fahrenheit based on hub settings
- **CO₂ and Humidity**: Only with the optional SCD40 module
- **Calibration**: The offsets are set on the web page of the device

### Network Monitoring

- **Connection Status**: Real-time online/offline status
- **Signal Strength**: WiFi RSSI monitoring (diagnostic attribute)
- **Round-Trip Time**: Measure network latency with ping command
- **Automatic Reconnection**: Built-in ESPHome API reconnection logic

### Known Limitations

- The buzzer is not supported yet
- The zones, the zone type, the timeout and the offsets can not be changed from Hubitat
- The LED can only be switched on and off, without color or brightness

</details>
