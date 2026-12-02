#!/usr/bin/env python3
"""Read-only Android performance capture; press Enter to mark, Ctrl-C to stop."""
import argparse
import csv
from datetime import datetime, timezone
import html
import json
import os
from pathlib import Path
import re
import select
import signal
import subprocess
import sys
import time

PACKAGE = 'org.riftdeck.app'
UNAVAILABLE = {
    'engine_frame_times': 'Engine frame time stream is not exposed to this collector; Android gfxinfo is not a substitute.',
    'fps_and_lows': 'Requires individual engine frame times.',
    'main_thread_ms': 'No engine timing stream available.',
    'renderer_cpu_gpu_ms': 'UZDoom rendertimes/gpu statistics are on-screen and are not exported.',
    'thinkers_zscript_gc': 'Thinker statistics exist on-screen; ZScript and GC timing are not exported.',
    'shader_texture_audio_allocation': 'No engine event or allocation stream available.',
    'level_elapsed': 'Level entry and restart must be marked manually.',
    'gpu_frequency_utilisation': 'Device-specific counters may not be accessible without root.',
    'cpu_utilisation': 'Not collected; CPU frequency is not utilisation.',
}

def command(adb, serial, *args, timeout=15):
    try:
        p = subprocess.run([adb, '-s', serial, *args], text=True, capture_output=True, timeout=timeout)
        return {'exit_code': p.returncode, 'stdout': p.stdout, 'stderr': p.stderr}
    except (OSError, subprocess.TimeoutExpired) as e:
        return {'exit_code': None, 'stdout': '', 'stderr': str(e)}

def devices(adb):
    p = subprocess.run([adb, 'devices'], capture_output=True, text=True, timeout=15, check=True)
    return [line.split()[0] for line in p.stdout.splitlines()[1:] if len(line.split()) == 2 and line.split()[1] == 'device']

def now():
    return datetime.now(timezone.utc).isoformat(timespec='milliseconds')

def parse_sys(text):
    result = {'cpu_frequency_khz': {}, 'gpu': {}, 'mem_pss_kb': None, 'thermal_status': None}
    for line in text.splitlines():
        key, sep, value = line.partition('=')
        if not sep: continue
        if key.startswith('cpu') and value.isdigit(): result['cpu_frequency_khz'][key] = int(value)
        elif key.startswith('gpu') and value: result['gpu'][key] = value
        elif key == 'pss_kb' and value.isdigit(): result['mem_pss_kb'] = int(value)
        elif key == 'thermal_status' and value: result['thermal_status'] = value
    return result

SHELL = r'''for f in /sys/devices/system/cpu/cpu[0-9]*/cpufreq/scaling_cur_freq; do
 [ -r "$f" ] || continue; n=${f#*/cpu/cpu}; n=${n%%/*}; printf 'cpu%s=' "$n"; cat "$f" 2>/dev/null
done
for f in /sys/class/kgsl/kgsl-3d0/gpuclk /sys/class/kgsl/kgsl-3d0/gpubusy /sys/class/devfreq/*gpu*/cur_freq; do
 [ -r "$f" ] || continue; printf 'gpu_%s=' "$(basename "$f")"; cat "$f" 2>/dev/null
done
p=$(pidof org.riftdeck.app:engine 2>/dev/null | awk '{print $1}')
if [ -n "$p" ]; then printf 'pid=%s\n' "$p"; dumpsys meminfo "$p" 2>/dev/null | awk '/TOTAL PSS:/ {print "pss_kb=" $3; found=1; exit} /^ *TOTAL / {print "pss_kb=" $2; found=1; exit}'; fi
dumpsys thermalservice 2>/dev/null | sed -n 's/.*mStatus=\([0-9][0-9]*\).*/thermal_status=\1/p' | head -1
'''

