#!/usr/bin/env python3
"""
Apollo R PRO-1 simulator - an ESPHome native API server (plaintext, port 6053) for driver tests without the real device.

The entity names are from the Apollo R_PRO-1 firmware 26.3.2.1 (Integrations/ESPHome/Core.yaml and R_PRO-1_W.yaml).
The values are invented, so this tests the protocol, the entity names and the driver logic, not the radars themselves.

Usage:   python r-pro-1-simulator.py [options]
         Create a Hubitat device with the R PRO-1 driver and set its IP address to the address of this computer.
         TCP port 6053 must be allowed in the firewall of this computer, for the local network only.

Options: --host 127.0.0.1    listen on this address only (default: all)
         --port 6053
         --no-ld2412         the optional LD2412 radar is not installed
         --no-scd40          the optional SCD40 module is not installed
         --beta              entities of the beta firmware 26.11.15.1, without object_id (needs API library 3.2.0)
         --speed 1           run the scenario faster, for example 10
         --manual            no scenario, the values are changed only with the console commands

The scenario repeats every 90 seconds:
          0-15 s  empty room
         15-35 s  one person walks          both radars active,   target count 1
         35-45 s  two persons walk          both radars active,   target count 2
         45-60 s  one person sits still     only LD2412 active,   target count 0
         60-90 s  empty room

Console: <object_id> <value>   for example: ld2450_presence 1 | ltr390_light 250 | co2 nan
         auto | manual | list | drop (close the connections) | quit
"""
import argparse, asyncio, math, struct, sys, threading, time

BINARY, LIGHT, SENSOR, SWITCH, BUTTON, TEXT, NUMBER, SELECT, UPDATE = 'binary light sensor switch button text number select update'.split()
LIST_TYPE = {BINARY: 12, LIGHT: 15, SENSOR: 16, SWITCH: 17, BUTTON: 61, TEXT: 18, NUMBER: 49, SELECT: 52, UPDATE: 116}
STATE_TYPE = {BINARY: 21, LIGHT: 24, SENSOR: 25, SWITCH: 26, TEXT: 27, NUMBER: 50, SELECT: 53, UPDATE: 117}
UNIT_FIELD = {SENSOR: 6, NUMBER: 11}
NAN = float('nan')
PERIOD = 90


# ---- protobuf ----
def varint(n):
    out = b''
    while True:
        b, n = n & 0x7F, n >> 7
        if not n:
            return out + bytes([b])
        out += bytes([b | 0x80])


def field(number, value):
    """float -> fixed32 float, bytes/str -> string, bool/int -> varint, Key -> fixed32. Default values are not sent, as in proto3"""
    if isinstance(value, Key):
        return varint(number << 3 | 5) + struct.pack('<I', value)
    if isinstance(value, float):
        return b'' if value == 0 else varint(number << 3 | 5) + struct.pack('<f', value)
    if isinstance(value, (bytes, str)):
        data = value.encode() if isinstance(value, str) else value
        return varint(number << 3 | 2) + varint(len(data)) + data if data else b''
    return varint(number << 3) + varint(int(value)) if value else b''


class Key(int):
    pass


def frame(msg_type, payload=b''):
    return b'\0' + varint(len(payload)) + varint(msg_type) + payload


def decode(data):
    pos, tags = 0, {}

    def read():
        nonlocal pos
        result = shift = 0
        while True:
            b = data[pos]
            pos += 1
            result |= (b & 0x7F) << shift
            shift += 7
            if b < 0x80:
                return result
    while pos < len(data):
        tag = read()
        number, wire = tag >> 3, tag & 7
        if wire == 0:
            tags[number] = read()
        else:
            size = {5: 4, 1: 8}.get(wire) or read()
            tags[number] = data[pos:pos + size]
            pos += size
    return tags


# ---- entities ----
def object_id(name):
    return ''.join(c if c in '-_' or (c.isascii() and c.isalnum()) else '_' for c in name.lower())


def fnv1(text):
    h = 2166136261
    for b in text.encode():
        h = (h * 16777619 & 0xFFFFFFFF) ^ b
    return Key(h)


