#!/usr/bin/env python3
"""T19f-1 Block 6 close-out: clear remaining Units 29-30 widened A2-26 hits.

Mechanical plain-English scrub of provenance/assessment framing so Units 1-30
can block with no exceptions. D78a: retire stale content-audit rows; add
prov-ca-t19f-* coverage. Do not edit research-note-bound CA records in place.
Do not compose or edit Russian.
"""
from __future__ import annotations

import copy
import hashlib
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from curriculum_storage import dumps, loads

ROOT = Path(__file__).resolve().parents[1]
ASSET = ROOT / "app/src/main/assets/content/v2-curriculum.json"
TASK, DATE = "T19f", "2026-12-01"
UNITS = {29, 30}


def sha(text: str) -> str:
    return hashlib.sha256(text.encode("utf-8")).hexdigest()


def voice(text: str) -> str:
    if not text:
        return text
    out = text
    replacements = [
        ("Which admitted English label", "Which English label"),
        ("Which admitted English gloss", "Which English gloss"),
        ("Which admitted phrase", "Which phrase"),
        ("Which English description identifies the bookish option in this admitted pair?",
         "Which English description identifies the bookish option in this pair?"),
        ("Which English description identifies the ordinary option in this admitted pair?",
         "Which English description identifies the ordinary option in this pair?"),
        ("Which English description identifies a passive participle that is outside this admitted pair?",
         "Which English description identifies a passive participle that is outside this pair?"),
        ("Which English description states the limit of this admitted pair?",
         "Which English description states the limit of this pair?"),
        ("Review the admitted address marks", "Review the address marks"),
        ("Classify the shown form by its admitted category", "Classify the shown form by its category"),
        ("Classify the shown line by its admitted use", "Classify the shown line by its use"),
        ("Answer from the admitted capstone story", "Answer from the capstone story"),
        ("Use the dictionary entry", "Use the listed sense for the shown form"),
        ("Which English sense does the entry give for this inflected furniture form?",
         "Which English sense fits this inflected furniture form?"),
        ("The frozen line says ", ""),
        ("The frozen line writes ", ""),
        ("The frozen line gives ", ""),
        ("The frozen line uses ", ""),
        ("the frozen line says ", ""),
        ("the frozen line writes ", ""),
        ("the frozen line gives ", ""),
        ("the frozen line uses ", ""),
        ("The source says ", ""),
        ("The source states ", ""),
        ("the source says ", ""),
        ("the source states ", ""),
        ("the source gives ", ""),
        ("Optional source wording only; ", "Optional wording only; "),
        ("In this retained source comparison ", "In this comparison "),
        ("Review the complete retained-example contrast", "Review the complete teaching contrast"),
        ("The retained ", "The "),
        ("the retained ", "the "),
        ("retained ", ""),
        ("Retained ", ""),
        ("admitted ", ""),
        ("Admitted ", ""),
        ("frozen ", ""),
        ("Frozen ", ""),
        ("the frozen ", "the "),
        ("The frozen ", "The "),
        ("does not demonstrate", "does not practise"),
        ("Living gives the lexical meaning, rather than the requested present or past time classification.",
         "Living gives the lexical meaning, rather than a present or past time classification."),
        ("rather than the requested present or past time classification",
         "rather than a present or past time classification"),
        ("Proposed Unit 29 uses admitted active lines, the frozen participial-phrase punctuation rule, the sho",
         "Proposed Unit 29 uses active lines, the participial-phrase punctuation rule, the sho"),
    ]
    for old, new in replacements:
        out = out.replace(old, new)
    # Orient bodies that still open with governance framing.
    out = re.sub(
        r"^Proposed Unit 29 uses admitted active lines, the frozen participial-phrase punctuation rule,",
        "Proposed Unit 29 uses active lines, the participial-phrase punctuation rule,",
        out,
    )
    out = re.sub(
        r"\bthe two-entry dictionary task is implemented and review-pending\b",
        "the two-entry dictionary task is a short sense-matching practice",
        out,
        flags=re.I,
    )
    out = re.sub(r" {2,}", " ", out)
    out = re.sub(r"\.(\s*\.)+", ".", out)
    return out.strip()


