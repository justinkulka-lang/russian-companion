#!/usr/bin/env python3
"""T21-FIX-B (D90, D97b): bring app/src/test/resources/unit17-fact-dispositions.json in line with the T21-FIX-B pack.

catalog/build_unit17_fact_resources.py no longer regenerates the committed file: AF-1b (a2a3eab2) edited it after the four
quarter-hour items were retired (currentOwnerId). This script therefore updates the committed file in place and
deterministically, and changes only what the T21-FIX-B retirements require:
- every disposition whose owner was retired (T21-26 u17-i-calendar-date-2; T21-30 u17-g-clock-0, u17-i-clock-1/2) becomes
  REMOVE with an OWNER_ACCEPTED reason and "ownerRetired": true;
- the assembled-date sentence of the date remediation ("means 15 May 1996.") becomes REMOVE (T21-26);
- the totals are recounted, and marker reviews whose marker left the pack are dropped. A marker that needs a new review stops
  the script, since reviews cite frozen lines that must be checked by hand.
Run with python3 -I after apply_t21_fix_b.py. Running it twice changes nothing.
"""
from __future__ import annotations

import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "catalog"))
from curriculum_storage import loads  # noqa: E402

PACK = ROOT / "app/src/main/assets/content/v2-curriculum.json"
DISPOSITIONS = ROOT / "app/src/test/resources/unit17-fact-dispositions.json"
DATE_REASON = ("T21-FIX-B (D90, T21-26; OWNER_ACCEPTED): the date 15 May 1996 was assembled from separately sourced parts, so "
               "u17-i-calendar-date-2 is retired and this sentence leaves the date remediation; 28 августа 2017 г. stays.")
CLOCK_REASON = ("T21-FIX-B (D90, T21-30; OWNER_ACCEPTED): the unplaced clock-question item was unreachable and uncounted; it is "
                "retired with its sentences.")
RETIRED = {"u17-i-calendar-date-2": DATE_REASON, "u17-g-clock-0": CLOCK_REASON, "u17-i-clock-1": CLOCK_REASON,
           "u17-i-clock-2": CLOCK_REASON}
DATE_REMEDIATION = ("u17-st-rem-calendar-date", "means 15 May 1996.")


def main() -> None:
    pack = loads(PACK.read_text(encoding="utf-8"))
    items = {item["id"]: item for item in pack["items"]}
    unit = next(u for u in pack["units"] if u["number"] == 17)
    owners = {i: item for i, item in items.items() if item["objectiveId"].startswith("obj-u17-")}
    owners.update({step["id"]: step for session in unit["sessions"] for step in session["steps"]})
    for identity in RETIRED:
        if identity in items:
            raise SystemExit(f"{identity} is still in the pack")
    data = json.loads(DISPOSITIONS.read_text(encoding="utf-8"))
    for entry in data["entries"]:
        owner = entry["ownerId"]
        if owner in RETIRED or (owner, entry["baselineSentence"]) == DATE_REMEDIATION:
            reason = RETIRED.get(owner, DATE_REASON)
            entry.pop("currentSentence", None)
            entry.update(disposition="REMOVE", sourceRecordIds=[], reason=reason)
            if owner in RETIRED:
                entry["ownerRetired"] = True
            # keep the key order of the other entries: ownerRetired before sourceRecordIds
            entry_order = [k for k in entry if k not in ("ownerRetired", "sourceRecordIds", "reason")]
            ordered = {k: entry[k] for k in entry_order}
            if "ownerRetired" in entry:
                ordered["ownerRetired"] = True
            ordered["sourceRecordIds"] = entry["sourceRecordIds"]
            ordered["reason"] = entry["reason"]
            entry.clear()
            entry.update(ordered)
    totals = {}
    for entry in data["entries"]:
        totals[entry["disposition"]] = totals.get(entry["disposition"], 0) + 1
    data["totals"] = {key: totals[key] for key in ("MARK", "REWORD", "REMOVE") if key in totals}
    needed = {(owner, fact) for owner, host in owners.items() for fact in host.get("russianFacts") or []
              if not re.search("[Ѐ-ӿ]", fact)}
    reviews = [review for review in data["markerReviews"] if (review["ownerId"], review["sentence"]) in needed]
    missing = needed - {(review["ownerId"], review["sentence"]) for review in reviews}
    if missing:
        raise SystemExit(f"markers without a review: {sorted(missing)}")
    dropped = len(data["markerReviews"]) - len(reviews)
    data["markerReviews"] = reviews
    DISPOSITIONS.write_text(json.dumps(data, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
    print(f"dispositions {data['totals']}; marker reviews {len(reviews)} ({dropped} dropped)")


if __name__ == "__main__":
    main()
