/**
 *  ESPHome Apollo R PRO-1 Driver for Hubitat Elevation
 *
 *  https://community.hubitat.com/
 *
 *  MIT License
 *  Copyright 2026 Krassimir Kossev
 *
 *  Permission is hereby granted, free of charge, to any person obtaining a copy
 *  of this software and associated documentation files (the "Software"), to deal
 *  in the Software without restriction, including without limitation the rights
 *  to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 *  copies of the Software, and to permit persons to whom the Software is
 *  furnished to do so, subject to the following conditions:
 *
 *  The above copyright notice and this permission notice shall be included in all
 *  copies or substantial portions of the Software.
 *
 *  THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 *  IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 *  FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 *  AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 *  LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 *  OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 *  SOFTWARE.
 *
 *  ver. 1.0.0  2026-12-26 kkossev  - first beta version based on the MTR-1 driver, using the common apollo library.
 *                                    Written from the Apollo firmware 26.3.2.1 configuration, not tested with a real R PRO-1 device yet!
 *
 *                         TODO: buzzer (play_buzzer action) - the API library does not send the action arguments yet
*/

import groovy.transform.Field
import java.util.concurrent.ConcurrentHashMap

@Field static final Boolean _DEBUG = false
@Field static final String DRIVER_VERSION =  '1.0.0'
@Field static final String DATE_TIME_STAMP = '12/26/2026 6:30 PM'

// The last reported values and times for each device. Not in the state, because the hub loads the whole state on every message
@Field static final Map rpro1LastReports = new ConcurrentHashMap<>()

