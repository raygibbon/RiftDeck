#!/usr/bin/env python3
"""Verify output-cache hits and rebuild triggers."""

from pathlib import Path
import subprocess
import tempfile


helper = Path(__file__).resolve().parents[2] / "tools/riftdeck/cache-output.py"
with tempfile.TemporaryDirectory() as directory:
    root = Path(directory)
    stamp = root / "cache/output.json"
    output = root / "libvpx.a"
    output.write_bytes(b"archive bytes")
    archive_tool = root / "archive-tool"
    archive_tool.write_text("#!/bin/sh\nprintf 'member\\n'\n")
    archive_tool.chmod(0o755)

    def run(mode, fingerprint="fingerprint"):
        return subprocess.run(
            [
                "python3",
                str(helper),
                mode,
                str(stamp),
                fingerprint,
                str(output),
                str(archive_tool),
            ],
            capture_output=True,
            text=True,
        )

    assert run("record").returncode == 0
    assert run("check").returncode == 0
    assert run("check", "changed-inputs").returncode == 1
    stamp.write_text("[]")
    assert run("check").returncode == 1
    assert run("record").returncode == 0
    output.write_bytes(b"corrupted archive")
    assert run("check").returncode == 1
    assert run("record").returncode == 0
    archive_tool.write_text("#!/bin/sh\nexit 1\n")
    assert run("check").returncode == 1

print("PASS: dependency output fingerprints and corruption detection")
