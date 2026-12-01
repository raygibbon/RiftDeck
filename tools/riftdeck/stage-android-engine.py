#!/usr/bin/env python3
"""Snapshot the checkout for Android, applying the ordered Android patch series."""
import hashlib
import filecmp
import os
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile

root = Path(sys.argv[1]).resolve()
work = Path(sys.argv[2]).resolve()
stage = work / 'engine-stage'
build = work / 'build' / 'engine-android'
free_build = work / 'build' / 'engine-android-free'
# Include tracked checkout contents and new, non-ignored engine files. A deleted
# tracked file is intentionally absent, as it is in the source being built.
tracked = subprocess.check_output(['git', '-C', str(root), 'ls-files', '-z', '--cached', '--others', '--exclude-standard'])
paths = sorted(set(os.fsdecode(p) for p in tracked.split(b'\0') if p))
patches = sorted((root / 'patches/android').glob('*.patch'))
if not patches:
    sys.exit('No Android patches found')
work.mkdir(parents=True, exist_ok=True)
tmp = Path(tempfile.mkdtemp(prefix='.engine-stage-', dir=work))

def same_tree(expected, actual):
    """Compare the patched snapshot with the stage, excluding its marker."""
    def entries(directory):
        return {p.relative_to(directory) for p in directory.rglob('*')
                if p.relative_to(directory) != Path('.riftdeck-staged')}
    expected_entries, actual_entries = entries(expected), entries(actual)
    if expected_entries != actual_entries:
        return False
    for relative in expected_entries:
        left, right = expected / relative, actual / relative
        if left.is_symlink() or right.is_symlink():
            if not (left.is_symlink() and right.is_symlink() and
                    os.readlink(left) == os.readlink(right)):
                return False
        elif left.is_dir() and right.is_dir():
            continue
        elif left.is_file() and right.is_file():
            if bool(left.stat().st_mode & 0o111) != bool(right.stat().st_mode & 0o111) or not filecmp.cmp(left, right, shallow=False):
                return False
        else:
            return False
    return True

try:
    digest = hashlib.sha256()
    for name in paths:
        src = root / name
        if not src.is_file() and not src.is_symlink():
            continue
        dst = tmp / name
        dst.parent.mkdir(parents=True, exist_ok=True)
        digest.update(os.fsencode(name) + b'\0')
        if src.is_symlink():
            target = os.readlink(src)
            digest.update(b'L' + os.fsencode(target) + b'\0')
            dst.symlink_to(target)
        else:
            data = src.read_bytes()
            digest.update(b'F' + len(data).to_bytes(8, 'big') + data)
            digest.update(bytes([bool(src.stat().st_mode & 0o111)]))
            # Hash and write the same bytes, even if the checkout changes mid-copy.
            dst.write_bytes(data)
            shutil.copystat(src, dst)
    key = digest.hexdigest()
    marker = stage / '.riftdeck-staged'
    for patch in patches:
        subprocess.run(['patch', '--batch', '--forward', '-d', str(tmp), '-p1', '-i', str(tmp / patch.relative_to(root))], check=True)
    if marker.is_file() and marker.read_text().strip() == key and same_tree(tmp, stage):
        print('Android source snapshot unchanged: ' + key)
    else:
        (tmp / '.riftdeck-staged').write_text(key + '\n')
        # Preserve old generated trees rather than deleting potentially valuable data.
        for old in (stage, build, free_build):
            if old.exists() or old.is_symlink():
                n = 1
                while old.with_name(old.name + '.previous-' + str(n)).exists():
                    n += 1
                old.rename(old.with_name(old.name + '.previous-' + str(n)))
        tmp.rename(stage)
        print('Android source snapshot: ' + key)
finally:
    if tmp.exists():
        shutil.rmtree(tmp)
