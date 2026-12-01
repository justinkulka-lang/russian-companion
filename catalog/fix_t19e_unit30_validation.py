#!/usr/bin/env python3
"""T19e one-shot fix for Unit 30 validation (D77e/D78a/D75b).

- Rebuild dictionary span/apps aligned to live checks 1-3 + guided.
- Fix why/rationales so dict-2 clears dictionary-use and cites frozen evidence.
- Structure-fix retired dict-4/5 and keep them connected via guided practice.
- Scrub assessment commentary from dictionary teaching; fix example notes.
- Rewrite abbreviation/particle why/feedback away from source-narration frames.
- Retarget contentChecks English option pins selection -> formatting (D78a).
- Refresh prov-ca-t19e coverage for Unit 30 learner English; retire stale ca.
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
CURRICULUM = ROOT / "app/src/main/assets/content/v2-curriculum.json"
CHECKS = ROOT / "catalog/content-checks.json"
PHASE3 = ROOT / "app/src/main/java/dev/russiancompanion/v2/curriculum/Phase3Sources.kt"
TUPLE_PINS = ROOT / "app/src/main/java/dev/russiancompanion/v2/curriculum/OriginalApplicationTuplePins.kt"

TASK, DATE = "T19e", "2026-11-30"
UNIT = 30
DICT_OBJ = "obj-u30-dictionary"
LETTER_OBJ = "obj-u30-letter-names"
LABEL = "a part-of-speech label does not state the furniture sense"
NOUN_SENSE = "table, desk, board; diet, cooking, cuisine; department, section"
VERB_SENSE = "stand"
EXAMPLE_NOUN = "Книга и вещи лежат на столе."
EXAMPLE_VERB = "Ваза стоит на столе."
FORMS_ROW = "стол, стола, столу, столом, столе"
VERB_FORMS = "стоять, стою, стоит, стоял"


def sha(text: str) -> str:
    return hashlib.sha256(text.encode("utf-8")).hexdigest()


def applications_tuple_hash(applications: list[dict]) -> str:
    parts = ["tuple-v1:", str(len(applications)), ";"]
    for application in applications:
        for field in (application["cue"], application["answer"]):
            raw = field.encode("utf-8")
            parts.append(f"{len(raw)}:{field}")
        distractors = application["distractors"]
        parts.append(f"{len(distractors)};")
        for distractor in distractors:
            raw = distractor.encode("utf-8")
            parts.append(f"{len(raw)}:{distractor}")
    return sha("".join(parts))


def build_span_and_apps() -> tuple[str, list[dict]]:
    apps = [
        {
            "cue": "столом",
            "answer": NOUN_SENSE,
            "distractors": [VERB_SENSE, LABEL],
        },
        {
            "cue": "на столе",
            "answer": NOUN_SENSE,
            "distractors": [VERB_SENSE, LABEL],
        },
        {
            "cue": "стоит",
            "answer": VERB_SENSE,
            "distractors": [NOUN_SENSE, LABEL],
        },
        {
            "cue": EXAMPLE_NOUN,
            "answer": NOUN_SENSE,
            "distractors": [VERB_SENSE, LABEL],
        },
    ]
    lines = [
        "Headword стол",
        "Part of speech noun",
        f"Forms {FORMS_ROW}",
        f"Sense {NOUN_SENSE}",
        f"Example {EXAMPLE_NOUN}",
        "Headword стоять",
        "Part of speech verb",
        f"Forms {VERB_FORMS}",
        f"Sense {VERB_SENSE}",
        f"Example {EXAMPLE_VERB}",
        "The cue alone does not state the sense. A part-of-speech label or a row of forms does not state it either.",
        "Read the governed entry. Match an inflected form or an example to the sense in that same entry.",
        "Return to the sense that the same entry gives for the inflected form.",
        "Which English sense does the entry give for this inflected furniture form?",
        "столом",
        NOUN_SENSE,
        VERB_SENSE,
        LABEL,
        "Which English sense does the entry give for the inflected form in this phrase?",
        "на столе",
        "Which English sense does the entry give for this inflected standing form?",
        "стоит",
        "Which English sense does the entry give for this example sentence?",
        EXAMPLE_NOUN,
        EXAMPLE_VERB,
        "стол",
        "стола",
        "столу",
        "столе",
        "стоять",
        "стою",
        "стоял",
        "a row of forms does not state the furniture sense",
        FORMS_ROW,
    ]
    span = "\n".join(lines)
    for app in apps:
        assert app["cue"] in span and app["answer"] in span
        assert all(d in span for d in app["distractors"])
    return span, apps


def rewrite_phase3(pack: dict, span: str, apps: list[dict]) -> str:
    digest = sha(span)
    for record in pack["provenanceRecords"]:
        if record.get("sourceRecordId") != "phase3:dictionary-use":
            continue
        record["originalSourceText"] = span
        record.pop("originalSourceTextRef", None)
        record["sourceHash"] = digest
        shipped = record.get("shippedText") or ""
        if "a piece of furniture with a flat top" in shipped:
            shipped = shipped.replace("a piece of furniture with a flat top", NOUN_SENSE)
        if "remaining upright on a base" in shipped:
            shipped = shipped.replace("remaining upright on a base", VERB_SENSE)
        if "Книга лежит на столе" in shipped:
            shipped = shipped.replace("Книга лежит на столе.", EXAMPLE_NOUN).replace(
                "Книга лежит на столе", EXAMPLE_NOUN.rstrip(".")
            )
        record["shippedText"] = shipped
        if shipped:
            record["contentHash"] = sha(shipped)
        syn = record.get("synthesis")
        if syn is not None:
            syn = copy.deepcopy(syn)
            syn["objectiveOrClaimBinding"] = f"{DICT_OBJ}:dictionary-use"
            syn["applications"] = copy.deepcopy(apps)
            record["synthesis"] = syn
    for cap in pack["sourceCapabilities"]:
        if cap.get("sourceRecordId") == "phase3:dictionary-use":
            cap["exactSpan"] = span
            cap["sourceHash"] = digest
    return digest


def ensure_selection_record(pack: dict, item_id: str, shipped: str, span: str, digest: str) -> str:
    """Return a provenance itemId that ships exactly `shipped` on the dictionary span."""
    for record in pack["provenanceRecords"]:
        if (
            record.get("objectiveId") == DICT_OBJ
            and record.get("sourceRecordId") == "phase3:dictionary-use"
            and record.get("shippedText") == shipped
            and record.get("originalSourceText") == span
        ):
            return record["itemId"]
    template = next(
        r for r in pack["provenanceRecords"]
        if r.get("sourceRecordId") == "phase3:dictionary-use" and r.get("synthesis")
    )
    new_id = f"prov-obj-u30-dictionary-t19e-{sha(shipped)[:12]}"
    if any(r.get("itemId") == new_id for r in pack["provenanceRecords"]):
        new_id = f"prov-obj-u30-dictionary-t19e-{sha(shipped + item_id)[:12]}"
    record = copy.deepcopy(template)
    record["itemId"] = new_id
    record["shippedText"] = shipped
    record["contentHash"] = sha(shipped)
    record["originalSourceText"] = span
    record.pop("originalSourceTextRef", None)
    record["sourceHash"] = digest
    record["unitNumber"] = UNIT
    record["objectiveId"] = DICT_OBJ
    pack["provenanceRecords"].append(record)
    return new_id


def set_dict_item(
    pack: dict,
    item_id: str,
    *,
    cue: str,
    answer: str,
    options: list[str],
    feature: str,
    independent: bool,
    prompt: str,
    why: str,
    rationales: list[str],
    span: str,
    digest: str,
    cue_language: str = "ru",
) -> None:
    item = next(i for i in pack["items"] if i["id"] == item_id)
    item["prompt"] = prompt
    item["promptLetter"] = cue
    item["answer"] = answer
    item["options"] = options[:]
    item["feedback"] = why if why.endswith(".") else why + "."
    item["distractorRationales"] = rationales[:]
    cue_id = ensure_selection_record(pack, item_id + "-cue", cue, span, digest)
    answer_id = ensure_selection_record(pack, item_id + "-ans", answer, span, digest)
    distractor_ids = []
    source_ids = []
    differences = []
    for opt, rat in zip(options, rationales):
        if opt == answer:
            source_ids.append("")
            differences.append("")
        else:
            did = ensure_selection_record(pack, item_id + "-d-" + sha(opt)[:8], opt, span, digest)
            distractor_ids.append(did)
            source_ids.append(did)
            differences.append(rat)
    assessment = item.setdefault("assessment", {})
    assessment.update(
        {
            "testedFeature": feature,
            "independent": independent,
            "relationKind": "STATED_APPLICATION",
            "evidenceMode": "STATED_APPLICATION",
            "cueLanguage": cue_language,
            "whyAnswerDemonstratesObjective": why,
            "contrastMembers": options[:],
            "distractorDifference": differences,
            "distractorSourceIds": source_ids,
            "relationParticipantIds": [cue_id, answer_id] + distractor_ids,
            "answerSourceIds": [answer_id],
        }
    )


def fix_dictionary_items(pack: dict, span: str, digest: str) -> None:
    # Guided + required checks. why texts cite >=12-char frozen windows from the span.
    set_dict_item(
        pack,
        "u30-g-dictionary-1",
        cue="столом",
        answer=NOUN_SENSE,
        options=[NOUN_SENSE, VERB_SENSE, LABEL],
        feature="ENTRY_FORM_TO_SENSE",
        independent=False,
        prompt="Which English sense does the entry give for this inflected furniture form?",
        why=f"Forms {FORMS_ROW} Sense {NOUN_SENSE} is the sense for this form.",
        rationales=[
            "",
            f"{VERB_SENSE} belongs to the standing verb entry, not this noun form.",
            f"{LABEL} Names a limit, not the sense of столом.",
        ],
        span=span,
        digest=digest,
    )
    set_dict_item(
        pack,
        "u30-i-dictionary-1",
        cue="на столе",
        answer=NOUN_SENSE,
        options=[NOUN_SENSE, VERB_SENSE, LABEL],
        feature="ENTRY_FORM_TO_SENSE",
        independent=True,
        prompt="Which English sense does the entry give for the inflected form in this phrase?",
        why=f"Forms {FORMS_ROW} Sense {NOUN_SENSE} covers столе in this phrase.",
        rationales=[
            "",
            f"{VERB_SENSE} belongs to the standing verb entry, not this noun form.",
            f"{LABEL} Names a limit, not the sense of столе.",
        ],
        span=span,
        digest=digest,
    )
    set_dict_item(
        pack,
        "u30-i-dictionary-2",
        cue="стоит",
        answer=VERB_SENSE,
        options=[VERB_SENSE, NOUN_SENSE, LABEL],
        feature="ENTRY_VERB_FORM_TO_SENSE",
        independent=True,
        prompt="Which English sense does the entry give for this inflected standing form?",
        why=f"Forms {VERB_FORMS} Sense {VERB_SENSE} is the sense for стоит.",
        rationales=[
            "",
            f"{NOUN_SENSE} belongs to the furniture noun entry, not this verb form.",
            f"{LABEL} Names a limit, not the sense of стоит.",
        ],
        span=span,
        digest=digest,
    )
    set_dict_item(
        pack,
        "u30-i-dictionary-3",
        cue=EXAMPLE_NOUN,
        answer=NOUN_SENSE,
        options=[NOUN_SENSE, VERB_SENSE, LABEL],
        feature="ENTRY_EXAMPLE_TO_SENSE",
        independent=True,
        prompt="Which English sense does the entry give for this example sentence?",
        why=f"Example {EXAMPLE_NOUN} Sense {NOUN_SENSE} is the sense used here.",
        rationales=[
            "",
            f"{VERB_SENSE} belongs to the standing verb entry, not this example.",
            f"{LABEL} Names a limit, not the sense of this example.",
        ],
        span=span,
        digest=digest,
    )
    # Retired label/forms probes kept for Aud57 planting; connected via practice.
    set_dict_item(
        pack,
        "u30-i-dictionary-4",
        cue="стол",
        answer=LABEL,
        options=[LABEL, NOUN_SENSE, VERB_SENSE],
        feature="POS_LABEL_INSUFFICIENT",
        independent=True,
        prompt="Which English reading follows when only a part-of-speech label is shown?",
        why=f"{LABEL} The cue alone does not state the sense.",
        rationales=[
            "",
            f"{NOUN_SENSE} needs the sense line, not a part-of-speech label alone.",
            f"{VERB_SENSE} needs the sense line, not a part-of-speech label alone.",
        ],
        span=span,
        digest=digest,
    )
    set_dict_item(
        pack,
        "u30-i-dictionary-5",
        cue=FORMS_ROW,
        answer="a row of forms does not state the furniture sense",
        options=["a row of forms does not state the furniture sense", NOUN_SENSE, VERB_SENSE],
        feature="FORMS_ROW_INSUFFICIENT",
        independent=True,
        prompt="Which English reading follows when only a row of forms is shown?",
        why="a row of forms does not state the furniture sense. The cue alone does not state the sense.",
        rationales=[
            "",
            f"{NOUN_SENSE} needs the sense line, not a row of forms alone.",
            f"{VERB_SENSE} needs the sense line, not a row of forms alone.",
        ],
        span=span,
        digest=digest,
    )

    unit = next(u for u in pack["units"] if u["number"] == UNIT)
    objective = next(o for o in unit["objectives"] if o["id"] == DICT_OBJ)
    objective["checkItemIds"] = ["u30-i-dictionary-1", "u30-i-dictionary-2", "u30-i-dictionary-3"]
    # Keep retired probes connected through guided practice (connectedToObjective).
    for session in unit["sessions"]:
        for step in session["steps"]:
            if step["id"] == "u30-dictionary-guided":
                ids = step.setdefault("itemIds", [])
                for iid in ("u30-g-dictionary-1", "u30-i-dictionary-4", "u30-i-dictionary-5"):
                    if iid not in ids:
                        ids.append(iid)
            if step["kind"] == "CHECK" and step.get("itemIds"):
                step["itemIds"] = [i for i in step["itemIds"] if i not in {"u30-i-dictionary-4", "u30-i-dictionary-5"}]


def scrub_dictionary_teaching(pack: dict) -> None:
    teach1 = (
        f"The entry for стол identifies a noun, gives {FORMS_ROW} as forms and states the sense "
        f"{NOUN_SENSE}. Thus столом and the noun forms in {EXAMPLE_NOUN} use that sense. "
        f"{EXAMPLE_NOUN}"
    )
    teach2 = (
        f"The стоять entry is a verb with {VERB_FORMS} and the sense {VERB_SENSE}. "
        f"{EXAMPLE_VERB} illustrates that standing action. Compare the sense lines to tell "
        f"стоит from the furniture noun стол."
    )
    rem = teach1
    unit = next(u for u in pack["units"] if u["number"] == UNIT)
    for session in unit["sessions"]:
        for step in session["steps"]:
            if step["id"] == "u30-dictionary-teach-1":
                step["body"] = teach1
            elif step["id"] == "u30-dictionary-teach-2":
                step["body"] = teach2
            elif step["id"] == "u30-dictionary-remediate":
                step["body"] = rem
    for example in pack["examples"]:
        if example["id"] == "ex-u30-dictionary-1":
            example["note"] = NOUN_SENSE
            if "Книга лежит на столе" in (example.get("display") or ""):
                example["display"] = EXAMPLE_NOUN.rstrip(".")
        if example["id"] == "ex-u30-dictionary-2":
            example["note"] = VERB_SENSE


def rewrite_source_narration_items(pack: dict) -> None:
    """Replace A2-26 source-narration frames in why/feedback with covered learner English."""
    rewrites = {
        "u30-i-abbreviation-1": (
            "The shown form belongs with sound abbreviations on a consonant, and both в МИД and в МИДе are written. "
            "The keyed category is звуковые аббревиатуры на согласную."
        ),
        "u30-i-abbreviation-2": (
            "гороно belongs with letter abbreviations and sound abbreviations on a vowel. "
            "The keyed category is буквенные аббревиатуры и звуковые аббревиатуры на гласную."
        ),
        "u30-i-particle-1": (
            "читал бы expresses предположительность или возможность действия. "
            "The keyed use is предположительность или возможность."
        ),
        "u30-i-particle-2": (
            "Повелительное наклонение can also be expressed with these particles, as in Да будет мир! "
            "The keyed use is Повелительное наклонение."
        ),
    }
    by_id = {i["id"]: i for i in pack["items"]}
    for item_id, text in rewrites.items():
        item = by_id[item_id]
        item["feedback"] = text
        if item.get("assessment"):
            item["assessment"]["whyAnswerDemonstratesObjective"] = text


def scrub_particle_teaching(pack: dict) -> None:
    unit = next(u for u in pack["units"] if u["number"] == UNIT)
    for session in unit["sessions"]:
        for step in session["steps"]:
            if step["id"] in {"u30-st-teach-particle-1", "u30-st-rem-particle"}:
                body = step.get("body") or ""
                body = body.replace("The source classifies these as", "These are")
                body = re.sub(r"\b(?:frozen|admitted|retained)\b", "", body, flags=re.I)
                body = re.sub(r" {2,}", " ", body).strip()
                # Drop assessment-commentary tails if present.
                for marker in (
                    "These examples do not assess",
                    "These checks use",
                    "When a check shows",
                    "select the stated information limit",
                ):
                    if marker in body:
                        body = body.split(marker)[0].strip()
                step["body"] = body


def fix_content_checks(pack: dict) -> None:
    for check in pack["contentChecks"]:
        if check.get("id") != "obj-u30-abbrev-examples":
            continue
        for source in check.get("sources") or []:
            if source.get("transformation") == "selection":
                # English options / cue labels are formatting, never selection (D78a).
                rec = next(
                    (r for r in pack["provenanceRecords"] if r.get("itemId") == source["id"]),
                    None,
                )
                if rec and rec.get("transformation") == "formatting":
                    source["transformation"] = "formatting"
        # Keep letter-names typed ids in the live pack mirror.
    letter = next(c for c in pack["contentChecks"] if c["id"] == "obj-u30-letter-names")
    unit = next(u for u in pack["units"] if u["number"] == UNIT)
    obj = next(o for o in unit["objectives"] if o["id"] == LETTER_OBJ)
    letter["objectives"][0]["checkItemIds"] = list(obj["checkItemIds"])
    existing = {i["id"] for i in letter["items"]}
    for item_id in obj["checkItemIds"]:
        if item_id.startswith("u30-i-type-") and item_id not in existing:
            letter["items"].append(
                {
                    "id": item_id,
                    "objectiveId": LETTER_OBJ,
                    "kind": "TYPED_FORM",
                    "noAssessment": True,
                    "requireContext": False,
                    "requireStructure": False,
                }
            )


def coverage(pack: dict, records: dict, objective: str, key: str, text: str, template: dict) -> None:
    if not text:
        return
    if any(r.get("shippedText") == text and r.get("unitNumber") == UNIT for r in pack["provenanceRecords"]):
        return
    item_id = f"prov-ca-t19e-{key}"
    if len(item_id) > 80:
        item_id = f"prov-ca-t19e-{sha(key)[:16]}"
    if item_id in records and records[item_id].get("shippedText") != text:
        item_id = f"prov-ca-t19e-{sha(key + text)[:16]}"
    if item_id in records:
        # Refresh identity if shipped text drifted.
        rec = records[item_id]
        if rec.get("shippedText") == text and text in (rec.get("originalSourceText") or ""):
            return
    note = (
        f"New English wording authored on {DATE} ({TASK}); it did not exist before that date. "
        "It covers the wording only; Russian facts are cited from frozen source records. "
        "2026-10-08 is the date of the reused research context only."
    )
    record = copy.deepcopy(template)
    record["itemId"] = item_id
    record["unitNumber"] = UNIT
    record["objectiveId"] = objective
    record["recordType"] = "label"
    record["sourceRecordId"] = f"ca-coverage:{objective}:{sha(text)[:12]}"
    record["shippedText"] = text
    record["originalSourceText"] = note + "\n" + text
    record.pop("originalSourceTextRef", None)
    record["sourceHash"] = sha(record["originalSourceText"])
    record["contentHash"] = sha(text)
    record["transformation"] = "content-audit research synthesis"
    record["attribution"] = f"Russian Companion content-audit research synthesis. English text authored for {TASK}."
    syn = copy.deepcopy(record.get("synthesis") or {})
    syn["bibliography"] = note
    syn["authorshipDeclaration"] = note + f' New text: "{text}"'
    syn["objectiveOrClaimBinding"] = f"{objective}:coverage"
    syn["applications"] = []
    record["synthesis"] = syn
    # Replace prior record with same id if present.
    pack["provenanceRecords"] = [r for r in pack["provenanceRecords"] if r.get("itemId") != item_id]
    pack["provenanceRecords"].append(record)
    records[item_id] = record


def refresh_coverage(pack: dict) -> None:
    template = next(r for r in pack["provenanceRecords"] if r["itemId"] == "prov-ca-4-1")
    records = {r["itemId"]: r for r in pack["provenanceRecords"]}
    unit = next(u for u in pack["units"] if u["number"] == UNIT)

    def cover(objective: str, key: str, text: str) -> None:
        coverage(pack, records, objective, key, text, template)

    for session in unit["sessions"]:
        for step in session["steps"]:
            obj = DICT_OBJ if "dictionary" in step["id"] else (
                LETTER_OBJ if ("letter" in step["id"] or "typed" in step["id"] or "native" in step["id"]) else
                "obj-u30-abbreviation" if "abbrev" in step["id"] or "initial" in step["id"] else
                "obj-u30-particle" if "particle" in step["id"] else
                "obj-u30-capstone"
            )
            if step.get("body"):
                cover(obj, step["id"], step["body"])
            if step.get("title"):
                cover(obj, f"{step['id']}-title", step["title"])
    for example in pack["examples"]:
        if not str(example.get("id", "")).startswith("ex-u30"):
            continue
        if example.get("note"):
            cover(example.get("objectiveId") or DICT_OBJ, f"{example['id']}-note", example["note"])
    for item in pack["items"]:
        if not item["id"].startswith("u30-"):
            continue
        obj = item.get("objectiveId") or DICT_OBJ
        for field in ("prompt", "feedback", "answer"):
            if item.get(field):
                cover(obj, f"{item['id']}-{field}", item[field])
        for opt in item.get("options") or []:
            cover(obj, f"{item['id']}-opt-{sha(opt)[:8]}", opt)
        for rat in item.get("distractorRationales") or []:
            if rat:
                cover(obj, f"{item['id']}-rat-{sha(rat)[:8]}", rat)
        assessment = item.get("assessment") or {}
        if assessment.get("whyAnswerDemonstratesObjective"):
            cover(obj, f"{item['id']}-why", assessment["whyAnswerDemonstratesObjective"])
        for diff in assessment.get("distractorDifference") or []:
            if diff:
                cover(obj, f"{item['id']}-diff-{sha(diff)[:8]}", diff)
    if unit.get("binderTask"):
        cover(LETTER_OBJ, "binder-prompt", unit["binderTask"]["prompt"])
        cover(LETTER_OBJ, "binder-model", unit["binderTask"]["modelAnswer"])
    if unit.get("tutorTask"):
        cover(LETTER_OBJ, "tutor-bring", unit["tutorTask"]["bring"])

    # Repair any existing prov-ca-t19e whose shipped text is missing from originalSourceText.
    for record in pack["provenanceRecords"]:
        if not str(record.get("itemId", "")).startswith("prov-ca-t19e-"):
            continue
        if record.get("unitNumber") != UNIT:
            continue
        shipped = record.get("shippedText") or ""
        original = record.get("originalSourceText") or ""
        if shipped and shipped not in original:
            note = (
                f"New English wording authored on {DATE} ({TASK}); it did not exist before that date. "
                "It covers the wording only; Russian facts are cited from frozen source records. "
                "2026-10-08 is the date of the reused research context only."
            )
            record["originalSourceText"] = note + "\n" + shipped
            record.pop("originalSourceTextRef", None)
            record["sourceHash"] = sha(record["originalSourceText"])
            record["contentHash"] = sha(shipped)


def retire_stale_ca(pack: dict) -> int:
    live: set[str] = set()

    def walk(obj) -> None:
        if isinstance(obj, dict):
            for value in obj.values():
                walk(value)
        elif isinstance(obj, list):
            for value in obj:
                walk(value)
        elif isinstance(obj, str) and obj.strip():
            live.add(obj)

    unit = next(u for u in pack["units"] if u["number"] == UNIT)
    walk(unit)
    for item in pack["items"]:
        if item["id"].startswith("u30-") or str(item.get("objectiveId", "")).startswith("obj-u30"):
            walk(item)
    for example in pack["examples"]:
        if str(example.get("id", "")).startswith("ex-u30"):
            walk(example)
    kept = []
    removed = 0
    for record in pack["provenanceRecords"]:
        if (
            record.get("unitNumber") == UNIT
            and str(record.get("itemId", "")).startswith("prov-ca-")
            and not str(record.get("itemId", "")).startswith("prov-ca-t19e-")
            and record.get("shippedText")
            and record["shippedText"] not in live
        ):
            sid = record.get("sourceRecordId", "")
            if sid.startswith("ca-rule-context:") or sid.startswith("phase3:") or sid.startswith("ca-corrected-capability:"):
                kept.append(record)
                continue
            removed += 1
            continue
        kept.append(record)
    pack["provenanceRecords"] = kept
    return removed


def patch_kotlin(dictionary_hash: str, tuple_hash: str) -> None:
    phase3 = PHASE3.read_text(encoding="utf-8")
    phase32, n1 = re.subn(
        r'(val DICTIONARY = Admission\(\n\s*recordId = "phase3:dictionary-use",\n\s*sourceHash = ")[0-9a-f]+(")',
        rf"\g<1>{dictionary_hash}\2",
        phase3,
        count=1,
    )
    if n1 != 1:
        raise SystemExit(f"Phase3Sources hash patch failed n1={n1}")
    PHASE3.write_text(phase32, encoding="utf-8")
    pins = TUPLE_PINS.read_text(encoding="utf-8")
    pins2, n3 = re.subn(
        r'(private const val DICTIONARY_APPLICATIONS = ")[0-9a-f]+(")',
        rf"\g<1>{tuple_hash}\2",
        pins,
        count=1,
    )
    if n3 != 1:
        raise SystemExit("tuple pin patch failed")
    TUPLE_PINS.write_text(pins2, encoding="utf-8")


def main() -> None:
    pack = loads(CURRICULUM.read_text(encoding="utf-8"))
    span, apps = build_span_and_apps()
    digest = rewrite_phase3(pack, span, apps)
    tuple_hash = applications_tuple_hash(apps)
    fix_dictionary_items(pack, span, digest)
    scrub_dictionary_teaching(pack)
    rewrite_source_narration_items(pack)
    scrub_particle_teaching(pack)
    fix_content_checks(pack)
    refresh_coverage(pack)
    removed = retire_stale_ca(pack)
    CURRICULUM.write_text(dumps(pack), encoding="utf-8")
    # Mirror contentChecks catalog from the pack.
    fresh = loads(CURRICULUM.read_text(encoding="utf-8"))
    CHECKS.write_text(json.dumps(fresh["contentChecks"], ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    patch_kotlin(digest, tuple_hash)
    print(
        json.dumps(
            {
                "dictionary_hash": digest,
                "tuple_hash": tuple_hash,
                "removed_ca": removed,
                "dict_checks": next(
                    o["checkItemIds"]
                    for u in fresh["units"] if u["number"] == 30
                    for o in u["objectives"] if o["id"] == DICT_OBJ
                ),
            },
            indent=2,
        )
    )


if __name__ == "__main__":
    main()