class Entity:
    def __init__(self, platform, name, value=None, unit=''):
        self.platform, self.name, self.value, self.unit = platform, name, value, unit
        self.id = object_id(name)
        self.key = fnv1(self.id)

    def list_message(self, with_object_id):
        payload = (field(1, self.id) if with_object_id else b'') + field(2, self.key) + field(3, self.name)
        if self.unit:
            payload += field(UNIT_FIELD[self.platform], self.unit)
        return frame(LIST_TYPE[self.platform], payload)

    def state_message(self):
        """value None is a state that is not known yet (missing_state)"""
        missing, value = self.value is None, self.value
        if self.platform in (SENSOR, NUMBER):
            value = NAN if missing else float(value)
        elif missing:
            value = False
        payload = field(1, self.key)
        if self.platform == UPDATE:
            return frame(117, payload + field(2, missing))
        payload += field(2, value)
        if self.platform == LIGHT:
            payload += field(3, 1.0)
        elif self.platform != SWITCH:
            payload += field(3, missing)
        return frame(STATE_TYPE[self.platform], payload)


def build_entities(opt):
    """In the order of the ESPHome API: by platform, then as in the YAML files"""
    e = []
    radar2 = not opt.no_ld2412
    scd = not opt.no_scd40

    def add(platform, name, value=None, unit='', installed=True):
        e.append(Entity(platform, name, value if installed else None, unit))

    for name in ('Presence', 'Moving Target', 'Still Target'):
        add(BINARY, 'LD2450 ' + name, False)
    add(BINARY, 'Online', True)
    add(BINARY, 'LD2412 Out Pin', False)
    for name in ('Dynamic Background Correction Status', 'Presence', 'Moving Target', 'Still Target'):
        add(BINARY, 'LD2412 ' + name, False, installed=radar2)
    if opt.beta:
        add(BINARY, 'Combined Presence', False)
    add(LIGHT, 'RGB Light', False)

    add(SENSOR, 'ESP Temperature', 48.7, '°C')
    add(SENSOR, 'Uptime', 1, 's')
    add(SENSOR, 'CO2', 640, 'ppm', scd)
    add(SENSOR, 'SCD40 Temperature', 22.4, '°C', scd)
    add(SENSOR, 'SCD40 Humidity', 45.2, '%', scd)
    add(SENSOR, 'LTR390 Light', 120, 'lx')
    add(SENSOR, 'LTR390 UV Index', 0, 'UVI')
    for name in ('Presence', 'Still', 'Moving'):
        add(SENSOR, f'LD2450 {name} Target Count', 0)
    for n in (1, 2, 3):
        for name, unit in (('X', 'mm'), ('Y', 'mm'), ('Speed', 'mm/s'), ('Angle', '°'), ('Distance', 'mm'), ('Resolution', 'mm')):
            add(SENSOR, f'LD2450 Target-{n} {name}', NAN, unit)
    for n in (1, 2, 3):
        for name in ('All', 'Still', 'Moving'):
            add(SENSOR, f'LD2450 Zone-{n} {name} Target Count', 0)
    for name, unit in (('Light', ''), ('Moving Distance', 'cm'), ('Still Distance', 'cm'), ('Move Energy', '%'), ('Still Energy', '%'), ('Detection Distance', 'cm')):
        add(SENSOR, 'LD2412 ' + name, 0, unit, radar2)
    for g in range(14):
        for name in ('move', 'still'):
            add(SENSOR, f'LD2412 g{g:02d} {name} energy', None, '%')     # known only in the engineering mode

    add(SWITCH, 'LD2450 Bluetooth', False)
    add(SWITCH, 'LD2450 Multi Target Tracking', True)
    add(SWITCH, 'LD2412 Bluetooth', False)
    add(SWITCH, 'LD2412 Engineering Mode', False)
    add(SWITCH, 'Reduce DB Reporting', False)
    add(SWITCH, 'CO2 Auto Calibration' if opt.beta else 'SCD40 Automatic Self Calibration', True)
    if opt.beta:
        add(SWITCH, 'Bluetooth Proxy', False)

    for name in ('ESP Reboot', 'LD2412 Factory Reset', 'LD2412 Query params', 'LD2412 Restart', 'LD2412 Start Dynamic Background Correction',
                 'LD2450 Factory Reset', 'LD2450 Restart', 'Calibrate SCD40 To 420ppm', 'Firmware Update'):
        add(BUTTON, name)

    add(TEXT, 'LD2450 Firmware', 'V2.04.23101915')
    add(TEXT, 'LD2450 BT MAC', '02:00:00:00:24:50')
    for n in (1, 2, 3):
        add(TEXT, f'LD2450 Target-{n} Direction', 'NA')
    add(TEXT, 'LD2412 Firmware', 'V1.24.12345678', installed=radar2)
    add(TEXT, 'LD2412 BT MAC', '02:00:00:00:24:12', installed=radar2)
    add(TEXT, 'ESPHome Version', opt.esphome)
    add(TEXT, 'Apollo Firmware Version', opt.version)
    add(TEXT, 'IP Address', '127.0.0.1')
    if opt.beta:
        add(TEXT, 'Network Connection', 'WiFi')
        add(TEXT, 'Ethernet IP Address', '')
        add(TEXT, 'WiFi IP Address', '127.0.0.1')

    add(NUMBER, 'LD2450 Timeout', 5, 's')
    for n in (1, 2, 3):
        for name in ('X1', 'Y1', 'X2', 'Y2'):
            add(NUMBER, f'LD2450 Zone-{n} {name}', 0, 'mm')
    add(NUMBER, 'SCD40 Temperature Offset', 18.86, '°C')
    add(NUMBER, 'SCD40 Humidity Offset', 0, '%')
    for name, value, unit in (('Light Threshold', 128, ''), ('Timeout', 5, 's'), ('min distance gate', 1, ''), ('max distance gate', 12, '')):
        add(NUMBER, 'LD2412 ' + name, value, unit, radar2)
    for g in range(14):
        for name in ('move', 'still'):
            add(NUMBER, f'LD2412 g{g:02d} {name} threshold', 50, '%', radar2)

    for name, value in (('Hardware output pin level', 'low'), ('Light Function', 'off'), ('Distance resolution', '0.75m'), ('baud rate', '115200')):
        add(SELECT, 'LD2412 ' + name, value, installed=radar2)
    add(SELECT, 'LD2450 Baud rate', '256000')
    add(SELECT, 'LD2450 Zone Type', 'Disabled')
    add(SELECT, 'Firmware Channel' if opt.beta else 'Firmware Type', 'Stable' if opt.beta else 'WiFi')
    add(UPDATE, 'Firmware Update')
    return e