metadata {
    definition(
        name: 'ESPHome Apollo R PRO-1',
        namespace: 'apollo',
        author: 'Krassimir Kossev',
        singleThreaded: true,
        importUrl: 'https://raw.githubusercontent.com/kkossev/Hubitat-ESPHome-Apollo/refs/heads/main/Apollo%20R%20PRO-1.groovy') {

        capability 'MotionSensor'                   // active when at least one of the two radars detects presence
        capability 'IlluminanceMeasurement'
        capability 'UltravioletIndex'
        capability 'TemperatureMeasurement'         // optional SCD40 module
        capability 'RelativeHumidityMeasurement'    // optional SCD40 module
        capability 'CarbonDioxideMeasurement'       // optional SCD40 module
        capability 'Sensor'
        capability 'Refresh'
        capability 'Initialize'

        // Radar presence
        attribute 'ld2450Presence', 'enum', ['active', 'inactive']
        attribute 'ld2412Presence', 'enum', ['active', 'inactive']      // optional LD2412 radar

        // Radar target counts (LD2450)
        attribute 'targetCount', 'number'               // All targets
        attribute 'zone1TargetCount', 'number'          // Zone 1: all targets
        attribute 'zone2TargetCount', 'number'          // Zone 2: all targets
        attribute 'zone3TargetCount', 'number'          // Zone 3: all targets

        // Radar targets (LD2450) - only when Target Reporting is enabled
        attribute 'target1X', 'number'                  // Target 1 X (mm)
        attribute 'target1Y', 'number'                  // Target 1 Y (mm)
        attribute 'target1Distance', 'number'           // Target 1 distance (mm)
        attribute 'target1Speed', 'number'              // Target 1 speed (mm/s)
        attribute 'target1Angle', 'number'              // Target 1 angle (°)
        attribute 'target1Resolution', 'number'         // Target 1 resolution (mm)
        attribute 'target1Direction', 'string'          // Target 1 direction
        attribute 'target2X', 'number'                  // Target 2 X (mm)
        attribute 'target2Y', 'number'                  // Target 2 Y (mm)
        attribute 'target2Distance', 'number'           // Target 2 distance (mm)
        attribute 'target2Speed', 'number'              // Target 2 speed (mm/s)
        attribute 'target2Angle', 'number'              // Target 2 angle (°)
        attribute 'target2Resolution', 'number'         // Target 2 resolution (mm)
        attribute 'target2Direction', 'string'          // Target 2 direction
        attribute 'target3X', 'number'                  // Target 3 X (mm)
        attribute 'target3Y', 'number'                  // Target 3 Y (mm)
        attribute 'target3Distance', 'number'           // Target 3 distance (mm)
        attribute 'target3Speed', 'number'              // Target 3 speed (mm/s)
        attribute 'target3Angle', 'number'              // Target 3 angle (°)
        attribute 'target3Resolution', 'number'         // Target 3 resolution (mm)
        attribute 'target3Direction', 'string'          // Target 3 direction

        // Radar distances (LD2412) - only when Distance Reporting is enabled
        attribute 'radarMovingDistance', 'number'       // Moving target distance (cm)
        attribute 'radarStillDistance', 'number'        // Still target distance (cm)
        attribute 'radarDetectionDistance', 'number'    // Detection distance (cm)

        // Diagnostic attributes
        attribute 'radarMovingTarget', 'string'         // true or false, as in MSR-2
        attribute 'radarStillTarget', 'string'          // true or false, as in MSR-2
        attribute 'movingTargetCount', 'number'
        attribute 'stillTargetCount', 'number'
        attribute 'zone1StillTargetCount', 'number'     // Zone 1: still targets
        attribute 'zone1MovingTargetCount', 'number'    // Zone 1: moving targets
        attribute 'zone2StillTargetCount', 'number'     // Zone 2: still targets
        attribute 'zone2MovingTargetCount', 'number'    // Zone 2: moving targets
        attribute 'zone3StillTargetCount', 'number'     // Zone 3: still targets
        attribute 'zone3MovingTargetCount', 'number'    // Zone 3: moving targets
        attribute 'zone1X1', 'number'                   // Zone 1 corner X1 (mm)
        attribute 'zone1Y1', 'number'                   // Zone 1 corner Y1 (mm)
        attribute 'zone1X2', 'number'                   // Zone 1 corner X2 (mm)
        attribute 'zone1Y2', 'number'                   // Zone 1 corner Y2 (mm)
        attribute 'zone2X1', 'number'                   // Zone 2 corner X1 (mm)
        attribute 'zone2Y1', 'number'                   // Zone 2 corner Y1 (mm)
        attribute 'zone2X2', 'number'                   // Zone 2 corner X2 (mm)
        attribute 'zone2Y2', 'number'                   // Zone 2 corner Y2 (mm)
        attribute 'zone3X1', 'number'                   // Zone 3 corner X1 (mm)
        attribute 'zone3Y1', 'number'                   // Zone 3 corner Y1 (mm)
        attribute 'zone3X2', 'number'                   // Zone 3 corner X2 (mm)
        attribute 'zone3Y2', 'number'                   // Zone 3 corner Y2 (mm)
        attribute 'zoneType', 'string'
        attribute 'presenceTimeout', 'number'
        attribute 'multiTargetTracking', 'enum', ['on', 'off']
        attribute 'ld2450Bluetooth', 'enum', ['on', 'off']
        attribute 'ld2450Firmware', 'string'
        attribute 'ld2412MovingTarget', 'string'        // true or false
        attribute 'ld2412StillTarget', 'string'         // true or false
        attribute 'ld2412Timeout', 'number'
        attribute 'ld2412Bluetooth', 'enum', ['on', 'off']
        attribute 'ld2412EngineeringMode', 'enum', ['on', 'off']
        attribute 'ld2412Firmware', 'string'
        attribute 'scd40TemperatureOffset', 'number'
        attribute 'scd40HumidityOffset', 'number'
        attribute 'esphomeVersion', 'string'
        attribute 'apolloFirmwareVersion', 'string'

        command 'restart', [[name:'Restart device', type: 'ENUM', constraints: ['restart']]]
    }

    preferences {
        input name: 'logEnable', type: 'bool', title: 'Enable Debug Logging', required: false, defaultValue: false    // if enabled the library will log debug details
        input name: 'txtEnable', type: 'bool', title: 'Enable descriptionText logging', required: false, defaultValue: true
        input name: 'ipAddress', type: 'text', title: 'Device IP Address', required: true    // required setting for API library

        input name: 'maxReportingInterval', type: 'number', title: 'Maximum Reporting Interval (seconds)', required: false, defaultValue: 1800, range: '60..14400', description: 'Maximum time between the temperature, humidity, illuminance and CO₂ reports, even if thresholds are not met (default: 1800 seconds)'
        input name: 'temperatureChangeThreshold', type: 'decimal', title: 'Temperature Change Threshold (°)', required: false, defaultValue: 0.3, range: '0..2', description: 'Minimum temperature change to report (default: 0.3°)'
        input name: 'humidityChangeThreshold', type: 'decimal', title: 'Humidity Change Threshold (%)', required: false, defaultValue: 1.0, range: '0..5', description: 'Minimum humidity change to report (default: 1.0%)'
        input name: 'illuminanceChangeThreshold', type: 'number', title: 'Illuminance Change Threshold (lx)', required: false, defaultValue: 10, range: '1..100', description: 'Minimum illuminance change to report (default: 10 lx)'
        input name: 'co2ChangeThreshold', type: 'number', title: 'CO₂ Change Threshold (ppm)', required: false, defaultValue: 10, range: '5..50', description: 'Minimum CO₂ change to report (default: 10 ppm)'

        input name: 'targetReporting', type: 'bool', title: 'Target Reporting', required: false, defaultValue: false, description: 'Enable reporting of the position, speed, angle, distance and direction of each radar target (increases the hub load, disable if not used in automations)'
        input name: 'distanceReporting', type: 'bool', title: 'Distance Reporting', required: false, defaultValue: false, description: 'Enable reporting of the LD2412 radar distances (increases the hub load, disable if not used in automations)'
        if (targetReporting == true || distanceReporting == true) {
            input name: 'targetReportingInterval', type: 'number', title: 'Target and Distance Reporting Interval (seconds)', required: false, defaultValue: 5, range: '1..3600', description: 'Minimum time between the reports of each target and distance attribute (default: 5 seconds)'
        }
        if (targetReporting == true) {
            input name: 'targetChangeThreshold', type: 'number', title: 'Target Change Threshold (mm)', required: false, defaultValue: 100, range: '0..5000', description: 'Minimum change of the target X, Y and distance to report (default: 100 mm)'
        }
        if (distanceReporting == true) {
            input name: 'distanceChangeThreshold', type: 'number', title: 'Distance Change Threshold (cm)', required: false, defaultValue: 10, range: '1..50', description: 'Minimum LD2412 distance change to report (default: 10 cm)'
        }

        input name: 'advancedOptions', type: 'bool', title: '<b>Advanced Options</b>', description: 'Flip to see or hide the advanced options', defaultValue: false

        if (advancedOptions == true) {
            input name: 'password', type: 'text', title: 'Device Password <i>(if required)</i>', required: false
            input name: 'diagnosticsReporting', type: 'bool', title: 'Enable Diagnostic Attributes', required: false, defaultValue: false, description: 'Enable reporting of technical diagnostic attributes (advanced users only)'
            input name: 'logWarnEnable', type: 'bool', title: 'Enable warning logging', required: false, defaultValue: false, description: '<i>Enables API Library warnings and info logging.</i>'
        }
    }
}

