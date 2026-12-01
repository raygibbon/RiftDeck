#!/usr/bin/env python3
"""Stage a checksum-identified dependency and invalidate its old build cache."""
import hashlib
from pathlib import Path
import subprocess
import sys
import tempfile
import shutil

archive, expected, source, build = Path(sys.argv[1]), sys.argv[2], Path(sys.argv[3]), Path(sys.argv[4])
hash_value = hashlib.sha256()
with archive.open('rb') as f:
    for chunk in iter(lambda: f.read(1024 * 1024), b''):
        hash_value.update(chunk)
if hash_value.hexdigest() != expected:
    sys.exit('Dependency archive checksum mismatch: ' + str(archive))
marker = source / '.riftdeck-extracted'
if marker.is_file() and marker.read_text().strip() == expected:
    print('Dependency snapshot unchanged: ' + source.name)
    sys.exit(0)
source.parent.mkdir(parents=True, exist_ok=True)
tmp = Path(tempfile.mkdtemp(prefix='.' + source.name + '-', dir=source.parent))
try:
    subprocess.run(['tar', '-xzf', str(archive.resolve()), '-C', str(tmp), '--strip-components=1'], check=True)
    (tmp / '.riftdeck-extracted').write_text(expected + '\n')
    for old in (source, build):
        if old.exists() or old.is_symlink():
            n = 1
            while old.with_name(old.name + '.previous-' + str(n)).exists():
                n += 1
            old.rename(old.with_name(old.name + '.previous-' + str(n)))
    tmp.rename(source)
    print('Staged dependency: ' + source.name + ' ' + expected)
finally:
    if tmp.exists():
        shutil.rmtree(tmp)
