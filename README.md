# Hubitat-ESPHome-Apollo

**Apollo Automation ESPHome devices support for Hubitat Elevation hubs**

This driver package connects your [Apollo Automation](https://geni.us/apolloautomation) ESPHome devices **directly to your Hubitat Elevation hub** thanks to the great work done by Jonathan Bradshaw (@jonathanb) - the [ESPHome Hubitat Toolkit](https://github.com/bradsjm/hubitat-public/tree/main/ESPHome).

The drivers can be installed using the community [Hubitat Package Manager](https://community.hubitat.com/t/release-hubitat-package-manager-hpm-hubitatcommunity/94471/1) app or manually as a Bundle archive from [GitHub](https://github.com/kkossev/Hubitat-ESPHome-Apollo).

- **🚫 No Home Assistant Needed**: Direct WiFi connection to your Hubitat hub
- **🚫 No YAML Files to Edit**: Simple IP address configuration - that's it!
- **🚫 No Cloud Dependencies**: Everything runs locally on your network
- **⚡ Easy Setup**: Install this driver package from HPM, connect devices to your WiFi network, configure IP addresses - done.
- **🔧 Zero Configuration**: All device features work out-of-the-box
- **🏠 Native Hubitat Integration**: Full support for Hubitat automations, dashboards, and apps

## Supported Apollo Automation Devices

### Apollo Automation TEMP-1B

|               |                 |
|---------------|-----------------|
| [![TEMP-1B Main Device](https://apolloautomation.com/cdn/shop/files/TEMP-1B_Fridge.png?v=1742996496&width=960)](https://geni.us/apollo_temp1) | **Apollo TEMP-1(B) Features:**<br/>• ESP32-based platform with WiFi and Bluetooth connectivity<br/>• Battery-powered operation (CR123A or 16340 rechargeable battery)<br/>• Temperature Range: -40°C to +85°C (-40°F to +185°F)<br/>• Humidity Range: 0-100% RH with ±2% accuracy<br/>• Onboard AHT20-F temperature and humidity sensor<br/>• RGB LED indicator with customizable colors<br/>• Buzzer for temperature alerts<br/>• 3.5mm jack for external probes<br/>• Up to 6 months battery life with sleep mode |

### Apollo Automation PLT-1B

|               |                 |
|---------------|-----------------|
| [![PLT-1B Main Device](https://github.com/kkossev/Hubitat-ESPHome-Apollo/blob/main/Images/apollo-plt1-hero.png?raw=true)](https://geni.us/plt1-plant-sensor) | **Apollo PLT-1(B) Features:**<br/>• ESP32-based platform with WiFi and Bluetooth connectivity<br/>• Battery-powered operation (rechargeable 18650 battery)<br/>• Soil Moisture: Capacitive sensor with conformal coating<br/>• Temperature: AHT20-F air sensor + optional DS18B20 soil probe<br/>• Light Monitoring: LTR390 UV and ambient light sensor<br/>• RGB LED indicator with customizable colors<br/>• Temperature Range: -40°C to +85°C (-40°F to +185°F)<br/>• Humidity Range: 0-100% RH with ±2% accuracy<br/>• Up to 6 months battery life with sleep mode |

### Apollo Automation AIR-1

|               |                 |
|---------------|-----------------|
| [![AIR-1 Main Device](https://apolloautomation.com/cdn/shop/files/2025_AIR-1_W_E_and_H_12ee80a0-1778-4f86-8db3-e0033a328b44.png?v=1763054155&width=960)](https://geni.us/apollo-air-1) | **Apollo AIR-1 Features:**<br/>• ESP32-based platform with WiFi and Bluetooth connectivity<br/>• Mains-powered operation (USB-C 5V)<br/>• SEN55 sensor: PM1, PM2.5, PM4 and PM10, VOC and NOx index, temperature and humidity<br/>• SCD40 CO₂ sensor<br/>• DPS310 air pressure sensor<br/>• Optional gas sensor: CO, NH₃, C₂H₅OH, H₂, CH₄ and NO₂<br/>• RGB LED indicator |

### Apollo Automation MSR-2

|               |                 |
|---------------|-----------------|
| [![MSR-2 Main Device](https://apolloautomation.com/cdn/shop/files/2025_MSR-2_W_E_and_H.png?v=1763054411&width=960)](https://apolloautomation.com/products/msr-2) | **Apollo MSR-2 Features:**<br/>• ESP32-based platform with WiFi and Bluetooth connectivity<br/>• Mains-powered operation (USB-C 5V)<br/>• LD2410 mmWave radar: moving and still presence detection<br/>• 3 configurable detection zones<br/>• Optional distance reporting for moving and still targets<br/>• LTR390 light sensor<br/>• DPS310 air pressure and board temperature sensor<br/>• RGB LED indicator |

### Apollo Automation MTR-1 (beta)

|               |                 |
|---------------|-----------------|
| [![MTR-1 (beta) Main Device](https://apolloautomation.com/cdn/shop/files/2025_MTR-1_W_E_adn_H.png?v=1763054477&width=960)](https://apolloautomation.com/products/mtr-1) | **Apollo MTR-1 (beta) Features:**<br/>• ESP32-based platform with WiFi and Bluetooth connectivity<br/>• Mains-powered operation (USB-C 5V)<br/>• LD2450 mmWave radar: up to 3 targets with position, distance and speed<br/>• 3 configurable detection zones<br/>• LTR390 UV and ambient light sensor<br/>• DPS310 air pressure and temperature sensor<br/>• Optional SCD40 CO₂, temperature and humidity sensor |

### Apollo Automation R PRO-1 (beta)

|               |                 |
|---------------|-----------------|
| [![R PRO-1 (beta) Main Device](https://apolloautomation.com/cdn/shop/files/R_PRO-1_WWHA_EH_and_H.png?v=1771963575&width=960)](https://apolloautomation.com/products/r-pro-1) | **Apollo R PRO-1 (beta) Features:**<br/>• ESP32-based platform with WiFi and Bluetooth connectivity<br/>• Mains-powered operation (USB-C or PoE)<br/>• LD2450 mmWave radar: up to 3 targets with position, distance and speed<br/>• 3 configurable detection zones<br/>• Optional LD2412 mmWave radar for still presence detection<br/>• LTR390 UV and ambient light sensor<br/>• Optional SCD40 CO₂, temperature and humidity sensor<br/>• ⚠️ The driver is tested only with a simulator, not with a real device yet |

-----

[Apollo Automation](https://apolloautomation.com/) is a local tech startup building advanced hardware and software in Lexington, KY. 

![Made for ESPHome](https://esphome.io/_images/made-for-esphome-black-on-white.svg)

✨Apollo Automation devices come **pre-flashed with ESPHome firmware** - just connect your devices to your WiFi network and add the device IP addresses in the Preferences tab of each driver. No additional software, bridges, or complex configurations required.

## Supported Firmware

Devices with ESPHome 2026.7 or newer firmware are supported since package version **1.1.0** (tested with AIR-1 firmware 26.10.8.1). Older versions of this package do not recognize the sensors of these devices.

- Update this driver package **before** you update the firmware of your device.
- After a firmware update the driver reloads the sensors automatically.
- Check the driver preferences after a firmware update. The web installer can reset the settings of the device, for example the calibration offsets.

## Installation

### Via Hubitat Package Manager (Recommended)

1. Install [Hubitat Package Manager](https://community.hubitat.com/t/release-hubitat-package-manager-hpm-hubitatcommunity/94471/1) if not already installed
2. Open HPM and search for "ESPHome Apollo"
3. Install the package
4. The drivers will be automatically installed

### Manual Installation

1. Download the latest release from [GitHub](https://github.com/kkossev/Hubitat-ESPHome-Apollo/releases)
2. Import the bundle file in Hubitat's Bundle Manager
3. The drivers and apps will be installed automatically

The drivers in the `Examples-Drivers` folder are not part of the package. They need the original `espHomeApiHelper` library by Jonathan Bradshaw - install the latest version from [his repository](https://github.com/bradsjm/hubitat-public/blob/main/ESPHome/ESPHome-API-Library.groovy).

## Setup

1. **Connect your Apollo device to WiFi** using the Apollo Automation mobile app or web interface
2. **Find the device IP address** in your router's DHCP client list or Apollo app
3. **Create a new device** in Hubitat:
   - Go to Devices → Add Device → Virtual
   - Select the appropriate Apollo driver (TEMP-1B, PLT-1B, AIR-1, MSR-2, MTR-1 or R PRO-1)
   - Enter a device name and label
4. **Configure the device**:
   - Enter the device IP address in the Preferences
   - Adjust any other preferences as needed
   - Click "Save Preferences"
5. **Initialize the device**:
   - Click "Initialize" or "Refresh" in the device commands
   - The device should come online and start reporting data

## Features

- **Direct ESPHome API Connection**: No intermediate software required
- **Real-time Monitoring**: Instant updates when device values change
- **Battery Optimization**: Sleep mode support for extended battery life
- **Comprehensive Diagnostics**: Optional advanced attributes for troubleshooting
- **Calibration Support**: Temperature and humidity offset adjustments
- **Network Monitoring**: Connection status and signal strength tracking
- **RGB LED Control**: Visual device status indicators
- **Common Library Architecture**: Shared functionality across all Apollo drivers

## Documentation

- [TEMP-1B Driver Documentation](Apollo%20TEMP-1B.md)
- [PLT-1B Driver Documentation](Apollo%20PLT-1B.md)
- [AIR-1 Driver Documentation](Apollo%20AIR-1.md)
- [MSR-2 Driver Documentation](Apollo%20MSR-2.md)
- [MTR-1 Driver Documentation](Apollo%20MTR-1.md)
- [R PRO-1 Driver Documentation](Apollo%20R%20PRO-1.md)

## Support

- **Hubitat Community**: [ESPHome Apollo Thread](https://community.hubitat.com/)
- **GitHub Issues**: [Report bugs or request features](https://github.com/kkossev/Hubitat-ESPHome-Apollo/issues)
- **Apollo Automation**: [Official support](https://apolloautomation.com/pages/contact)

## Credits

- **ESPHome Hubitat Toolkit**: [Jonathan Bradshaw (@jonathanb)](https://github.com/bradsjm/hubitat-public/tree/main/ESPHome)
- **Apollo Automation**: [Hardware and ESPHome firmware](https://apolloautomation.com/)
