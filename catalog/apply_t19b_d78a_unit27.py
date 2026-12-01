#!/usr/bin/env python3
"""T19b (D78a): finish Unit 27 English-claim removal and content-audit rewrite.

- REMOVE unsupported English linguistic claims (passive-discussion / we-subject /
  infinitive phrases). Do not reword them into other claims.
- For every Unit 27 teaching/remediation/feedback text this script changes: do NOT
  edit existing research-note-bound prov-ca-* records. Retire CA records whose
  shipped text no longer appears in the pack, and add prov-ca-t19b-* coverage
  whose shipped text equals the new card text (T18a-1 / T18b pattern).
- Keep C14–C16 live claims untouched. Keep A2-23 at >=20 checked / >=30% typed.
"""
from __future__ import annotations

import copy
import hashlib
import json
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from curriculum_storage import dumps, loads

ROOT = Path(__file__).resolve().parents[1]
ASSET = ROOT / "app/src/main/assets/content/v2-curriculum.json"
TASK, DATE = "T19b", "2026-11-30"
UNIT = 27

REMOVED_PHRASES = [
    "being discussed identifies a passive description of something affected by discussion",
    "we leave identifies a finite first-person plural action with a we subject",
    "to leave identifies an infinitive meaning without a stated we subject",
    "to discuss identifies an infinitive meaning rather than a passive description",
    "A passive description of something affected by discussion fits the shown form.",
    "A passive description of something affected by discussion is a different reading.",
    "A finite first-person plural action with a we subject is a different reading.",
    "A finite first-person plural action with a we subject fits that parenthetical.",
    "An infinitive meaning rather than a passive description is a different reading.",
    "An infinitive meaning without a stated we subject is a different reading.",
    "An infinitive meaning without a stated we subject fits that parenthetical.",
    "we leave identifies a finite first-person plural action with a we subject, a different action or grammatical function.",
    "to discuss identifies an infinitive meaning rather than a passive description, a different action or grammatical function.",
    "being discussed identifies a passive description of something affected by discussion, a different action or grammatical function.",
    "to leave identifies an infinitive meaning without a stated we subject, a different action or grammatical function.",
    "The option to discuss is an infinitive meaning rather than the checked passive description.",
]


def sha(text: str) -> str:
    return hashlib.sha256(text.encode("utf-8")).hexdigest()


def learner_blob(pack: dict) -> str:
    parts: list[str] = []

    def walk(obj) -> None:
        if isinstance(obj, dict):
            for value in obj.values():
                walk(value)
        elif isinstance(obj, list):
            for value in obj:
                walk(value)
        elif isinstance(obj, str):
            parts.append(obj)

    unit = next(u for u in pack["units"] if u["number"] == UNIT)
    walk(unit)
    for item in pack["items"]:
        if str(item.get("objectiveId", "")).startswith("obj-u27"):
            walk(item)
    for example in pack["examples"]:
        if str(example.get("objectiveId", "")).startswith("obj-u27"):
            walk(example)
    for ref in pack["references"]:
        if ref.get("introducedInUnit") == UNIT:
            walk(ref)
    return "\n".join(parts)


