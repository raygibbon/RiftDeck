#!/usr/bin/env python3
"""Check that launcher layout tokens and native CVAR names/defaults agree."""
from pathlib import Path
import re
root = Path(__file__).resolve().parents[2]
native = (root / 'src/riftdeck/rift_touch.cpp').read_text()
java = (root / 'android/app/src/main/java/org/riftdeck/app/TouchLayout.java').read_text()
view = (root / 'android/app/src/main/java/org/riftdeck/app/TouchLayoutView.java').read_text()
roles = re.findall(r'TOUCH_POSITION\((\w+),\s*([.\d]+)f,\s*([.\d]+)f\)', native)
names = re.search(r'NAMES = \{([^}]+)\}', java).group(1)
java_names = re.findall(r'"(\w+)"', names)
def values(name):
    text = re.search(name + r' = \{([^}]+)\}', java).group(1)
    return [int(x.strip()) for x in text.split(',')]
assert [x[0] for x in roles] == java_names
assert [round(float(x[1]) * 1000) for x in roles] == values('DEFAULT_X')
assert [round(float(x[2]) * 1000) for x in roles] == values('DEFAULT_Y')
layout = re.search(r'g_layout\[NUM_ROLES\] = \{(.*?)\n\};', native, re.S).group(1)
radii = [float(x) for x in re.findall(r'\{0\.\d+f,\s*0\.\d+f,\s*(0\.\d+)f', layout)]
preview = re.search(r'RADII = \{([^}]+)\}', view).group(1)
assert radii == [float(x.strip().removesuffix('f')) for x in preview.split(',')]
print('PASS: launcher and native touch layout contract')
