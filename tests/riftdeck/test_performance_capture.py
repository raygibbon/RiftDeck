#!/usr/bin/env python3
import importlib.util
import json
from pathlib import Path
import subprocess
import sys
import tempfile

root = Path(__file__).resolve().parents[2]
script = root / 'tools/riftdeck/capture-android-performance.py'
marker = root / 'tools/riftdeck/mark-android-performance.py'
sys.dont_write_bytecode = True
spec = importlib.util.spec_from_file_location('capture', script)
capture = importlib.util.module_from_spec(spec)
spec.loader.exec_module(capture)
parsed = capture.parse_sys('cpu0=1200000\npid=42\npss_kb=1234\nnative_heap_alloc_kb=456\nthermal_status=2\n')
assert parsed['cpu_frequency_khz'] == {'cpu0': 1200000}
assert parsed['engine_pid'] == 42 and parsed['mem_pss_kb'] == 1234 and parsed['native_heap_alloc_kb'] == 456
assert capture.parse_sys('')['mem_pss_kb'] is None
log = '1.2 3 4 I UnboundPerf: session=abc frames 100,10,2,3,0.1,0.2,0,1.5,20,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0 200,20,4,5,0.2,0.3,1,2.5,30,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0\n'
frames = capture.parse_frames(log, 'abc')
assert len(frames) == 2 and frames[1]['frame_ms'] == 20
assert not capture.parse_frames(log, 'other')
assert not capture.parse_frames('session=abc frames 100,nan,2,3,4,5,0', 'abc')
summary = capture.frame_summary(frames)
assert abs(summary['fps'] - 2000/30) < .001 and summary['fps_1_percent_low'] == 50
event_log = '100.500 3 4 I UnboundPerf: session=abc event menu_visible_observed 1000000000 -1\n'
events = capture.parse_native_events(event_log, 'abc')
assert events[0]['name'] == 'menu_visible_observed' and events[0]['pid'] == 3
capture.align_native(frames, events, {'device_epoch_seconds': 100.0, 'host_monotonic_midpoint_ns': 2000000000}, 1.0)
assert abs(events[0]['elapsed_seconds_estimate'] - 1.5) < .001
assert frames[0]['elapsed_seconds_estimate'] is not None
life = capture.parse_lifecycle('100.000 3 4 I RiftDeck: session=s phase=STOPPING pid=3\n',
                               {'device_epoch_seconds': 100.0, 'host_monotonic_midpoint_ns': 2000000000}, 1.0)
assert life[0]['phase'] == 'STOPPING' and abs(life[0]['elapsed_seconds_estimate'] - 1.0) < .001
rows = [
    {'kind': 'sample', 'elapsed_seconds': 0, 'metrics': {'cpu_ticks': [10, 0, 10, 70, 10, 0, 0, 0], 'engine_pid': 3, 'threads': [{'tid': 3, 'name': 'game', 'cpu_ticks': 1}]}},
    {'kind': 'sample', 'elapsed_seconds': 1, 'metrics': {'cpu_ticks': [20, 0, 20, 140, 20, 0, 0, 0], 'engine_pid': 3, 'threads': [{'tid': 3, 'name': 'game', 'cpu_ticks': 51}]}}
]
capture.annotate_cpu(rows, 100)
assert rows[1]['metrics']['system_cpu_percent'] == 20 and rows[1]['metrics']['threads'][0]['cpu_percent_one_core'] == 50
with tempfile.TemporaryDirectory() as temp:
    path = Path(temp)
    render_dir = path / 'render'; render_dir.mkdir()
    cold, warm = dict(frames[0]), dict(frames[1])
    cold['device_monotonic_ns'] = 1000000100; cold['level_tics'] = -1
    warm['device_monotonic_ns'] = 281000000100; warm['level_tics'] = -1
    endpoint = dict(warm); endpoint['device_monotonic_ns'] = 301000000100
    capture.report(render_dir, events, 'serial', 'start', 'end', [cold, warm, endpoint])
    rendered = json.loads((render_dir / 'capture.json').read_text())
    assert rendered['menu_comparison']['cold']['frames'] == 1
    assert rendered['menu_comparison']['warm']['frames'] == 1
    assert '<svg' in (render_dir / 'report.html').read_text()
    active = path / 'active'; active.mkdir(); (active / '.capture-active').touch()
    subprocess.run(['python3', str(marker), str(active), 'improved'], check=True, stdout=subprocess.DEVNULL)
    assert json.loads((active / 'markers.jsonl').read_text())['label'] == 'improved'
    (active / '.capture-active').unlink()
    assert subprocess.run(['python3', str(marker), str(active), 'late'], capture_output=True).returncode != 0
    adb = path / 'adb'
    adb.write_text('''#!/bin/sh
if [ "$1" = devices ]; then printf 'List of devices attached\\nserial1\\tdevice\\n'; exit; fi
case "$3" in
logcat) echo 'fixture'; sleep 5 ;;
shell) case "$4" in getprop|setprop) exit 0 ;; *) printf 'cpu0=1000\\npss_kb=222\\nthermal_status=1\\n' ;; esac ;;
esac
''')
    adb.chmod(0o755)
    out = path / 'capture'
    cmd = ['python3', str(script), '--adb', str(adb), '--output', str(out), '--duration', '1', '--interval', '1']
    result = subprocess.run(cmd, input='piped phase\n', text=True, capture_output=True, timeout=15)
    assert result.returncode == 2 and 'no native frame samples' in result.stderr
    data = json.loads((out / 'capture.json').read_text())
    assert data['serial'] == 'serial1' and data['records'][0]['metrics']['mem_pss_kb'] == 222
    assert any(r.get('label') == 'piped phase' for r in data['records'])
    assert not data['frames'] and 'INCOMPLETE' in (out / 'report.html').read_text()
    assert not (out / '.capture-active').exists()
    assert subprocess.run(cmd, capture_output=True).returncode != 0
print('PASS: native frame parsing, phase markers, missing-frame rejection and output preservation')