# ---- server ----
class Simulator:
    def __init__(self, opt):
        self.opt = opt
        self.entities = build_entities(opt)
        self.by_id = {}
        for e in self.entities:
            if e.platform != UPDATE:        # the Firmware Update button has the same object_id
                self.by_id[e.id] = e
        self.clients = set()
        self.auto = not opt.manual
        self.started = time.time()
        self.offline_until = 0
        self.sent = 0

    def set(self, entity_id, value):
        """Publish a state, only when it is changed (the LD2450 and LD2412 components do the same)"""
        e = self.by_id[entity_id]
        if e.value == value or (isinstance(value, float) and math.isnan(value) and isinstance(e.value, float) and math.isnan(e.value)):
            return
        e.value = value
        self.publish(e)

    def publish(self, e):
        for c in list(self.clients):
            if c.log_level >= 5 and e.platform in (SENSOR, TEXT):
                c.send(frame(29, field(1, 5) + field(3, f"\x1b[0;36m[D][{e.platform}:094]: '{e.name}' >> {e.value} {e.unit}\x1b[0m")))
            if c.states:
                c.send(e.state_message())
                self.sent += 1

    def scenario(self, t):
        walking = 1 if 15 <= t < 35 else 2 if 35 <= t < 45 else 0
        sitting = 45 <= t < 60
        radar2 = not self.opt.no_ld2412
        count = walking
        self.set('ld2450_presence', walking > 0)
        self.set('ld2450_moving_target', walking > 0)
        self.set('ld2450_presence_target_count', count)
        self.set('ld2450_moving_target_count', count)
        for n in (1, 2, 3):
            p = f'ld2450_target-{n}_'
            if n <= count:
                x, y = round(1500 * math.sin(t / 3 + n)), round(2500 + 1200 * math.cos(t / 4 + n))
                values = dict(x=x, y=y, speed=round(400 * math.cos(t / 3 + n)), angle=round(math.degrees(math.atan2(x, y)), 1),
                              distance=round(math.hypot(x, y)), resolution=360)
                direction = 'Approaching' if math.sin(t / 4 + n) > 0 else 'Moving away'
            else:
                values = dict.fromkeys(('x', 'y', 'speed', 'angle', 'distance', 'resolution'), NAN)
                direction = 'NA'
            for name, value in values.items():
                self.set(p + name, value)
            self.set(p + 'direction', direction)
        if radar2:
            self.set('ld2412_presence', walking > 0 or sitting)
            self.set('ld2412_moving_target', walking > 0)
            self.set('ld2412_still_target', sitting)
            distance = round(250 + 120 * math.cos(t / 4)) if walking else 180 if sitting else 0
            self.set('ld2412_moving_distance', distance if walking else 0)
            self.set('ld2412_still_distance', distance if sitting else 0)
            self.set('ld2412_detection_distance', distance)
            self.set('ld2412_move_energy', 60 + round(t) % 30 if walking else 0)
            self.set('ld2412_still_energy', 40 + round(t) % 20 if sitting else 0)
            if self.by_id['ld2412_engineering_mode'].value:
                for g in range(14):
                    self.set(f'ld2412_g{g:02d}_move_energy', (round(t * 7) + g * 5) % 100)
                    self.set(f'ld2412_g{g:02d}_still_energy', (round(t * 5) + g * 3) % 100)
        if self.opt.beta:
            self.set('combined_presence', walking > 0 or (sitting and radar2))

    def slow_sensors(self):
        """These are published every 60 seconds, also when the value is the same"""
        up = time.time() - self.started
        wave = math.sin(up * self.opt.speed / 200)
        values = {'uptime': round(up), 'esp_temperature': round(48.7 + wave, 1), 'ltr390_light': round(120 + 40 * wave, 1), 'ltr390_uv_index': 0}
        if not self.opt.no_scd40:
            values.update({'co2': round(640 + 60 * wave), 'scd40_temperature': round(22.4 + wave, 2), 'scd40_humidity': round(45.2 + 3 * wave, 2)})
        for entity_id, value in values.items():
            self.by_id[entity_id].value = value
            self.publish(self.by_id[entity_id])

    async def run_scenario(self):
        last_slow = begin = time.time()
        while True:
            await asyncio.sleep(1 / self.opt.speed)
            if self.auto:
                self.scenario((time.time() - begin) * self.opt.speed % PERIOD)
                if time.time() - last_slow >= 60 / self.opt.speed:
                    last_slow = time.time()
                    self.slow_sensors()

    def command(self, line):
        words = line.split(None, 1)
        if not words:
            return
        if words[0] in ('auto', 'manual'):
            self.auto = words[0] == 'auto'
        elif words[0] == 'list':
            for e in self.entities:
                print(f'{e.platform:7}{e.id} = {e.value}')
        elif words[0] == 'drop':
            self.drop()
        elif words[0] == 'quit':
            asyncio.get_running_loop().stop()
        elif words[0] in self.by_id and len(words) == 2:
            e = self.by_id[words[0]]
            try:
                if e.platform in (SENSOR, NUMBER):
                    value = float(words[1])
                elif e.platform in (TEXT, SELECT):
                    value = words[1]
                else:
                    value = words[1].lower() in ('1', 'on', 'true')
                self.set(e.id, value)
            except ValueError:
                print('not a number:', words[1])
        else:
            print('unknown command or object_id:', line)

    def drop(self):
        for c in list(self.clients):
            c.writer.close()

    def reboot(self):
        print('ESP reboot: offline for 5 seconds')
        self.offline_until = time.time() + 5
        self.started = self.offline_until
        self.drop()

    async def connected(self, reader, writer):
        if time.time() < self.offline_until:
            writer.close()
            return
        client = Client(self, reader, writer)
        self.clients.add(client)
        try:
            await client.run()
        except (asyncio.IncompleteReadError, ConnectionError):
            pass
        finally:
            self.clients.discard(client)
            writer.close()
            print(f'{time.strftime("%H:%M:%S")} {client.address} disconnected')


