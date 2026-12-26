/**
 *  ESPHome Apollo MTR-1 Driver for Hubitat Elevation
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
 *  ver. 1.0.0  2026-12-26 kkossev  - first beta version based on the AIR-1 and MSR-2 drivers, using the common apollo library.
 *
 *                         TODO: buzzer (play_buzzer action) - the API library does not send the action arguments yet
*/

import groovy.transform.Field
import java.util.concurrent.ConcurrentHashMap

@Field static final Boolean _DEBUG = false
@Field static final String DRIVER_VERSION =  '1.0.0'
@Field static final String DATE_TIME_STAMP = '12/26/2026 6:30 PM'

// The last reported values and times for each device. Not in the state, because the hub loads the whole state on every message
@Field static final Map mtr1LastReports = new ConcurrentHashMap<>()

metadata {
    definition(
        name: 'ESPHome Apollo MTR-1',
        namespace: 'apollo',
        author: 'Krassimir Kossev',
        singleThreaded: true,
        importUrl: 'https://raw.githubusercontent.com/kkossev/Hubitat-ESPHome-Apollo/refs/heads/main/Apollo%20MTR-1.groovy') {

        capability 'MotionSensor'
        capability 'IlluminanceMeasurement'
        capability 'UltravioletIndex'
        capability 'TemperatureMeasurement'
        capability 'PressureMeasurement'
        capability 'CarbonDioxideMeasurement'       // optional SCD40 module
        capability 'RelativeHumidityMeasurement'    // optional SCD40 module
        capability 'Sensor'
        capability 'Refresh'
        capability 'SignalStrength'
        capability 'Initialize'

        // Radar target counts
        attribute 'targetCount', 'number'               // All targets
        attribute 'zone1TargetCount', 'number'          // Zone 1: all targets
        attribute 'zone2TargetCount', 'number'          // Zone 2: all targets
        attribute 'zone3TargetCount', 'number'          // Zone 3: all targets

        // Radar targets - only when Target Reporting is enabled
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
        attribute 'scd40Temperature', 'number'
        attribute 'dps310TemperatureOffset', 'number'
        attribute 'dps310PressureOffset', 'number'
        attribute 'scd40TemperatureOffset', 'number'
        attribute 'scd40HumidityOffset', 'number'
        attribute 'ltr390UpdateInterval', 'number'
        attribute 'esphomeVersion', 'string'
        attribute 'apolloFirmwareVersion', 'string'
        attribute 'ld2450Firmware', 'string'

        command 'restart', [[name:'Restart device', type: 'ENUM', constraints: ['restart']]]
    }

    preferences {
        input name: 'logEnable', type: 'bool', title: 'Enable Debug Logging', required: false, defaultValue: false    // if enabled the library will log debug details
        input name: 'txtEnable', type: 'bool', title: 'Enable descriptionText logging', required: false, defaultValue: true
        input name: 'ipAddress', type: 'text', title: 'Device IP Address', required: true    // required setting for API library

        input name: 'maxReportingInterval', type: 'number', title: 'Maximum Reporting Interval (seconds)', required: false, defaultValue: 1800, range: '60..14400', description: 'Maximum time between the temperature, humidity, pressure, illuminance and CO₂ reports, even if thresholds are not met (default: 1800 seconds)'
        input name: 'temperatureChangeThreshold', type: 'decimal', title: 'Temperature Change Threshold (°)', required: false, defaultValue: 0.3, range: '0..2', description: 'Minimum temperature change to report (default: 0.3°)'
        input name: 'humidityChangeThreshold', type: 'decimal', title: 'Humidity Change Threshold (%)', required: false, defaultValue: 1.0, range: '0..5', description: 'Minimum humidity change to report (default: 1.0%)'
        input name: 'pressureChangeThreshold', type: 'decimal', title: 'Pressure Change Threshold (hPa)', required: false, defaultValue: 0.5, range: '0..2', description: 'Minimum pressure change to report (default: 0.5 hPa)'
        input name: 'illuminanceChangeThreshold', type: 'number', title: 'Illuminance Change Threshold (lx)', required: false, defaultValue: 10, range: '1..100', description: 'Minimum illuminance change to report (default: 10 lx)'
        input name: 'co2ChangeThreshold', type: 'number', title: 'CO₂ Change Threshold (ppm)', required: false, defaultValue: 10, range: '5..50', description: 'Minimum CO₂ change to report (default: 10 ppm)'

        input name: 'targetReporting', type: 'bool', title: 'Target Reporting', required: false, defaultValue: false, description: 'Enable reporting of the position, speed, angle, distance and direction of each radar target (increases the hub load, disable if not used in automations)'
        if (targetReporting == true) {
            input name: 'targetReportingInterval', type: 'number', title: 'Target Reporting Interval (seconds)', required: false, defaultValue: 5, range: '1..3600', description: 'Minimum time between the reports of each target attribute (default: 5 seconds)'
            input name: 'targetChangeThreshold', type: 'number', title: 'Target Change Threshold (mm)', required: false, defaultValue: 100, range: '0..5000', description: 'Minimum change of the target X, Y and distance to report (default: 100 mm)'
        }

        input name: 'advancedOptions', type: 'bool', title: '<b>Advanced Options</b>', description: 'Flip to see or hide the advanced options', defaultValue: false

        if (advancedOptions == true) {
            input name: 'password', type: 'text', title: 'Device Password <i>(if required)</i>', required: false
            input name: 'diagnosticsReporting', type: 'bool', title: 'Enable Diagnostic Attributes', required: false, defaultValue: false, description: 'Enable reporting of technical diagnostic attributes (advanced users only)'
            input name: 'logWarnEnable', type: 'bool', title: 'Enable warning logging', required: false, defaultValue: false, description: '<i>Enables API Library warnings and info logging.</i>'
        }
    }
}