// The entities that are not in this map are not used and are not stored in the state: the LD2412 gates, energies and other settings,
// factory reset, calibration and firmware update buttons, baud rates, MAC and IP addresses. Press Refresh after a new entity is added here
@Field static final Map<String, Map<String, Object>> ALL_ENTITIES = [
    // Primary sensors (always enabled)
    'ld2450_presence':                          [attr: 'ld2450Presence',          isDiag: false, type: 'presence',    description: 'LD2450 presence'],
    'ld2412_presence':                          [attr: 'ld2412Presence',          isDiag: false, type: 'presence',    description: 'LD2412 presence'],
    'ld2450_presence_target_count':             [attr: 'targetCount',             isDiag: false, type: 'count',       description: 'Target count'],
    'ld2450_zone-1_all_target_count':           [attr: 'zone1TargetCount',        isDiag: false, type: 'count',       description: 'Zone 1 target count'],
    'ld2450_zone-2_all_target_count':           [attr: 'zone2TargetCount',        isDiag: false, type: 'count',       description: 'Zone 2 target count'],
    'ld2450_zone-3_all_target_count':           [attr: 'zone3TargetCount',        isDiag: false, type: 'count',       description: 'Zone 3 target count'],
    'ltr390_light':                             [attr: 'illuminance',             isDiag: false, type: 'sensor',      description: 'LTR390 illuminance sensor', thresholdPref: 'illuminanceChangeThreshold', unit: 'lx'],
    'ltr390_uv_index':                          [attr: 'ultravioletIndex',        isDiag: false, type: 'sensor',      description: 'LTR390 UV index sensor', decimals: 1],

    // Optional SCD40 module
    'scd40_temperature':                        [attr: 'temperature',             isDiag: false, type: 'temperature', description: 'SCD40 temperature sensor', thresholdPref: 'temperatureChangeThreshold'],
    'scd40_humidity':                           [attr: 'humidity',                isDiag: false, type: 'humidity',    description: 'SCD40 humidity sensor', thresholdPref: 'humidityChangeThreshold'],
    'co2':                                      [attr: 'carbonDioxide',           isDiag: false, type: 'sensor',      description: 'Carbon Dioxide (CO₂) sensor (SCD40)', thresholdPref: 'co2ChangeThreshold', unit: 'ppm'],

    // Controls
    'rgb_light':                                [attr: 'rgbLight',                isDiag: false, type: 'light',       description: 'RGB status light control'],

    // LD2450 radar targets - ignored when targetReporting is disabled
    'ld2450_target-1_x':                        [attr: 'target1X',                isDiag: false, type: 'target',      description: 'Target 1 X', unit: 'mm', minChange: true],
    'ld2450_target-1_y':                        [attr: 'target1Y',                isDiag: false, type: 'target',      description: 'Target 1 Y', unit: 'mm', minChange: true],
    'ld2450_target-1_distance':                 [attr: 'target1Distance',         isDiag: false, type: 'target',      description: 'Target 1 distance', unit: 'mm', minChange: true],
    'ld2450_target-1_speed':                    [attr: 'target1Speed',            isDiag: false, type: 'target',      description: 'Target 1 speed', unit: 'mm/s'],
    'ld2450_target-1_angle':                    [attr: 'target1Angle',            isDiag: false, type: 'target',      description: 'Target 1 angle', unit: '°'],
    'ld2450_target-1_resolution':               [attr: 'target1Resolution',       isDiag: false, type: 'target',      description: 'Target 1 resolution', unit: 'mm'],
    'ld2450_target-1_direction':                [attr: 'target1Direction',        isDiag: false, type: 'target',      description: 'Target 1 direction'],
    'ld2450_target-2_x':                        [attr: 'target2X',                isDiag: false, type: 'target',      description: 'Target 2 X', unit: 'mm', minChange: true],
    'ld2450_target-2_y':                        [attr: 'target2Y',                isDiag: false, type: 'target',      description: 'Target 2 Y', unit: 'mm', minChange: true],
    'ld2450_target-2_distance':                 [attr: 'target2Distance',         isDiag: false, type: 'target',      description: 'Target 2 distance', unit: 'mm', minChange: true],
    'ld2450_target-2_speed':                    [attr: 'target2Speed',            isDiag: false, type: 'target',      description: 'Target 2 speed', unit: 'mm/s'],
    'ld2450_target-2_angle':                    [attr: 'target2Angle',            isDiag: false, type: 'target',      description: 'Target 2 angle', unit: '°'],
    'ld2450_target-2_resolution':               [attr: 'target2Resolution',       isDiag: false, type: 'target',      description: 'Target 2 resolution', unit: 'mm'],
    'ld2450_target-2_direction':                [attr: 'target2Direction',        isDiag: false, type: 'target',      description: 'Target 2 direction'],
    'ld2450_target-3_x':                        [attr: 'target3X',                isDiag: false, type: 'target',      description: 'Target 3 X', unit: 'mm', minChange: true],
    'ld2450_target-3_y':                        [attr: 'target3Y',                isDiag: false, type: 'target',      description: 'Target 3 Y', unit: 'mm', minChange: true],
    'ld2450_target-3_distance':                 [attr: 'target3Distance',         isDiag: false, type: 'target',      description: 'Target 3 distance', unit: 'mm', minChange: true],
    'ld2450_target-3_speed':                    [attr: 'target3Speed',            isDiag: false, type: 'target',      description: 'Target 3 speed', unit: 'mm/s'],
    'ld2450_target-3_angle':                    [attr: 'target3Angle',            isDiag: false, type: 'target',      description: 'Target 3 angle', unit: '°'],
    'ld2450_target-3_resolution':               [attr: 'target3Resolution',       isDiag: false, type: 'target',      description: 'Target 3 resolution', unit: 'mm'],
    'ld2450_target-3_direction':                [attr: 'target3Direction',        isDiag: false, type: 'target',      description: 'Target 3 direction'],

    // LD2412 radar distances - ignored when distanceReporting is disabled
    'ld2412_moving_distance':                   [attr: 'radarMovingDistance',     isDiag: false, type: 'distance',    description: 'Radar moving target distance', unit: 'cm', minChange: true],
    'ld2412_still_distance':                    [attr: 'radarStillDistance',      isDiag: false, type: 'distance',    description: 'Radar still target distance', unit: 'cm', minChange: true],
    'ld2412_detection_distance':                [attr: 'radarDetectionDistance',  isDiag: false, type: 'distance',    description: 'Radar detection distance', unit: 'cm', minChange: true],

    // LD2450 radar diagnostic and configuration entities
    'ld2450_moving_target':                     [attr: 'radarMovingTarget',       isDiag: true,  type: 'text',        description: 'Radar moving target'],
    'ld2450_still_target':                      [attr: 'radarStillTarget',        isDiag: true,  type: 'text',        description: 'Radar still target'],
    'ld2450_moving_target_count':               [attr: 'movingTargetCount',       isDiag: true,  type: 'count',       description: 'Moving target count'],
    'ld2450_still_target_count':                [attr: 'stillTargetCount',        isDiag: true,  type: 'count',       description: 'Still target count'],
    'ld2450_zone-1_still_target_count':         [attr: 'zone1StillTargetCount',   isDiag: true,  type: 'count',       description: 'Zone 1 still target count'],
    'ld2450_zone-1_moving_target_count':        [attr: 'zone1MovingTargetCount',  isDiag: true,  type: 'count',       description: 'Zone 1 moving target count'],
    'ld2450_zone-2_still_target_count':         [attr: 'zone2StillTargetCount',   isDiag: true,  type: 'count',       description: 'Zone 2 still target count'],
    'ld2450_zone-2_moving_target_count':        [attr: 'zone2MovingTargetCount',  isDiag: true,  type: 'count',       description: 'Zone 2 moving target count'],
    'ld2450_zone-3_still_target_count':         [attr: 'zone3StillTargetCount',   isDiag: true,  type: 'count',       description: 'Zone 3 still target count'],
    'ld2450_zone-3_moving_target_count':        [attr: 'zone3MovingTargetCount',  isDiag: true,  type: 'count',       description: 'Zone 3 moving target count'],
    'ld2450_zone-1_x1':                         [attr: 'zone1X1',                 isDiag: true,  type: 'config',      description: 'Zone 1 X1', unit: 'mm'],
    'ld2450_zone-1_y1':                         [attr: 'zone1Y1',                 isDiag: true,  type: 'config',      description: 'Zone 1 Y1', unit: 'mm'],
    'ld2450_zone-1_x2':                         [attr: 'zone1X2',                 isDiag: true,  type: 'config',      description: 'Zone 1 X2', unit: 'mm'],
    'ld2450_zone-1_y2':                         [attr: 'zone1Y2',                 isDiag: true,  type: 'config',      description: 'Zone 1 Y2', unit: 'mm'],
    'ld2450_zone-2_x1':                         [attr: 'zone2X1',                 isDiag: true,  type: 'config',      description: 'Zone 2 X1', unit: 'mm'],
    'ld2450_zone-2_y1':                         [attr: 'zone2Y1',                 isDiag: true,  type: 'config',      description: 'Zone 2 Y1', unit: 'mm'],
    'ld2450_zone-2_x2':                         [attr: 'zone2X2',                 isDiag: true,  type: 'config',      description: 'Zone 2 X2', unit: 'mm'],
    'ld2450_zone-2_y2':                         [attr: 'zone2Y2',                 isDiag: true,  type: 'config',      description: 'Zone 2 Y2', unit: 'mm'],
    'ld2450_zone-3_x1':                         [attr: 'zone3X1',                 isDiag: true,  type: 'config',      description: 'Zone 3 X1', unit: 'mm'],
    'ld2450_zone-3_y1':                         [attr: 'zone3Y1',                 isDiag: true,  type: 'config',      description: 'Zone 3 Y1', unit: 'mm'],
    'ld2450_zone-3_x2':                         [attr: 'zone3X2',                 isDiag: true,  type: 'config',      description: 'Zone 3 X2', unit: 'mm'],
    'ld2450_zone-3_y2':                         [attr: 'zone3Y2',                 isDiag: true,  type: 'config',      description: 'Zone 3 Y2', unit: 'mm'],
    'ld2450_zone_type':                         [attr: 'zoneType',                isDiag: true,  type: 'text',        description: 'Zone type'],
    'ld2450_timeout':                           [attr: 'presenceTimeout',         isDiag: true,  type: 'config',      description: 'LD2450 presence timeout', unit: 's'],
    'ld2450_multi_target_tracking':             [attr: 'multiTargetTracking',     isDiag: true,  type: 'switch',      description: 'Multi target tracking'],
    'ld2450_bluetooth':                         [attr: 'ld2450Bluetooth',         isDiag: true,  type: 'switch',      description: 'LD2450 Bluetooth'],
    'ld2450_firmware':                          [attr: 'ld2450Firmware',          isDiag: true,  type: 'text',        description: 'LD2450 firmware version'],

    // LD2412 radar diagnostic and configuration entities
    'ld2412_moving_target':                     [attr: 'ld2412MovingTarget',      isDiag: true,  type: 'text',        description: 'LD2412 moving target'],
    'ld2412_still_target':                      [attr: 'ld2412StillTarget',       isDiag: true,  type: 'text',        description: 'LD2412 still target'],
    'ld2412_timeout':                           [attr: 'ld2412Timeout',           isDiag: true,  type: 'config',      description: 'LD2412 presence timeout', unit: 's'],
    'ld2412_bluetooth':                         [attr: 'ld2412Bluetooth',         isDiag: true,  type: 'switch',      description: 'LD2412 Bluetooth'],
    'ld2412_engineering_mode':                  [attr: 'ld2412EngineeringMode',   isDiag: true,  type: 'switch',      description: 'LD2412 engineering mode'],
    'ld2412_firmware':                          [attr: 'ld2412Firmware',          isDiag: true,  type: 'text',        description: 'LD2412 firmware version'],

    // Other diagnostic and configuration entities
    'scd40_temperature_offset':                 [attr: 'scd40TemperatureOffset',  isDiag: true,  type: 'offset',      description: 'SCD40 temperature offset', unit: '°C', decimals: 1],
    'scd40_humidity_offset':                    [attr: 'scd40HumidityOffset',     isDiag: true,  type: 'offset',      description: 'SCD40 humidity offset', unit: '%', decimals: 1],
    'esp_temperature':                          [attr: 'espTemperature',          isDiag: true,  type: 'temperature', description: 'ESP32 chip internal temperature', thresholdPref: 'temperatureChangeThreshold', decimals: 1],
    'uptime':                                   [attr: 'uptime',                  isDiag: true,  type: 'uptime',      description: 'Device uptime since last restart'],
    'online':                                   [attr: 'online',                  isDiag: true,  type: 'text',        description: 'Device online status'],
    'esphome_version':                          [attr: 'esphomeVersion',          isDiag: true,  type: 'text',        description: 'ESPHome version'],
    'apollo_firmware_version':                  [attr: 'apolloFirmwareVersion',   isDiag: true,  type: 'text',        description: 'Apollo firmware version'],
]