class Client:
    def __init__(self, sim, reader, writer):
        self.sim, self.reader, self.writer = sim, reader, writer
        self.states, self.log_level, self.with_object_id = False, 0, not sim.opt.beta
        self.address = writer.get_extra_info('peername')[0]
        print(f'{time.strftime("%H:%M:%S")} {self.address} connected')

    def send(self, data):
        if not self.writer.is_closing():
            self.writer.write(data)

    async def varint(self):
        result = shift = 0
        while True:
            b = (await self.reader.readexactly(1))[0]
            result |= (b & 0x7F) << shift
            shift += 7
            if b < 0x80:
                return result

    async def run(self):
        while True:
            start = (await self.reader.readexactly(1))[0]
            if start != 0:
                print('not a plaintext ESPHome client, first byte is', start)
                return
            size, msg_type = await self.varint(), await self.varint()
            tags = decode(await self.reader.readexactly(size))
            if self.handle(msg_type, tags) is False:
                await self.writer.drain()
                return
            await self.writer.drain()

    def handle(self, msg_type, tags):
        opt = self.sim.opt
        if msg_type == 1:       # hello
            print(f'  client: {tags.get(1, b"").decode()}, API {tags.get(2, 0)}.{tags.get(3, 0)}')
            if (tags.get(2, 0), tags.get(3, 0)) >= (1, 14):
                self.with_object_id = False     # as ESPHome 2026.1 and newer
            self.send(frame(2, field(1, 1) + field(2, 14) + field(3, f'{opt.name} (esphome v{opt.esphome})') + field(4, opt.name)))
        elif msg_type == 5:     # disconnect
            self.send(frame(6))
            return False
        elif msg_type == 7:     # ping
            self.send(frame(8))
        elif msg_type == 9:     # device info
            self.send(frame(10, field(2, opt.name) + field(3, '02:00:00:52:50:31') + field(4, opt.esphome) + field(5, 'simulator ' + opt.version)
                            + field(6, 'esp32-s3-devkitc-1') + field(8, 'ApolloAutomation.R-PRO-1-W') + field(9, opt.version) + field(10, 80)
                            + field(12, 'Espressif') + field(13, 'Apollo R_PRO-1')))
        elif msg_type == 11:    # list entities
            for e in self.sim.entities:
                if e.platform == NUMBER and e.id == 'ld2450_timeout':
                    self.services()
                self.send(e.list_message(self.with_object_id))
            self.send(frame(19))
            print(f'  {len(self.sim.entities)} entities sent, {"with" if self.with_object_id else "without"} object_id')
        elif msg_type == 20:    # subscribe states
            self.states = True
            for e in self.sim.entities:
                if e.platform != BUTTON:
                    self.send(e.state_message())
            print('  subscribed to the states')
        elif msg_type == 28:    # subscribe logs
            self.log_level = tags.get(1, 0)
        elif msg_type in (32, 33, 51, 54, 62):
            self.entity_command(msg_type, struct.unpack('<I', tags[1])[0], tags)
        elif msg_type == 42:
            print('  action called, key', struct.unpack('<I', tags[1])[0])

    def services(self):
        for name, arg, arg_type in (('play_buzzer', 'song_str', 3), ('calibrate_co2_value', 'co2_ppm', 2)):
            self.send(frame(41, field(1, name) + field(2, fnv1(name)) + field(3, field(1, arg) + field(2, arg_type))))

    def entity_command(self, msg_type, key, tags):
        platform = {32: LIGHT, 33: SWITCH, 51: NUMBER, 54: SELECT, 62: BUTTON}[msg_type]
        e = next((x for x in self.sim.entities if x.key == key and x.platform == platform), None)
        if e is None:
            print(f'  {platform} command with unknown key {key}')
            return
        if platform == BUTTON:
            print('  button pressed:', e.id)
            if e.id == 'esp_reboot':
                asyncio.get_running_loop().call_soon(self.sim.reboot)
            return
        if platform == LIGHT:
            e.value = bool(tags.get(3, 0)) if tags.get(2) else e.value
        elif platform == SWITCH:
            e.value = bool(tags.get(2, 0))
        elif platform == NUMBER:
            e.value = struct.unpack('<f', tags[2])[0] if 2 in tags else 0.0
        else:
            e.value = tags.get(2, b'').decode()
        print(f'  command: {e.id} = {e.value}')
        self.sim.publish(e)