// The entities that are not in this map are not used: factory_reset_esp, factory_reset_ld2450, calibrate_scd40_to_420ppm, baud_rate, ld2450_bt_mac, ip_address
@Field static final Map<String, Map<String, Object>> ALL_ENTITIES = [
    // Primary sensors (always enabled)
    'ld2450_presence':                     [attr: 'motion',                         isDiag: false, type: 'motion',      description: 'Motion'],
    'presence_target_count':               [attr: 'targetCount',                    isDiag: false, type: 'count',       description: 'Target count'],
    'zone-1_all_target_count':             [attr: 'zone1TargetCount',               isDiag: false, type: 'count',       description: 'Zone 1 target count'],
    'zone-2_all_target_count':             [attr: 'zone2TargetCount',               isDiag: false, type: 'count',       description: 'Zone 2 target count'],
    'zone-3_all_target_count':             [attr: 'zone3TargetCount',               isDiag: false, type: 'count',       description: 'Zone 3 target count'],
    'dps310_temperature':                  [attr: 'temperature',                    isDiag: false, type: 'temperature', description: 'DPS310 temperature sensor', thresholdPref: 'temperatureChangeThreshold'],
    'dps310_pressure':                     [attr: 'pressure',                       isDiag: false, type: 'sensor',      description: 'DPS310 air pressure sensor', thresholdPref: 'pressureChangeThreshold', unit: 'hPa', decimals: 1],
    'ltr390_light':                        [attr: 'illuminance',                    isDiag: false, type: 'sensor',      description: 'LTR390 illuminance sensor', thresholdPref: 'illuminanceChangeThreshold', unit: 'lx'],
    'ltr390_uv_index':                     [attr: 'ultravioletIndex',               isDiag: false, type: 'sensor',      description: 'LTR390 UV index sensor', decimals: 1],

    // Optional SCD40 module
    'co2':                                 [attr: 'carbonDioxide',                  isDiag: false, type: 'sensor',      description: 'Carbon Dioxide (CO₂) sensor (SCD40)', thresholdPref: 'co2ChangeThreshold', unit: 'ppm'],
    'scd40_humidity':                      [attr: 'humidity',                       isDiag: false, type: 'humidity',    description: 'SCD40 humidity sensor', thresholdPref: 'humidityChangeThreshold'],

    // Controls
    'rgb_light':                           [attr: 'rgbLight',                       isDiag: false, type: 'light',       description: 'RGB status light control'],

    // Radar targets - ignored when targetReporting is disabled
    'target-1_x':                          [attr: 'target1X',                       isDiag: false, type: 'target',      description: 'Target 1 X', unit: 'mm', minChange: true],
    'target-1_y':                          [attr: 'target1Y',                       isDiag: false, type: 'target',      description: 'Target 1 Y', unit: 'mm', minChange: true],
    'target-1_distance':                   [attr: 'target1Distance',                isDiag: false, type: 'target',      description: 'Target 1 distance', unit: 'mm', minChange: true],
    'target-1_speed':                      [attr: 'target1Speed',                   isDiag: false, type: 'target',      description: 'Target 1 speed', unit: 'mm/s'],
    'target-1_angle':                      [attr: 'target1Angle',                   isDiag: false, type: 'target',      description: 'Target 1 angle', unit: '°'],
    'target-1_resolution':                 [attr: 'target1Resolution',              isDiag: false, type: 'target',      description: 'Target 1 resolution', unit: 'mm'],
    'target-1_direction':                  [attr: 'target1Direction',               isDiag: false, type: 'target',      description: 'Target 1 direction'],
    'target-2_x':                          [attr: 'target2X',                       isDiag: false, type: 'target',      description: 'Target 2 X', unit: 'mm', minChange: true],
    'target-2_y':                          [attr: 'target2Y',                       isDiag: false, type: 'target',      description: 'Target 2 Y', unit: 'mm', minChange: true],
    'target-2_distance':                   [attr: 'target2Distance',                isDiag: false, type: 'target',      description: 'Target 2 distance', unit: 'mm', minChange: true],
    'target-2_speed':                      [attr: 'target2Speed',                   isDiag: false, type: 'target',      description: 'Target 2 speed', unit: 'mm/s'],
    'target-2_angle':                      [attr: 'target2Angle',                   isDiag: false, type: 'target',      description: 'Target 2 angle', unit: '°'],
    'target-2_resolution':                 [attr: 'target2Resolution',              isDiag: false, type: 'target',      description: 'Target 2 resolution', unit: 'mm'],
    'target-2_direction':                  [attr: 'target2Direction',               isDiag: false, type: 'target',      description: 'Target 2 direction'],
    'target-3_x':                          [attr: 'target3X',                       isDiag: false, type: 'target',      description: 'Target 3 X', unit: 'mm', minChange: true],
    'target-3_y':                          [attr: 'target3Y',                       isDiag: false, type: 'target',      description: 'Target 3 Y', unit: 'mm', minChange: true],
    'target-3_distance':                   [attr: 'target3Distance',                isDiag: false, type: 'target',      description: 'Target 3 distance', unit: 'mm', minChange: true],
    'target-3_speed':                      [attr: 'target3Speed',                   isDiag: false, type: 'target',      description: 'Target 3 speed', unit: 'mm/s'],
    'target-3_angle':                      [attr: 'target3Angle',                   isDiag: false, type: 'target',      description: 'Target 3 angle', unit: '°'],
    'target-3_resolution':                 [attr: 'target3Resolution',              isDiag: false, type: 'target',      description: 'Target 3 resolution', unit: 'mm'],
    'target-3_direction':                  [attr: 'target3Direction',               isDiag: false, type: 'target',      description: 'Target 3 direction'],

    // Radar diagnostic and configuration entities
    'ld2450_moving_target':                [attr: 'radarMovingTarget',              isDiag: true,  type: 'text',        description: 'Radar moving target'],
    'ld2450_still_target':                 [attr: 'radarStillTarget',               isDiag: true,  type: 'text',        description: 'Radar still target'],
    'moving_target_count':                 [attr: 'movingTargetCount',              isDiag: true,  type: 'count',       description: 'Moving target count'],
    'still_target_count':                  [attr: 'stillTargetCount',               isDiag: true,  type: 'count',       description: 'Still target count'],
    'zone-1_still_target_count':           [attr: 'zone1StillTargetCount',          isDiag: true,  type: 'count',       description: 'Zone 1 still target count'],
    'zone-1_moving_target_count':          [attr: 'zone1MovingTargetCount',         isDiag: true,  type: 'count',       description: 'Zone 1 moving target count'],
    'zone-2_still_target_count':           [attr: 'zone2StillTargetCount',          isDiag: true,  type: 'count',       description: 'Zone 2 still target count'],
    'zone-2_moving_target_count':          [attr: 'zone2MovingTargetCount',         isDiag: true,  type: 'count',       description: 'Zone 2 moving target count'],
    'zone-3_still_target_count':           [attr: 'zone3StillTargetCount',          isDiag: true,  type: 'count',       description: 'Zone 3 still target count'],
    'zone-3_moving_target_count':          [attr: 'zone3MovingTargetCount',         isDiag: true,  type: 'count',       description: 'Zone 3 moving target count'],
    'zone-1_x1':                           [attr: 'zone1X1',                        isDiag: true,  type: 'config',      description: 'Zone 1 X1', unit: 'mm'],
    'zone-1_y1':                           [attr: 'zone1Y1',                        isDiag: true,  type: 'config',      description: 'Zone 1 Y1', unit: 'mm'],
    'zone-1_x2':                           [attr: 'zone1X2',                        isDiag: true,  type: 'config',      description: 'Zone 1 X2', unit: 'mm'],
    'zone-1_y2':                           [attr: 'zone1Y2',                        isDiag: true,  type: 'config',      description: 'Zone 1 Y2', unit: 'mm'],
    'zone-2_x1':                           [attr: 'zone2X1',                        isDiag: true,  type: 'config',      description: 'Zone 2 X1', unit: 'mm'],
    'zone-2_y1':                           [attr: 'zone2Y1',                        isDiag: true,  type: 'config',      description: 'Zone 2 Y1', unit: 'mm'],
    'zone-2_x2':                           [attr: 'zone2X2',                        isDiag: true,  type: 'config',      description: 'Zone 2 X2', unit: 'mm'],
    'zone-2_y2':                           [attr: 'zone2Y2',                        isDiag: true,  type: 'config',      description: 'Zone 2 Y2', unit: 'mm'],
    'zone-3_x1':                           [attr: 'zone3X1',                        isDiag: true,  type: 'config',      description: 'Zone 3 X1', unit: 'mm'],
    'zone-3_y1':                           [attr: 'zone3Y1',                        isDiag: true,  type: 'config',      description: 'Zone 3 Y1', unit: 'mm'],
    'zone-3_x2':                           [attr: 'zone3X2',                        isDiag: true,  type: 'config',      description: 'Zone 3 X2', unit: 'mm'],
    'zone-3_y2':                           [attr: 'zone3Y2',                        isDiag: true,  type: 'config',      description: 'Zone 3 Y2', unit: 'mm'],
    'zone_type':                           [attr: 'zoneType',                       isDiag: true,  type: 'text',        description: 'Zone type'],
    'timeout':                             [attr: 'presenceTimeout',                isDiag: true,  type: 'config',      description: 'Presence timeout', unit: 's'],
    'multi_target_tracking':               [attr: 'multiTargetTracking',            isDiag: true,  type: 'switch',      description: 'Multi target tracking'],
    'ld2450_bluetooth':                    [attr: 'ld2450Bluetooth',                isDiag: true,  type: 'switch',      description: 'LD2450 Bluetooth'],

    // Other diagnostic and configuration entities
    'scd40_temperature':                   [attr: 'scd40Temperature',               isDiag: true,  type: 'temperature', description: 'SCD40 temperature sensor', thresholdPref: 'temperatureChangeThreshold', decimals: 1],
    'dps310_temperature_offset':           [attr: 'dps310TemperatureOffset',        isDiag: true,  type: 'offset',      description: 'DPS310 temperature offset', unit: '°C', decimals: 1],
    'dps310_pressure_offset':              [attr: 'dps310PressureOffset',           isDiag: true,  type: 'offset',      description: 'DPS310 pressure offset', unit: 'hPa', decimals: 1],
    'scd40_temperature_offset':            [attr: 'scd40TemperatureOffset',         isDiag: true,  type: 'offset',      description: 'SCD40 temperature offset', unit: '°C', decimals: 1],
    'scd40_humidity_offset':               [attr: 'scd40HumidityOffset',            isDiag: true,  type: 'offset',      description: 'SCD40 humidity offset', unit: '%', decimals: 1],
    'ltr390_update_interval':              [attr: 'ltr390UpdateInterval',           isDiag: true,  type: 'config',      description: 'LTR390 update interval', unit: 's'],
    'esp_temperature':                     [attr: 'espTemperature',                 isDiag: true,  type: 'temperature', description: 'ESP32 chip internal temperature', thresholdPref: 'temperatureChangeThreshold', decimals: 1],
    'rssi':                                [attr: 'rssi',                           isDiag: true,  type: 'signal',      description: 'WiFi signal strength indicator', unit: 'dBm'],
    'uptime':                              [attr: 'uptime',                         isDiag: true,  type: 'uptime',      description: 'Device uptime since last restart'],
    'online':                              [attr: 'online',                         isDiag: true,  type: 'text',        description: 'Device online status'],
    'esphome_version':                     [attr: 'esphomeVersion',                 isDiag: true,  type: 'text',        description: 'ESPHome version'],
    'apollo_firmware_version':             [attr: 'apolloFirmwareVersion',          isDiag: true,  type: 'text',        description: 'Apollo firmware version'],
    'ld2450_firmware':                     [attr: 'ld2450Firmware',                 isDiag: true,  type: 'text',        description: 'LD2450 firmware version'],
]