// Lifecycle methods

public void updated() {
    checkDriverVersion(DRIVER_VERSION, DATE_TIME_STAMP, _DEBUG)
    log.info "${device} driver configuration updated"
    espIgnoreKeys.remove(device.id)     // the reporting preferences may have changed
    rpro1LastReports.remove(device.id)
    if (!state.entities) { state.requireRefresh = true }

    // Delete the attributes that are not reported with the current preferences
    ALL_ENTITIES.each { entityId, entityInfo ->
        if (!isReported(entityId)) { device.deleteCurrentState(entityInfo.attr as String) }
    }

    initialize()
}

// the parse method is invoked by the API library when messages are received
void parse(final Map message) {
    if (logEnable && message.type != 'state') { log.debug "parseRPRO: ${message}" }

    switch (message.type) {
        case 'device':
            // Device information - also handle ping response
            handlePingResponse()
            break

        case 'entity':
            parseKeys(message)
            break

        case 'state':
            parseState(message)
    }
}

/**
 * parseKeys - Process entity registration from ESPHome
 */
void parseKeys(final Map message) {
    if (state.entities == null) { state.entities = [:] }

    // Convert key to Long for consistency
    Long key = message.key as Long

    // Check if the message contains the required keys
    if (message.objectId && message.key) {
        // Store specific entity keys for easy access
        storeSpecificEntityKeys(message, key)

        if (!ALL_ENTITIES.containsKey(message.objectId)) { return }     // keeps the state small

        // Store the entity using string representation of key for consistent map access
        state.entities["$key"] = compactEntity(message)
        espIgnoreKeys.remove(device.id)
        rpro1LastReports.remove(device.id)

        if (logEnable) {
            log.debug "entity registered: ${message.objectId} (key=${key}, platform=${message.platform})"
        }
    } else {
        if (logEnable) {
            log.warn "Message does not contain required keys: ${message}"
        }
    }
}