async def main(opt):
    sim = Simulator(opt)
    loop = asyncio.get_running_loop()

    def console():
        for line in sys.stdin:
            loop.call_soon_threadsafe(sim.command, line.strip())
    threading.Thread(target=console, daemon=True).start()

    server = await asyncio.start_server(sim.connected, opt.host, opt.port)
    print(f'{opt.name} {opt.version}: {len(sim.entities)} entities, port {opt.port}, LD2412 {"no" if opt.no_ld2412 else "yes"}, SCD40 {"no" if opt.no_scd40 else "yes"}')
    async with server:
        await sim.run_scenario()


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument('--host', default='0.0.0.0')
    p.add_argument('--port', type=int, default=6053)
    p.add_argument('--no-ld2412', action='store_true')
    p.add_argument('--no-scd40', action='store_true')
    p.add_argument('--beta', action='store_true')
    p.add_argument('--manual', action='store_true')
    p.add_argument('--speed', type=float, default=1)
    options = p.parse_args()
    options.name = 'apollo-r-pro-1-w-525031'
    options.version, options.esphome = ('26.11.15.1', '2026.11.0') if options.beta else ('26.3.2.1', '2026.3.3')
    sys.stdout.reconfigure(encoding='utf-8', line_buffering=True)
    try:
        asyncio.run(main(options))
    except (KeyboardInterrupt, RuntimeError):
        pass