def coverage(pack: dict, records: dict, objective: str, key: str, text: str, template: dict) -> None:
    if not text or text in {r.get("shippedText") for r in pack["provenanceRecords"] if r.get("unitNumber") == UNIT}:
        return
    item_id = f"prov-ca-t19b-{key}"
    # Stable short ids when the key is long.
    if len(item_id) > 80:
        item_id = f"prov-ca-t19b-{sha(key)[:16]}"
    if item_id in records:
        # Already present with same text: nothing to do; different text is a conflict.
        if records[item_id].get("shippedText") == text:
            return
        item_id = f"prov-ca-t19b-{sha(key + text)[:16]}"
    note = (
        f"New English wording authored on {DATE} ({TASK}); it did not exist before that date. "
        "It covers the wording only; Russian facts are cited from frozen source records. "
        "2026-10-08 is the date of the reused research context only."
    )
    record = copy.deepcopy(template)
    record["synthesis"] = {
        "bibliography": note,
        "authorshipDeclaration": note + f' New text: "{text}"',
        "objectiveOrClaimBinding": f"{objective}:{key}",
        "sourceDateOrVersion": "2026-10-08",
    }
    original = note + "\n" + text
    record.update(
        {
            "itemId": item_id,
            "unitNumber": UNIT,
            "objectiveId": objective,
            "sourceRecordId": f"ca-coverage:{objective}:{key}",
            "shippedText": text,
            "originalSourceText": original,
            "sourceHash": sha(original),
            "contentHash": sha(text),
            "attribution": (
                "Russian Companion content-audit research synthesis, content-audit-2026-10-08; "
                f"this record's English text is new, authored {DATE} for {TASK}."
            ),
            "sourceId": "src-content-audit-research",
            "transformation": "content-audit research synthesis",
            "sourceRevision": "content-audit-2026-10-08",
        }
    )
    record.pop("originalSourceTextRef", None)
    record.pop("audioAssetId", None)
    pack["provenanceRecords"].append(record)
    records[item_id] = record


