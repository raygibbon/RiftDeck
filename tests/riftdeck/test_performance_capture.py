#!/usr/bin/env python3
import importlib.util
import json
from pathlib import Path
import subprocess
import tempfile

root = Path(__file__).resolve().parents[2]
script = root / 'tools/riftdeck/capture-android-performance.py'
spec = importlib.util.spec_from_file_location('capture', script)
capture = importlib.util.module_from_spec(spec)
spec.loader.exec_module(capture)
parsed = capture.parse_sys('cpu0=1200000\ncpu1=denied\npss_kb=1234\nthermal_status=2\ngpu_gpuclk=800000\n')
assert parsed['cpu_frequency_khz'] == {'cpu0': 1200000}
assert parsed['mem_pss_kb'] == 1234 and parsed['thermal_status'] == '2'
assert capture.parse_sys('')['mem_pss_kb'] is None
with tempfile.TemporaryDirectory() as temp:
    path = Path(temp)
    adb = path / 'adb'
    adb.write_text('''#!/bin/sh
if [ "$1" = devices ]; then printf 'List of devices attached\\nserial1\\tdevice\\n'; exit; fi
case "$3" in
logcat) echo 'fixture'; sleep 5 ;;
shell) printf 'cpu0=1000\\npss_kb=222\\nthermal_status=1\\n' ;;
esac
''')
    adb.chmod(0o755)
    out = path / 'capture'
    cmd = ['python3', str(script), '--adb', str(adb), '--output', str(out), '--duration', '1', '--interval', '1']
    subprocess.run(cmd, check=True, stdout=subprocess.DEVNULL, timeout=15)
    data = json.loads((out / 'capture.json').read_text())
    assert data['serial'] == 'serial1' and data['records'][0]['metrics']['mem_pss_kb'] == 222
    assert 'engine_frame_times' in data['unavailable']
    assert (out / 'samples.csv').is_file() and (out / 'report.html').is_file()
    assert subprocess.run(cmd, capture_output=True).returncode != 0
    missing = path / 'missing'
    assert subprocess.run(cmd[:-4] + ['--duration', '0', '--interval', '1'], capture_output=True).returncode != 0
print('PASS: Android capture device selection, unavailable metrics and output preservation')