def report(directory, records, serial, started, ended):
    payload = {'schema': 1, 'serial': serial, 'started_utc': started, 'ended_utc': ended,
               'unavailable': UNAVAILABLE, 'records': records,
               'notes': ['All sample and marker timestamps use host UTC and monotonic clocks.',
                         'Raw logcat uses Android epoch timestamps; device and host clocks may differ.',
                         'Raw gfxinfo is Android UI data and may not describe the SDL native surface.',
                         'Null/empty metrics mean unavailable, not zero.']}
    (directory / 'capture.json').write_text(json.dumps(payload, indent=2) + '\n')
    with (directory / 'samples.csv').open('w', newline='') as f:
        w = csv.DictWriter(f, fieldnames=['utc', 'elapsed_seconds', 'mem_pss_kb', 'thermal_status', 'cpu_frequency_khz', 'gpu'])
        w.writeheader()
        for row in records:
            if row['kind'] == 'sample':
                data = row['metrics']
                w.writerow({'utc': row['utc'], 'elapsed_seconds': row['elapsed_seconds'],
                            'mem_pss_kb': data['mem_pss_kb'], 'thermal_status': data['thermal_status'],
                            'cpu_frequency_khz': json.dumps(data['cpu_frequency_khz']), 'gpu': json.dumps(data['gpu'])})
    markers = ''.join('<li>%s — %s</li>' % (html.escape(str(r['elapsed_seconds'])), html.escape(r['label'])) for r in records if r['kind'] == 'marker')
    limitations = ''.join('<li><b>%s:</b> %s</li>' % (html.escape(k), html.escape(v)) for k, v in UNAVAILABLE.items())
    rows = ''.join('<tr><td>%s</td><td>%s</td><td>%s</td><td>%s</td></tr>' % (r['elapsed_seconds'], html.escape(str(r['metrics']['mem_pss_kb'])), html.escape(str(r['metrics']['thermal_status'])), html.escape(json.dumps(r['metrics']['cpu_frequency_khz']))) for r in records if r['kind'] == 'sample')
    page = '<!doctype html><meta charset="utf-8"><title>Unbound capture</title><h1>Unbound Android capture</h1><p>Device %s; UTC %s to %s.</p><p>This report does not establish engine FPS or gameplay performance. See raw logcat and gfxinfo for context.</p><h2>Markers (seconds)</h2><ul>%s</ul><h2>Samples</h2><table><tr><th>Elapsed s</th><th>PSS KiB</th><th>Thermal status</th><th>CPU frequency kHz</th></tr>%s</table><h2>Unavailable</h2><ul>%s</ul>' % (html.escape(serial), html.escape(started), html.escape(ended), markers, rows, limitations)
    (directory / 'report.html').write_text(page, encoding='utf-8')

def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--output', required=True, type=Path, help='New output directory')
    p.add_argument('--adb', default=os.environ.get('ADB', str(Path.home() / 'Android/Sdk/platform-tools/adb')))
    p.add_argument('--serial', help='Device serial; required when multiple devices are connected')
    p.add_argument('--duration', type=int, default=300)
    p.add_argument('--interval', type=int, default=5)
    a = p.parse_args()
    if not 1 <= a.duration <= 1800 or not 1 <= a.interval <= 60: p.error('duration must be 1–1800 and interval 1–60 seconds')
    try: available = devices(a.adb)
    except (OSError, subprocess.SubprocessError) as e: p.error('adb device discovery failed: ' + str(e))
    serial = a.serial or (available[0] if len(available) == 1 else None)
    if not serial or serial not in available: p.error('Select one connected, authorised device with --serial; found: ' + ', '.join(available))
    try: a.output.mkdir(parents=True, exist_ok=False)
    except OSError as e: p.error(str(e))
    start = time.monotonic(); started = now(); records = []
    stop = False
    def interrupt(signum, frame):
        nonlocal stop
        stop = True
    old = signal.signal(signal.SIGINT, interrupt)
    print('Capturing to %s. Type a phase label and press Enter; Ctrl-C stops and writes the report.' % a.output, flush=True)
    with (a.output / 'logcat.txt').open('w') as log:
        try: logcat = subprocess.Popen([a.adb, '-s', serial, 'logcat', '-v', 'epoch', '-T', '1', 'RiftDeck:V', 'RiftTouch:V', 'SDL:V', 'AndroidRuntime:E', '*:S'], stdout=log, stderr=subprocess.STDOUT)
        except OSError as e: log.write('logcat unavailable: %s\n' % e); logcat = None
        try:
            deadline = start
            while not stop and time.monotonic() - start < a.duration:
                if time.monotonic() >= deadline:
                    utc = now(); elapsed = round(time.monotonic() - start, 3)
                    raw = command(a.adb, serial, 'shell', SHELL)
                    records.append({'kind': 'sample', 'utc': utc, 'elapsed_seconds': elapsed, 'metrics': parse_sys(raw['stdout']), 'raw': raw})
                    deadline = time.monotonic() + a.interval
                if sys.stdin.isatty() and select.select([sys.stdin], [], [], 0.2)[0]:
                    label = sys.stdin.readline().strip() or 'marker'
                    records.append({'kind': 'marker', 'utc': now(), 'elapsed_seconds': round(time.monotonic()-start, 3), 'label': label})
                    print('Marked: ' + label, flush=True)
                else: time.sleep(0.2)
        finally:
            if logcat:
                logcat.terminate()
                try: logcat.wait(timeout=5)
                except subprocess.TimeoutExpired: logcat.kill(); logcat.wait()
            signal.signal(signal.SIGINT, old)
    gfx = command(a.adb, serial, 'shell', 'dumpsys', 'gfxinfo', PACKAGE, 'framestats')
    (a.output / 'gfxinfo.json').write_text(json.dumps(gfx, indent=2) + '\n')
    report(a.output, records, serial, started, now())
    print('Saved capture.json, samples.csv, report.html, logcat.txt and gfxinfo.json in ' + str(a.output))

if __name__ == '__main__': main()
