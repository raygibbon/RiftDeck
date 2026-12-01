#!/usr/bin/env python3
"""Exercise snapshot cache invalidation without an Android toolchain."""
import pathlib
import subprocess
import tempfile

helper = pathlib.Path(__file__).resolve().parents[2] / 'tools/riftdeck/stage-android-engine.py'
with tempfile.TemporaryDirectory() as directory:
    base = pathlib.Path(directory)
    repo, work = base / 'repo', base / 'work'
    (repo / 'patches/android').mkdir(parents=True)
    (repo / 'src').mkdir()
    source = repo / 'src/engine.c'
    source.write_text('original\n')
    patch = repo / 'patches/android/0001.patch'
    patch.write_text('--- a/src/engine.c\n+++ b/src/engine.c\n@@ -1 +1 @@\n-original\n+patched\n')
    subprocess.run(['git', 'init', '-q', str(repo)], check=True)
    subprocess.run(['git', '-C', str(repo), 'add', '.'], check=True)
    def stage():
        subprocess.run(['python3', str(helper), str(repo), str(work)], check=True, stdout=subprocess.DEVNULL)
    stage()
    assert (work / 'engine-stage/src/engine.c').read_text() == 'patched\n'
    build = work / 'build/engine-android'
    build.mkdir(parents=True)
    (build / 'sentinel').write_text('preserve')
    stage()
    assert (build / 'sentinel').exists()
    (work / 'engine-stage/src/engine.c').write_text('tampered\n')
    stage()
    assert (work / 'engine-stage/src/engine.c').read_text() == 'patched\n'
    assert (work / 'build/engine-android.previous-1/sentinel').read_text() == 'preserve'
    build.mkdir(parents=True)
    (build / 'sentinel').write_text('preserve again')
    (repo / 'src/new.c').write_text('new source\n')
    free_build = work / 'build/engine-android-free'
    free_build.mkdir(parents=True)
    (free_build / 'sentinel').write_text('preserve free')
    stage()
    assert (work / 'build/engine-android-free.previous-1/sentinel').read_text() == 'preserve free'
    assert (work / 'engine-stage/src/new.c').read_text() == 'new source\n'
    assert (work / 'build/engine-android.previous-2/sentinel').read_text() == 'preserve again'
    patch.write_text(patch.read_text().replace('+patched', '+repatched'))
    stage()
    assert (work / 'engine-stage/src/engine.c').read_text() == 'repatched\n'
    print('PASS: source, stage tampering, untracked source, patch and build-cache invalidation')