def main() -> None:
    pack = loads(ASSET.read_text(encoding="utf-8"))
    unit = next(u for u in pack["units"] if u["number"] == UNIT)
    steps = {st["id"]: st for se in unit["sessions"] for st in se["steps"]}
    items = {i["id"]: i for i in pack["items"]}
    records = {r["itemId"]: r for r in pack["provenanceRecords"]}
    template = records["prov-t15an1-u6-possessive-our-your"]
    removed_found: list[str] = []

    def track_removed(old: str, new: str) -> None:
        for phrase in REMOVED_PHRASES:
            if phrase in old and phrase not in new:
                if phrase not in removed_found:
                    removed_found.append(phrase)

    # --- Present-passive teaching: drop the unsupported infinitive claim; keep options named. ---
    teach1_id = "u27-st-teach-present-passive-1"
    teach2_id = "u27-st-teach-present-passive-2"
    old_teach1 = steps[teach1_id]["body"]
    new_teach1 = old_teach1.replace(
        " The option to discuss is an infinitive meaning rather than the checked passive description.",
        " Choose being discussed for the checked form, not we leave or to discuss.",
    )
    if new_teach1 == old_teach1 and "infinitive meaning rather than the checked passive description" in old_teach1:
        raise SystemExit("teach1 claim rewrite missed")
    track_removed(old_teach1, new_teach1)
    steps[teach1_id]["body"] = new_teach1
    # Remediation must equal teaching cards joined (Unit27RemainingInstructionTest).
    rem_id = "u27-st-rem-present-passive"
    new_rem = steps[teach1_id]["body"] + "\n\n" + steps[teach2_id]["body"]
    track_removed(steps[rem_id]["body"], new_rem)
    steps[rem_id]["body"] = new_rem

    # --- Present-passive item feedback / rationales / assessment: label-only, no claims. ---
    item_updates = {
        "u27-g-present-passive-0": {
            "feedback": (
                "The listed gloss is being discussed or able to be discussed. That is the label kept here.\n"
                "Choose being discussed. Do not choose we leave or to discuss."
            ),
            "rationales": [
                "",
                "we leave is not the gloss kept here.",
                "to discuss is not the gloss kept here.",
            ],
            "why": "being discussed or able to be discussed is the gloss kept with the shown form.",
            "diff": [
                "",
                "we leave is not that gloss.",
                "to discuss is not that gloss.",
            ],
        },
        "u27-i-present-passive-1": {
            "feedback": (
                "The parenthetical after the shown form is (we leave). That is the label kept here.\n"
                "Choose we leave. Do not choose being discussed or to leave."
            ),
            "rationales": [
                "",
                "being discussed is not the parenthetical kept here.",
                "to leave is not the parenthetical kept here.",
            ],
            "why": "Keep the parenthetical (we leave) – that label matches the shown form.",
            "diff": [
                "",
                "being discussed is not that parenthetical.",
                "to leave is not that parenthetical.",
            ],
        },
        "u27-i-present-passive-2": {
            "feedback": (
                "The parenthetical after the shown form is (to leave). That is the label kept here.\n"
                "Choose to leave. Do not choose we leave or being discussed."
            ),
            "rationales": [
                "",
                "we leave is not the parenthetical kept here.",
                "being discussed is not the parenthetical kept here.",
            ],
            "why": "Keep the parenthetical (to leave) – that label matches the shown form.",
            "diff": [
                "",
                "we leave is not that parenthetical.",
                "being discussed is not that parenthetical.",
            ],
        },
    }
    for item_id, upd in item_updates.items():
        item = items[item_id]
        track_removed(item.get("feedback") or "", upd["feedback"])
        item["feedback"] = upd["feedback"]
        old_rats = item.get("distractorRationales") or []
        for old, new in zip(old_rats, upd["rationales"]):
            track_removed(old, new)
        item["distractorRationales"] = upd["rationales"]
        assess = item.setdefault("assessment", {})
        track_removed(assess.get("whyAnswerDemonstratesObjective") or "", upd["why"])
        assess["whyAnswerDemonstratesObjective"] = upd["why"]
        old_diff = assess.get("distractorDifference") or []
        for old, new in zip(old_diff, upd["diff"]):
            track_removed(old, new)
        assess["distractorDifference"] = upd["diff"]

    # Sanity: no removed claim strings remain in Unit 27 learner fields we touch.
    blob_after_edit = learner_blob(pack)
    still = [p for p in REMOVED_PHRASES if p in blob_after_edit]
    if still:
        raise SystemExit(f"claims still present after rewrite: {still}")

    # --- D78a: retire CA records whose shipped text no longer appears; do not edit them. ---
    blob = learner_blob(pack)
    kept = []
    retired = 0
    for record in pack["provenanceRecords"]:
        if record.get("unitNumber") != UNIT or record.get("sourceId") != "src-content-audit-research":
            kept.append(record)
            continue
        shipped = record.get("shippedText") or ""
        if shipped and shipped not in blob:
            retired += 1
            continue
        kept.append(record)
    pack["provenanceRecords"] = kept
    records = {r["itemId"]: r for r in pack["provenanceRecords"]}

    # --- Add coverage for changed FULL-mode hosts and rewritten learner fields. ---
    cover_targets = [
        ("obj-u27-present-passive", f"{teach1_id}-body", steps[teach1_id]["body"]),
        ("obj-u27-present-passive", f"{rem_id}-body", steps[rem_id]["body"]),
    ]
    for item_id, upd in item_updates.items():
        cover_targets.append(("obj-u27-present-passive", f"{item_id}-feedback", upd["feedback"]))
        cover_targets.append(("obj-u27-present-passive", f"{item_id}-why", upd["why"]))
        for idx, text in enumerate(upd["diff"]):
            if text:
                cover_targets.append(("obj-u27-present-passive", f"{item_id}-diff{idx}", text))
        for idx, text in enumerate(upd["rationales"]):
            if text:
                cover_targets.append(("obj-u27-present-passive", f"{item_id}-rat{idx}", text))

    for objective, key, text in cover_targets:
        coverage(pack, records, objective, key, text, template)

    ASSET.write_text(dumps(pack), encoding="utf-8")
    remaining = sum(
        1
        for r in pack["provenanceRecords"]
        if r.get("itemId", "").startswith("prov-ca-u27-remaining-")
    )
    past = sum(
        1
        for r in pack["provenanceRecords"]
        if r.get("itemId", "").startswith("prov-ca-u27-past-")
    )
    print("removed_phrases:")
    for phrase in removed_found:
        print(f"  - {phrase}")
    print(f"retired_ca_records={retired}")
    print(f"prov-ca-u27-remaining count={remaining}")
    print(f"prov-ca-u27-past count={past}")
    print(f"wrote {ASSET.relative_to(ROOT)} sha256={sha(ASSET.read_text(encoding='utf-8'))}")


if __name__ == "__main__":
    main()
