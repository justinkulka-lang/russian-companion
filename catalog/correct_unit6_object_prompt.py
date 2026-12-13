"""Correct the single reversed guided question on the PR 84 curriculum baseline.

Run with python3 -I catalog/correct_unit6_object_prompt.py. The historical one-shot
transformers and their input hashes stay reproducible. Only an English prompt
changes. All sourced forms, answers and evidence stay byte-for-byte intact.
"""
import hashlib
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSET = ROOT / "app/src/main/assets/content/v2-curriculum.json"
BASELINE = "28f29c4c01da5bbdddc2307b4fc8bb7f09d0cb4454cd4c179c5dfd10cfd8f088"
OLD = "Which sentence moves the object after the verb?"
NEW = "Which sentence moves the object before the verb?"


def main():
    raw = ASSET.read_bytes()
    pack = json.loads(raw)
    item, = (q for q in pack["items"] if q["id"] == "u6-g-object-0")
    if item["prompt"] == NEW:
        return
    if hashlib.sha256(raw).hexdigest() != BASELINE or item["prompt"] != OLD:
        raise SystemExit("Unexpected input curriculum or prompt")
    item["prompt"] = NEW
    result = (json.dumps(pack, ensure_ascii=False, separators=(",", ":")) + "\n").encode()
    if result != raw.replace(OLD.encode(), NEW.encode(), 1):
        raise SystemExit("Refusing unrelated curriculum changes")
    ASSET.write_bytes(result)
    print("Revalidate and pin", hashlib.sha256(result).hexdigest())


if __name__ == "__main__":
    main()