// Lifecycle methods

public void updated() {
    checkDriverVersion(DRIVER_VERSION, DATE_TIME_STAMP, _DEBUG)
    log.info "${device} driver configuration updated"
    espIgnoreKeys.remove(device.id)     // diagnosticsReporting or targetReporting may have changed
    mtr1LastReports.remove(device.id)
    if (!state.entities) { state.requireRefresh = true }

    // Delete the diagnostic attributes if diagnostics reporting is disabled, and the target attributes if target reporting is disabled
    ALL_ENTITIES.each { entityId, entityInfo ->
        if ((entityInfo.isDiag && settings.diagnosticsReporting == false) || (entityInfo.type == 'target' && settings.targetReporting == false)) {
            device.deleteCurrentState(entityInfo.attr as String)
        }
    }

    initialize()
}

// the parse method is invoked by the API library when messages are received
void parse(final Map message) {
    if (logEnable && message.type != 'state') { log.debug "parseMTR: ${message}" }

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
        // Store the entity using string representation of key for consistent map access
        state.entities["$key"] = compactEntity(message)
        espIgnoreKeys.remove(device.id)
        mtr1LastReports.remove(device.id)

        // Store specific entity keys for easy access
        storeSpecificEntityKeys(message, key)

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

    final Long key = message.key as Long
    Map entity = state.entities?.get(key.toString())
    if (entity == null) {
        log.warn "Entity for key ${key} not found"
        return
    }

    if (!espIgnoreKeys.containsKey(device.id)) {
        updateIgnoredKeys(ALL_ENTITIES)
        ignoreTargetKeys()
    }

    String objectId = entity.objectId
    if (!isReported(objectId)) { return }

    if (logEnable) {
        log.debug "parseState: key=${key}, objectId=${objectId}, state=${message.state}, hasState=${message.hasState}"
    }

    // hasState is false when the sensor has no value, for example when the SCD40 module is not installed. Lights and switches do not have it
    if (message.hasState == false || isNullOrEmpty(message.state)) { return }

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
    return shouldReportDiagnostic(ALL_ENTITIES, objectId, settings.diagnosticsReporting)
}