/**
 * parseState - Process state updates from ESPHome
 */
void parseState(final Map message) {
    if (message.key == null) { return }

    if (!espIgnoreKeys.containsKey(device.id)) { ignoreUnusedKeys() }

    final Long key = message.key as Long
    Map entity = state.entities?.get(key.toString())
    if (entity == null) {
        // not used by the driver, the API library will skip the next messages if it is a sensor
        ((Map) espIgnoreKeys.get(device.id))[key] = true
        return
    }

    String objectId = entity.objectId
    if (!isReported(objectId)) { return }

    if (logEnable) {
        log.debug "parseState: key=${key}, objectId=${objectId}, state=${message.state}, hasState=${message.hasState}"
    }

    // hasState is false when the sensor has no value, for example when the SCD40 or LD2412 module is not installed. Lights and switches do not have it
    if (message.hasState == false || isNullOrEmpty(message.state)) {
        Map entityInfo = getEntityInfo(ALL_ENTITIES, objectId)
        if (entityInfo.type == 'presence') {
            getLastReports()[entityInfo.attr] = [value: 'unknown', time: now()]
            updateMotion()
        }
        return
    }

    // Route to appropriate handler
    handleEntityState(message, entity, objectId)
}

/**
 * Check if the entity is used by the driver and its reporting is enabled in the preferences
 */
