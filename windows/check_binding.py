"""Quick check for a workflow edit. Android's ReleaseSourceDigestTest remains authoritative."""
import hashlib
import json
from pathlib import Path
import re
import struct

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "app/src/main/java/dev/russiancompanion/release/ReleaseSourceDigest.kt"
CANDIDATE = ROOT / "release/acceptance/candidate.json"


def release_paths():
    # Use the production root list. The candidate and retained evidence are
    # outside those roots. Skip the same ignored cache files as the Kotlin code.
    declaration = SOURCE.read_text(encoding="utf-8").split("private val includedRoots = listOf(", 1)[1].split("\n)", 1)[0]
    roots = re.findall(r'^\s*"([^"]+)",', declaration, re.MULTILINE)
    if ".github/workflows" not in roots or "app/src/main" not in roots:
        raise ValueError("Unexpected release input list. Check ReleaseSourceDigest.kt.")
    paths = set()
    for name in roots:
        base = ROOT / name
        for item in ([base] if base.is_file() else base.rglob("*")):
            if not item.is_file():
                continue
            path = item.relative_to(ROOT).as_posix()
            if path.startswith("catalog/audio-cache/") or "__pycache__" in item.parts or path.endswith((".pyc", ".DS_Store")):
                continue
            paths.add(path)
    return sorted(paths, key=lambda s: s.encode("utf-16-be"))


def digest(paths):
    result = hashlib.sha256()
    for path in paths:
        for chunk in (path.encode("utf-8"), (ROOT / path).read_bytes()):
            result.update(struct.pack(">I", len(chunk)))
            result.update(chunk)
    return result.hexdigest()


if __name__ == "__main__":
    expected = json.loads(CANDIDATE.read_text(encoding="utf-8"))["sourceDigest"]
    inputs = release_paths()
    actual = digest(inputs)
    print(f"Release input digest {actual} across {len(inputs)} files")
    if expected != actual:
        # Help distinguish the first workflow addition from another source change.
        prior = digest(p for p in inputs if p != ".github/workflows/windows-pilot.yml")
        if prior == expected:
            print("The existing pin matches all inputs before adding the Windows workflow.")
        raise SystemExit(f"Candidate still records {expected}. Check the diff and refresh its sourceDigest.")
