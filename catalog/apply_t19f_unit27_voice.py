#!/usr/bin/env python3
"""T19f-1 (D78a): clear Unit 27 C17 learner-voice park.

Rewrite flagged teaching/remediation/check English in plain learner language.
Do NOT edit research-note-bound prov-ca-* records in place. Retire CA records
whose shipped text no longer appears, and add prov-ca-t19f-* coverage whose
shipped text equals the new card text (T18a-1 / T19b / T19e pattern).

Unsupported English linguistic claims without an admitted frozen record are
REMOVED (D70 / D78a), not rewritten into another unsupported claim.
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
UNIT = 27

# English claim about an alternate gloss reading: no frozen record is cited for
# teaching "able to be discussed" as a checked claim. REMOVE (D78a).
REMOVED_CLAIMS = [
    "The source also permits an able-to-be-discussed reading; the checked English option here is being discussed.",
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
        if str(item.get("objectiveId", "")).startswith("obj-u27") or str(item.get("id", "")).startswith("u27-"):
            walk(item)
    for example in pack["examples"]:
        if str(example.get("objectiveId", "")).startswith("obj-u27") or str(example.get("id", "")).startswith("ex-u27"):
            walk(example)
    for ref in pack["references"]:
        if ref.get("introducedInUnit") == UNIT or "u27" in str(ref.get("id", "")):
            walk(ref)
    return "\n".join(parts)


def coverage(pack: dict, records: dict, objective: str, key: str, text: str, template: dict) -> None:
    if not text or any(
        r.get("shippedText") == text and r.get("unitNumber") == UNIT for r in pack["provenanceRecords"]
    ):
        return
    item_id = f"prov-ca-t19f-{key}"
    if len(item_id) > 80:
        item_id = f"prov-ca-t19f-{sha(key)[:16]}"
    if item_id in records and records[item_id].get("shippedText") != text:
        item_id = f"prov-ca-t19f-{sha(key + text)[:16]}"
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
            "unitNumber": UNIT,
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


def main() -> None:
    pack = loads(ASSET.read_text(encoding="utf-8"))
    unit = next(u for u in pack["units"] if u["number"] == UNIT)
    steps = {st["id"]: st for se in unit["sessions"] for st in se["steps"]}
    items = {i["id"]: i for i in pack["items"]}
    records = {r["itemId"]: r for r in pack["provenanceRecords"]}
    template = records["prov-t15an1-u6-possessive-our-your"]
    changed: list[tuple[str, str, str]] = []

    def set_body(step_id: str, objective: str, body: str) -> None:
        old = steps[step_id]["body"]
        if old != body:
            steps[step_id]["body"] = body
            changed.append((objective, f"{step_id}-body", body))

    def set_title(step_id: str, objective: str, title: str) -> None:
        old = steps[step_id]["title"]
        if old != title:
            steps[step_id]["title"] = title
            changed.append((objective, f"{step_id}-title", title))

    # --- Orient / mapping: drop "not taught here" assessment commentary (D8). ---
    unit["mappingNote"] = (
        "Proposed Lesson 27. Observed structural scope: Participles: types and stress. "
        "Past passive formation and stress are the main lesson. Present passive is marked extra. "
        "Active participle formation stays outside this lesson. "
        "Mapping status is PENDING_CURRICULUM_REVIEWER."
    )
    changed.append(("obj-u27-passive", "mappingNote", unit["mappingNote"]))
    set_body(
        "u27-st-orient",
        "obj-u27-passive",
        "Read the past passive examples, practise the forms, and do Lesson 27 in your book. "
        "Present passive study is optional.",
    )

    # --- Past-passive teaching cards. ---
    teach3 = (
        "The meaning written belongs to напи́санный, not to the doing/making form сде́ланный or the killing form уби́тый. "
        "The meaning killed belongs to уби́тый, not to the other two actions. "
        "The short form напи́сан has a single n and lacks the long adjective ending shown in напи́санный. "
        "Long versus short form is different from the action meaning: both writing forms concern writing. "
        "Choose the action meaning of the supplied form. Short-form gender and number endings are a separate skill."
    )
    set_body("u27-st-teach-passive-3", "obj-u27-passive", teach3)

    teach4 = (
        "письмо написано Иваном — the letter was written by Ivan. "
        "The letter is the entity affected by the writing; Ivan is the writer named in the sentence. "
        "The passive form describes the letter’s state or result, rather than saying that the letter writes somebody. "
        "The short passive form in the sentence differs from the long headword напи́санный. "
        "A longer sentence supplies context that a headword lacks; do not infer a writer, reader or exact time "
        "from a bare participle alone. Active participles stay outside this lesson. "
        "The shown forms also include прочи́танный, напи́санная, напи́санное and напи́санные."
    )
    set_body("u27-st-teach-passive-4", "obj-u27-passive", teach4)

    # Remediation = all four past-passive teach cards (Unit27RemainingInstructionTest pattern for other sessions;
    # past rem already joins a longer text — rebuild from live teach cards 1-4).
    teach1 = steps["u27-st-teach-passive-1"]["body"]
    teach2 = steps["u27-st-teach-passive-2"]["body"]
    rem_passive = "\n\n".join([teach1, teach2, teach3, teach4])
    set_body("u27-st-rem-passive", "obj-u27-passive", rem_passive)
    set_title("u27-st-rem-passive", "obj-u27-passive", "Review the complete past-passive distinction")

    # --- Present-passive: REMOVE unsupported able-to-be-discussed claim (D78a). ---
    old_pp1 = steps["u27-st-teach-present-passive-1"]["body"]
    new_pp1 = old_pp1
    for claim in REMOVED_CLAIMS:
        new_pp1 = new_pp1.replace(claim, "The listed meaning here is being discussed.")
    new_pp1 = re.sub(r" {2,}", " ", new_pp1).replace(". .", ".")
    if any(c in new_pp1 for c in REMOVED_CLAIMS):
        raise SystemExit("present-passive claim removal missed")
    set_body("u27-st-teach-present-passive-1", "obj-u27-present-passive", new_pp1)
    rem_pp = steps["u27-st-teach-present-passive-1"]["body"] + "\n\n" + steps["u27-st-teach-present-passive-2"]["body"]
    set_body("u27-st-rem-present-passive", "obj-u27-present-passive", rem_pp)

    # --- Guided / check operating lines: drop gating/assessment commentary. ---
    guided = (
        "Use the explained meaning and the supplied form or sentence. "
        "A missed choice returns to both teaching cards and every worked example. "
        "Present-passive study is optional."
    )
    for sid, obj in [
        ("u27-st-guided-present-passive-1", "obj-u27-present-passive"),
        ("u27-comp-guided", "obj-u27-comprehension"),
        ("u27-st-check-present-passive", "obj-u27-present-passive"),
        ("u27-comp-check", "obj-u27-comprehension"),
    ]:
        set_body(sid, obj, guided)

    check_passive = (
        "Recognize the supplied past-passive meanings or accent placement. "
        "Present-passive study is optional. Broader productive formation stays outside this lesson."
    )
    set_body("u27-st-check-passive", "obj-u27-passive", check_passive)
    if "u27-stress-check" in steps:
        set_body(
            "u27-stress-check",
            "obj-u27-stress",
            "Recognize the supplied past-passive meanings or accent placement. "
            "Present-passive study is optional. Broader productive formation stays outside this lesson.",
        )

    # --- Stress teaching: drop "witnessed" provenance wording. ---
    stress1 = (
        "The past passive forms for this lesson are напи́санный and прочи́танный. "
        "Each displayed accent is on the second syllable. It is not an accent on the final adjective ending. "
        "The written form shown here is напи́санный. The read form shown here is прочи́танный. "
        "The done form shown here is сде́ланный. These placements do not predict stress for every other participle."
    )
    set_body("u27-stress-teach-1", "obj-u27-stress", stress1)
    stress2 = (
        "No stress rule is taught beyond these four placements. "
        "Treating the four as a rule for every other participle would invent an unlisted form. "
        "Two of the four belong to optional present-passive study; this lesson uses only the two displayed "
        "past-passive forms. Shared second-syllable stress on these two past forms does not predict stress "
        "for every other participle or its short forms. Look up an unfamiliar form. "
        "Meaning recognition and accent placement are separate tasks."
    )
    set_body("u27-stress-teach-2", "obj-u27-stress", stress2)
    set_body("u27-stress-remediate", "obj-u27-stress", stress1 + "\n\n" + stress2)

    # --- Stress items: plain learner English; retire frozen/witnessed wording. ---
    item_updates = {
        "u27-i-stress-2": {
            "feedback": "The written form shown here is напи́санный.",
            "rationales": [
                "",
                "сде́ланный means done or made, not the written form shown here.",
                "прочи́танный means read, not the written form shown here.",
            ],
            "why": "The written form shown here is напи́санный.",
            "diff": [
                "",
                "сде́ланный means done or made, not the written form shown here.",
                "прочи́танный means read, not the written form shown here.",
            ],
            "objective": "obj-u27-stress",
        },
        "u27-i-stress-3": {
            "feedback": "The read form shown here is прочи́танный.",
            "rationales": [
                "",
                "напи́санный means written, not read.",
                "сде́ланный means done or made, not read.",
            ],
            "why": "The read form shown here is прочи́танный.",
            "diff": [
                "",
                "напи́санный means written, not read.",
                "сде́ланный means done or made, not read.",
            ],
            "objective": "obj-u27-stress",
        },
        "u27-i-stress-4": {
            "feedback": "The limit is: no stress rule is stated beyond these four.",
            "rationales": [
                "",
                "These four placements are the ones shown here; they do not generate every other participle.",
            ],
            "why": "The limit is: no stress rule is stated beyond these four.",
            "diff": [
                "",
                "These four placements are the ones shown here; they do not generate every other participle.",
            ],
            "objective": "obj-u27-stress",
        },
        "u27-g-stress-past": {
            "feedback": "The written form shown here is напи́санный.",
            "rationales": [
                "",
                "прочи́танный means read, not written.",
                "сде́ланный means done or made, not written.",
            ],
            "why": "The written form shown here is напи́санный.",
            "diff": [
                "",
                "прочи́танный means read, not written.",
                "сде́ланный means done or made, not written.",
            ],
            "objective": "obj-u27-stress",
        },
    }
    for item_id, upd in item_updates.items():
        item = items[item_id]
        item["feedback"] = upd["feedback"]
        item["distractorRationales"] = upd["rationales"]
        assess = item.setdefault("assessment", {})
        assess["whyAnswerDemonstratesObjective"] = upd["why"]
        assess["distractorDifference"] = upd["diff"]
        changed.append((upd["objective"], f"{item_id}-feedback", upd["feedback"]))
        changed.append((upd["objective"], f"{item_id}-why", upd["why"]))
        for idx, text in enumerate(upd["rationales"]):
            if text:
                changed.append((upd["objective"], f"{item_id}-rat{idx}", text))
        for idx, text in enumerate(upd["diff"]):
            if text:
                changed.append((upd["objective"], f"{item_id}-diff{idx}", text))

    # Book directions: match Unit 26/28 plain style (drop Owned-book governance framing).
    book_dir = "Do Lesson 27, printed pages 332-342, in your book."
    for sid in ("u27-st-book-work", "u27-st-book"):
        if steps[sid].get("bookDirection") != book_dir:
            steps[sid]["bookDirection"] = book_dir
            changed.append(("obj-u27-book", f"{sid}-bookDirection", book_dir))
    set_body(
        "u27-st-book-work",
        "obj-u27-book",
        "Do Lesson 27 in your book. Use that book's explanations and practice. Listening stays with the book.",
    )

    # Sanity: removed claims gone; governance terms gone from Unit 27 learner-visible fields.
    # Metadata enums (readiness, reviewStatus) are not learner text and stay as-is.
    still_claims = [c for c in REMOVED_CLAIMS if c in learner_blob(pack)]
    if still_claims:
        raise SystemExit(f"claims still present: {still_claims}")
    gov = re.compile(r"\b(?:admitted|frozen|retained|OWNER_ACCEPTED)\b", re.I)
    learner_fields: list[str] = []
    for sid, step in steps.items():
        for field in ("title", "body", "bookDirection", "companionDirection"):
            learner_fields.append(step.get(field) or "")
    learner_fields.append(unit.get("mappingNote") or "")
    learner_fields.append(unit.get("topicSummary") or "")
    for item in pack["items"]:
        if not (
            str(item.get("objectiveId", "")).startswith("obj-u27")
            or str(item.get("id", "")).startswith("u27-")
        ):
            continue
        for field in ("prompt", "feedback"):
            learner_fields.append(item.get(field) or "")
        for value in item.get("options") or []:
            learner_fields.append(value)
        for value in item.get("distractorRationales") or []:
            learner_fields.append(value or "")
        assess = item.get("assessment") or {}
        for field in ("whyAnswerDemonstratesObjective",):
            learner_fields.append(assess.get(field) or "")
        for value in assess.get("distractorDifference") or []:
            learner_fields.append(value or "")
    hits = []
    for text in learner_fields:
        m = gov.search(text)
        if m:
            hits.append(f"{m.group()}: {text[:140]}")
    if hits:
        raise SystemExit("governance terms remain in learner fields:\n" + "\n".join(hits[:20]))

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

    for objective, key, text in changed:
        coverage(pack, records, objective, key, text, template)

    ASSET.write_text(dumps(pack), encoding="utf-8")
    remaining = sum(
        1 for r in pack["provenanceRecords"] if str(r.get("itemId", "")).startswith("prov-ca-u27-remaining-")
    )
    t19f = sum(1 for r in pack["provenanceRecords"] if str(r.get("itemId", "")).startswith("prov-ca-t19f-"))
    print(f"changed_fields={len(changed)}")
    print(f"retired_ca_records={retired}")
    print(f"prov-ca-u27-remaining count={remaining}")
    print(f"prov-ca-t19f count={t19f}")
    print(f"wrote {ASSET.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