private boolean isReported(String objectId) {
    Map entityInfo = getEntityInfo(ALL_ENTITIES, objectId)
    if (entityInfo == null) { return false }
    if (entityInfo.type == 'target') { return settings.targetReporting == true }
    if (entityInfo.type == 'distance') { return settings.distanceReporting == true }
    return shouldReportDiagnostic(ALL_ENTITIES, objectId, settings.diagnosticsReporting)
}

/**
 * Tell the API library which sensors are not reported, so that their state messages are skipped
 * The library can not skip the other platforms (target direction), they are dropped in parseState()
 */
private void ignoreUnusedKeys() {
    Map ignored = [:]
    state.entities?.each { key, entity ->
        if (entity.platform == 'sensor' && !isReported(entity.objectId)) { ignored[key as Long] = true }
    }
    espIgnoreKeys.put(device.id, ignored)
}

// Driver-specific entity key storage
void storeSpecificEntityKeys(Map message, Long key) {
    if (message.objectId == 'rgb_light') {
        state.rgbLightKey = key
    }
    if (message.objectId == 'esp_reboot') {
        state.espRebootKey = key
    }
}

// Driver-specific entity state handler
void handleEntityState(Map message, Map entity, String objectId) {
    // Handle special cases that need the common library handlers
    switch (objectId) {
        case 'rgb_light':
            handleRgbLightState(message)
            return
        case 'scd40_temperature':       // the other temperatures must not change the main temperature attribute
            handleTemperatureState(message, entity, ALL_ENTITIES)
            return
        case 'scd40_humidity':
            handleHumidityState(message, entity, ALL_ENTITIES)
            return
    }

    Map entityInfo = getEntityInfo(ALL_ENTITIES, objectId)
    switch (entityInfo.type) {
        case 'presence':
            sendChangedEvent(entityInfo, message.state ? 'active' : 'inactive')
            updateMotion()
            break
        case 'switch':
            sendChangedEvent(entityInfo, message.state ? 'on' : 'off')
            break
        case 'text':
            sendChangedEvent(entityInfo, message.state.toString())
            break
        case 'uptime':
            sendChangedEvent(entityInfo, formatUptime(message.state as Long))
            break
        case 'target':
        case 'distance':
            handleRadarState(message, entity, entityInfo)
            break
        default:
            handleNumericState(message, entity, objectId, entityInfo)
            break
    }
}