/**
 * Add the numeric radar target entities to the keys skipped by the API library, when target reporting is disabled
 * The library can not skip the text sensors (target direction), they are dropped in parseState()
 */
private void ignoreTargetKeys() {
    if (settings.targetReporting == true) { return }
    Map ignored = (Map) espIgnoreKeys.get(device.id)
    state.entities?.each { key, entity ->
        if (entity.platform == 'sensor' && ALL_ENTITIES[entity.objectId]?.type == 'target') {
            ignored[key as Long] = true
        }
    }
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
        case 'dps310_temperature':      // the other temperatures must not change the main temperature attribute
            handleTemperatureState(message, entity, ALL_ENTITIES)
            return
        case 'scd40_humidity':
            handleHumidityState(message, entity, ALL_ENTITIES)
            return
    }

    Map entityInfo = getEntityInfo(ALL_ENTITIES, objectId)
    switch (entityInfo.type) {
        case 'motion':
            sendChangedEvent(entityInfo, message.state ? 'active' : 'inactive')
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
            handleTargetState(message, entity, entityInfo)
            break
        default:
            handleNumericState(message, entity, objectId, entityInfo)
            break
    }
}

/**
 * Common handler for the numeric entities, except the radar targets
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
 * Handle the radar target entities: at most one event per attribute in targetReportingInterval seconds, and only for changed values
 * 0 and NA are reported immediately
 * The number of these messages is high, so they are logged only when debug logging is on
 * @param message state message from ESPHome
 * @param entity entity information from state.entities
 * @param entityInfo entity information from ALL_ENTITIES
 */
private void handleTargetState(Map message, Map entity, Map entityInfo) {
    String attributeName = entityInfo.attr
    String value = entity.platform == 'text' ? message.state : Math.round(message.state as Float).toString()
    Long currentTime = now()
    Map last = getLastReports()[attributeName]
    if (last != null) {
        if (value == last.value) { return }
        if (value != '0' && value != 'NA') {      // the last value when the target disappears, the device will not send it again
            if (currentTime - last.time < (settings.targetReportingInterval ?: 5) * 1000L) { return }
            int threshold = (settings.targetChangeThreshold != null ? settings.targetChangeThreshold : 100) as int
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
    return mtr1LastReports.computeIfAbsent(device.id) { k -> new ConcurrentHashMap() }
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