def coverage(pack: dict, records: dict, unit: int, objective: str, key: str, text: str, template: dict) -> None:
    if not text or any(r.get("shippedText") == text and r.get("unitNumber") == unit for r in pack["provenanceRecords"]):
        return
    item_id = f"prov-ca-t19f-u{unit}-{key}"
    if len(item_id) > 80:
        item_id = f"prov-ca-t19f-u{unit}-{sha(key)[:16]}"
    if item_id in records and records[item_id].get("shippedText") != text:
        item_id = f"prov-ca-t19f-u{unit}-{sha(key + text)[:16]}"
    if item_id in records:
        return
    note = (
        f"New English wording authored on {DATE} ({TASK}); it did not exist before that date. "
        "It covers the wording only; Russian facts are cited from frozen source records. "
        "2026-10-08 is the date of the reused research context only."
    )
    record = copy.deepcopy(template)
    record.update(
        {
            "itemId": item_id,
            "unitNumber": unit,
            "objectiveId": objective,
            "sourceRecordId": f"ca-coverage:{objective}:{sha(text)[:12]}",
            "shippedText": text,
            "originalSourceText": note + "\n" + text,
            "sourceHash": sha(note + "\n" + text),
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
    record["synthesis"] = {
        "bibliography": note,
        "authorshipDeclaration": note + f' New text: "{text}"',
        "objectiveOrClaimBinding": f"{objective}:{key}",
        "sourceDateOrVersion": "2026-10-08",
    }
    record.pop("originalSourceTextRef", None)
    record.pop("audioAssetId", None)
    pack["provenanceRecords"].append(record)
    records[item_id] = record


def learner_blob(pack: dict, unit_number: int) -> str:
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

    unit = next(u for u in pack["units"] if u["number"] == unit_number)
    walk(unit)
    prefix = f"obj-u{unit_number}"
    item_prefix = f"u{unit_number}-"
    for item in pack["items"]:
        if str(item.get("objectiveId", "")).startswith(prefix) or str(item.get("id", "")).startswith(item_prefix):
            walk(item)
    for example in pack["examples"]:
        if str(example.get("objectiveId", "")).startswith(prefix) or str(example.get("id", "")).startswith(f"ex-u{unit_number}"):
            walk(example)
    return "\n".join(parts)


def scrub_unit(pack: dict, unit_number: int, template: dict, records: dict) -> int:
    unit = next(u for u in pack["units"] if u["number"] == unit_number)
    changed = 0
    prefix = f"obj-u{unit_number}"

    def touch(objective: str, key: str, old: str, new: str) -> str:
        nonlocal changed
        if old == new:
            return old
        changed += 1
        coverage(pack, records, unit_number, objective, key, new, template)
        return new

    unit["topicSummary"] = touch(prefix, "topicSummary", unit.get("topicSummary") or "", voice(unit.get("topicSummary") or ""))
    unit["mappingNote"] = touch(prefix, "mappingNote", unit.get("mappingNote") or "", voice(unit.get("mappingNote") or ""))
    for objective in unit["objectives"]:
        objective["title"] = touch(objective["id"], "title", objective.get("title") or "", voice(objective.get("title") or ""))
    for session in unit["sessions"]:
        session["title"] = touch(prefix, f"{session['id']}-title", session.get("title") or "", voice(session.get("title") or ""))
        for step in session["steps"]:
            obj = prefix
            # Prefer an objective that owns this step when linked.
            for candidate in unit["objectives"]:
                if step["id"] in (candidate.get("instructionStepIds") or []) or step["id"] in (candidate.get("remediationStepIds") or []):
                    obj = candidate["id"]
                    break
            step["title"] = touch(obj, f"{step['id']}-title", step.get("title") or "", voice(step.get("title") or ""))
            step["body"] = touch(obj, f"{step['id']}-body", step.get("body") or "", voice(step.get("body") or ""))
            if step.get("bookDirection"):
                step["bookDirection"] = touch(obj, f"{step['id']}-book", step["bookDirection"], voice(step["bookDirection"]))

    # Keep rem bodies equal to joined teach cards where a rem step exists.
    for session in unit["sessions"]:
        teaches = [st for st in session["steps"] if st["kind"] == "TEACH"]
        rems = [st for st in session["steps"] if st["kind"] == "REMEDIATE"]
        if teaches and rems:
            joined = "\n\n".join(t["body"] for t in teaches)
            rem = rems[0]
            if rem["body"] != joined:
                rem["body"] = joined
                changed += 1
                coverage(pack, records, unit_number, prefix, f"{rem['id']}-body", joined, template)

    for item in pack["items"]:
        if not (str(item.get("objectiveId", "")).startswith(prefix) or str(item.get("id", "")).startswith(f"u{unit_number}-")):
            continue
        obj = item.get("objectiveId") or prefix
        for field in ("prompt", "feedback"):
            old = item.get(field) or ""
            new = voice(old)
            item[field] = touch(obj, f"{item['id']}-{field}", old, new)
        if item.get("options"):
            item["options"] = [voice(o) for o in item["options"]]
        if item.get("distractorRationales") is not None:
            new_rats = [voice(r) if r else r for r in item["distractorRationales"]]
            for idx, (old, new) in enumerate(zip(item["distractorRationales"], new_rats)):
                if old != new and new:
                    coverage(pack, records, unit_number, obj, f"{item['id']}-rat{idx}", new, template)
                    changed += 1
            item["distractorRationales"] = new_rats
        assess = item.get("assessment")
        if isinstance(assess, dict):
            for field in ("whyAnswerDemonstratesObjective",):
                old = assess.get(field) or ""
                new = voice(old)
                assess[field] = touch(obj, f"{item['id']}-{field}", old, new)
            if assess.get("distractorDifference") is not None:
                new_diff = [voice(x) if x else x for x in assess["distractorDifference"]]
                for idx, (old, new) in enumerate(zip(assess["distractorDifference"], new_diff)):
                    if old != new and new:
                        coverage(pack, records, unit_number, obj, f"{item['id']}-diff{idx}", new, template)
                        changed += 1
                assess["distractorDifference"] = new_diff
    return changed


def main() -> None:
    pack = loads(ASSET.read_text(encoding="utf-8"))
    records = {r["itemId"]: r for r in pack["provenanceRecords"]}
    template = records["prov-t15an1-u6-possessive-our-your"]
    total = 0
    for unit_number in sorted(UNITS):
        total += scrub_unit(pack, unit_number, template, records)

    # D78a retire stale CA for units 29-30 only.
    retired = 0
    kept = []
    blobs = {n: learner_blob(pack, n) for n in UNITS}
    for record in pack["provenanceRecords"]:
        unit_number = record.get("unitNumber")
        if unit_number not in UNITS or record.get("sourceId") != "src-content-audit-research":
            kept.append(record)
            continue
        shipped = record.get("shippedText") or ""
        if shipped and shipped not in blobs[unit_number]:
            retired += 1
            continue
        kept.append(record)
    pack["provenanceRecords"] = kept

    ASSET.write_text(dumps(pack), encoding="utf-8")
    t19f = sum(1 for r in pack["provenanceRecords"] if str(r.get("itemId", "")).startswith("prov-ca-t19f-"))
    print(f"changed_approx={total}")
    print(f"retired_ca_records={retired}")
    print(f"prov-ca-t19f count={t19f}")
    print(f"wrote {ASSET.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