/**
 * Motion is active when at least one of the two radars detects presence
 * It becomes inactive only after both radars have reported, because after a connect their states come one after the other
 */
private void updateMotion() {
    List radars = state.entities.values().findAll { ALL_ENTITIES[it.objectId]?.type == 'presence' }
    List values = radars.collect { getLastReports()[ALL_ENTITIES[it.objectId].attr]?.value }
    Map motionInfo = [attr: 'motion', description: 'Motion']
    if (values.contains('active')) {
        sendChangedEvent(motionInfo, 'active')
    } else if (values.contains('inactive') && !values.contains(null)) {
        sendChangedEvent(motionInfo, 'inactive')
    }
}

/**
 * Common handler for the numeric entities, except the radar targets and distances
 * @param message state message from ESPHome
 * @param entity entity information from state.entities
 * @param objectId the object ID of the entity
 * @param entityInfo entity information from ALL_ENTITIES
 */
private void handleNumericState(Map message, Map entity, String objectId, Map entityInfo) {
    Float value = message.state as Float
    String unit = entity.unitOfMeasurement ?: entityInfo.unit ?: ''
    if (entityInfo.type == 'temperature') {
        value = convertTemperature(value) as Float
        unit = getTemperatureUnit()
    } else if (entityInfo.type == 'offset' && unit == '°C' && location.temperatureScale == 'F') {
        value = (value * 9 / 5) as Float
        unit = '°F'
    }
    String formattedValue = String.format('%.' + (entityInfo.decimals ?: 0) + 'f', value)

    if (!entityInfo.thresholdPref) {
        sendChangedEvent(entityInfo, formattedValue, unit)
        return
    }

    Map reportResult = shouldReportValue(objectId, entityInfo.attr as String, value)
    if (!reportResult.shouldReport) { return }
    boolean forceStateChange = reportResult.reason == 'max_interval'
    String descriptionText = "${entityInfo.description} is ${formattedValue} ${unit}${forceStateChange ? ' [MaxReportingInterval]' : ''}"
    Map eventData = [name: entityInfo.attr, value: formattedValue, unit: unit, descriptionText: descriptionText]
    if (forceStateChange) { eventData.isStateChange = true }
    sendEvent(eventData)
    if (txtEnable) { log.info descriptionText }
}

/**
 * Handle the radar target and distance entities: at most one event per attribute in targetReportingInterval seconds, and only for changed values
 * 0 and NA are reported immediately
 * The number of these messages is high, so they are logged only when debug logging is on
 * @param message state message from ESPHome
 * @param entity entity information from state.entities
 * @param entityInfo entity information from ALL_ENTITIES
 */
private void handleRadarState(Map message, Map entity, Map entityInfo) {
    String attributeName = entityInfo.attr
    String value = entity.platform == 'text' ? message.state : Math.round(message.state as Float).toString()
    Long currentTime = now()
    Map last = getLastReports()[attributeName]
    if (last != null) {
        if (value == last.value) { return }
        if (value != '0' && value != 'NA') {      // the last value when the target disappears, the device will not send it again
            if (currentTime - last.time < (settings.targetReportingInterval ?: 5) * 1000L) { return }
            int threshold = (settings.targetChangeThreshold != null ? settings.targetChangeThreshold : 100) as int
            if (entityInfo.type == 'distance') { threshold = (settings.distanceChangeThreshold ?: 10) as int }
            if (entityInfo.minChange && Math.abs((value as int) - (last.value as int)) < threshold) { return }
        }
    }
    getLastReports()[attributeName] = [value: value, time: currentTime]

    Map eventData = [name: attributeName, value: value, descriptionText: "${entityInfo.description} is ${value} ${entityInfo.unit ?: ''}".trim()]
    if (entityInfo.unit) { eventData.unit = entityInfo.unit }
    sendEvent(eventData)
    if (logEnable) { log.debug eventData.descriptionText }
}

/**
 * Send an event and log it only when the value is different from the last reported value
 * @param entityInfo entity information from ALL_ENTITIES
 * @param value the new value
 * @param unit the unit (optional)
 */
private void sendChangedEvent(Map entityInfo, String value, String unit = '') {
    String attributeName = entityInfo.attr
    if (getLastReports()[attributeName]?.value == value) { return }
    getLastReports()[attributeName] = [value: value, time: now()]

    Map eventData = [name: attributeName, value: value, descriptionText: "${entityInfo.description} is ${value} ${unit}".trim()]
    if (unit) { eventData.unit = unit }
    sendEvent(eventData)
    if (txtEnable) { log.info eventData.descriptionText }
}

private static String formatUptime(Long uptime) {
    return "${uptime.intdiv(86400)}d ${(uptime % 86400).intdiv(3600)}h ${(uptime % 3600).intdiv(60)}m ${uptime % 60}s"
}

// ========================================
// Commands
// ========================================

/**
 * Restart the ESPHome device - same as espReboot
 */
void restart(String value = 'restart') {
    espReboot('reboot')
}

// ========================================
// Threshold Management
// ========================================

private Map getLastReports() {
    return rpro1LastReports.computeIfAbsent(device.id) { k -> new ConcurrentHashMap() }
}

/**
 * Threshold checking for the sensors that have a thresholdPref in ALL_ENTITIES. Called by the common library handlers, too
 * @param objectId The ESPHome object ID to get threshold info for
 * @param attributeName The Hubitat attribute name
 * @param newValue The new sensor value
 * @return Map with 'shouldReport' boolean and 'reason' string
 */
private Map shouldReportValue(String objectId, String attributeName, def newValue) {
    Float value = newValue as Float
    Long currentTime = now()
    Map last = getLastReports()[attributeName]
    String reason = null

    if (last == null) {
        reason = 'first_value'
    } else {
        Float change = Math.abs(value - (last.value as Float))
        Float threshold = (settings[ALL_ENTITIES[objectId].thresholdPref] ?: 0) as Float
        if (change > 0 && change >= threshold) {
            reason = 'threshold'
        } else if (currentTime - last.time >= (settings.maxReportingInterval ?: 1800) * 1000L) {
            reason = 'max_interval'
        }
    }

    if (reason != null) { getLastReports()[attributeName] = [value: value, time: currentTime] }
    return [shouldReport: reason != null, reason: reason]
}

// Put this line at the end of the driver to include the ESPHome API library helper

#include esphome.espHomeApiHelperKKmod
#include apollo.espHomeApolloLibraryCommon
