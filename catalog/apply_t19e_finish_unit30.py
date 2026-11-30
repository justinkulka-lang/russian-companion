#!/usr/bin/env python3
"""T19e finish Unit 30 (D77e, D78a, D17b).

1. Rebuild dictionary span with frozen glosses and R14:135 example (D17a/D17b).
2. Drop sense-length / answer-length >= 12 gates (D17b).
3. Retire dictionary-4/5 from required assessment; drop POS/FORMS features (D17b/D75b).
4. Voice-scrub governance terms across Unit 30 learner fields (A2-26).
5. Add eight typed letter-name recalls from the alphabet page (A2-23).
6. D78a: retire stale Unit 30 prov-ca-*; add prov-ca-t19e-* for new English.
7. binderTask / tutorTask; FINDINGS OWNER_ACCEPTED rows; allowlist shrink.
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
CITATIONS = ROOT / "app/src/test/resources/typed-key-citations.tsv"
PHASE3 = ROOT / "app/src/main/java/dev/russiancompanion/v2/curriculum/Phase3Sources.kt"
TUPLE_PINS = ROOT / "app/src/main/java/dev/russiancompanion/v2/curriculum/OriginalApplicationTuplePins.kt"
VALIDATOR = ROOT / "app/src/main/java/dev/russiancompanion/v2/curriculum/V2Validator.kt"
FINDINGS = ROOT / "audit/FINDINGS_DISPOSITION.csv"
ALLOWLIST = ROOT / "audit/d7b-phrase-allowlist.txt"
ALLOWLIST_ASSET = ROOT / "app/src/main/assets/audit/d7b-phrase-allowlist.txt"

TASK, DATE = "T19e", "2026-11-30"
UNIT = 30
DICT_OBJ = "obj-u30-dictionary"
LETTER_OBJ = "obj-u30-letter-names"

NOUN_SENSE = "table, desk, board; diet, cooking, cuisine; department, section"
VERB_SENSE = "stand"
EXAMPLE_NOUN = "Книга и вещи лежат на столе."
EXAMPLE_VERB = "Ваза стоит на столе."
OLD_EXAMPLE = "Книга лежит на столе."

FORMS = [
    ("бэ", "Б", "prov-t15g-u1-name-01"),
    ("вэ", "В", "prov-t15g-u1-name-02"),
    ("гэ", "Г", "prov-t15g-u1-name-03"),
    ("дэ", "Д", "prov-t15g-u1-name-04"),
    ("жэ", "Ж", "prov-t15g-u1-name-05"),
    ("зэ", "З", "prov-t15g-u1-name-06"),
    ("ка", "К", "prov-t15g-u1-name-08"),
    ("эль", "Л", "prov-t15g-u1-name-09"),
]
TYPED_PROMPT = "Type the Russian name of the shown letter."
TYPED_CUE_PREFIX = "Letter "
TYPED_FEEDBACK = "Compare your spelling with the answer."


def sha(text: str) -> str:
    return hashlib.sha256(text.encode("utf-8")).hexdigest()


def canonical_parts(parts: list[str]) -> str:
    return str(len(parts)) + "{" + ";".join(f"{len(p.encode('utf-8'))}:{p}" for p in parts) + "}"


RULE = sha(canonical_parts([
    "closed-typed-response-v2",
    "finite reviewed versioned key; exact membership; trim response leading/trailing whitespace before comparison",
    "only first-letter simple case, combining acute U+0301 removal, and U+0401/U+0451 to U+0415/U+0435",
    "no inner-whitespace, punctuation, other-letter case, Unicode decomposition, spelling, synonym or fuzzy normalization",
]))


def key_digest(key_id: str, answers: list[str]) -> str:
    content = canonical_parts([
        "typed-answer-key", "1", key_id, "1",
        "a2-21-owner-trim-v2", RULE, canonical_parts(answers),
    ])
    return sha(content)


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


def voice(text: str) -> str:
    if not text:
        return text
    out = text
    replacements = [
        ("Admitted reading: ", ""),
        ("Rejected reading: ", ""),
        ("retained-example contrast", "teaching contrast"),
        ("Review admitted table names", "Review table names"),
        ("Review the complete retained-example contrast", "Review the complete teaching contrast"),
        ("the retained entry", "the entry"),
        ("The retained entry", "The entry"),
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
        ("a piece of furniture with a flat top", NOUN_SENSE),
        ("remaining upright on a base", VERB_SENSE),
        (OLD_EXAMPLE, EXAMPLE_NOUN.rstrip(".")),
        (OLD_EXAMPLE.rstrip("."), EXAMPLE_NOUN.rstrip(".")),
        ("Книга лежит на столе", EXAMPLE_NOUN.rstrip(".")),
    ]
    for old, new in replacements:
        out = out.replace(old, new)
    # Drop leftover double spaces from removals.
    out = re.sub(r" {2,}", " ", out)
    return out


def learner_texts(pack: dict) -> set[str]:
    texts: set[str] = set()

    def walk(obj) -> None:
        if isinstance(obj, dict):
            for value in obj.values():
                walk(value)
        elif isinstance(obj, list):
            for value in obj:
                walk(value)
        elif isinstance(obj, str) and obj.strip():
            texts.add(obj)

    unit = next(u for u in pack["units"] if u["number"] == UNIT)
    walk(unit)
    for item in pack["items"]:
        if str(item.get("objectiveId", "")).startswith("obj-u30") or item["id"].startswith("u30-"):
            walk(item)
    for example in pack["examples"]:
        if str(example.get("objectiveId", "")).startswith("obj-u30") or example["id"].startswith("ex-u30"):
            walk(example)
    return texts


def coverage(pack: dict, records: dict, objective: str, key: str, text: str, template: dict) -> None:
    if not text or any(
        r.get("shippedText") == text and r.get("unitNumber") == UNIT for r in pack["provenanceRecords"]
    ):
        return
    item_id = f"prov-ca-t19e-{key}"
    if len(item_id) > 80:
        item_id = f"prov-ca-t19e-{sha(key)[:16]}"
    if item_id in records and records[item_id].get("shippedText") != text:
        item_id = f"prov-ca-t19e-{sha(key + text)[:16]}"
    if item_id in records:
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
    pack["provenanceRecords"].append(record)
    records[item_id] = record


def retire_stale_ca(pack: dict, live: set[str]) -> int:
    kept = []
    removed = 0
    for record in pack["provenanceRecords"]:
        if (
            record.get("unitNumber") == UNIT
            and str(record.get("itemId", "")).startswith("prov-ca-")
            and not str(record.get("itemId", "")).startswith("prov-ca-t19e-")
            and record.get("shippedText")
            and record["shippedText"] not in live
            and record.get("recordType") in (None, "label", "instruction", "feedback", "coverage")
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


def build_dictionary_span() -> tuple[str, list[dict]]:
    apps = [
        {
            "cue": "столом",
            "answer": NOUN_SENSE,
            "distractors": [VERB_SENSE, "a part-of-speech label does not state the furniture sense"],
        },
        {
            "cue": "на столе",
            "answer": NOUN_SENSE,
            "distractors": [VERB_SENSE, "a part-of-speech label does not state the furniture sense"],
        },
        {
            "cue": "стоит",
            "answer": VERB_SENSE,
            "distractors": [NOUN_SENSE, "a part-of-speech label does not state the furniture sense"],
        },
        {
            "cue": EXAMPLE_NOUN,
            "answer": NOUN_SENSE,
            "distractors": [VERB_SENSE, "a part-of-speech label does not state the furniture sense"],
        },
    ]
    lines = [
        "Headword стол",
        "Part of speech noun",
        "Forms стол, стола, столу, столом, столе",
        f"Sense {NOUN_SENSE}",
        f"Example {EXAMPLE_NOUN}",
        "Headword стоять",
        "Part of speech verb",
        "Forms стоять, стою, стоит, стоял",
        f"Sense {VERB_SENSE}",
        f"Example {EXAMPLE_VERB}",
        "The cue alone does not state the sense. A part-of-speech label or a row of forms does not state it either.",
        "Read the governed entry. Match an inflected form or an example to the sense in that same entry.",
        "Return to the sense that the same entry gives for the inflected form.",
        "Which English sense does the entry give for this inflected furniture form?",
        "столом",
        NOUN_SENSE,
        VERB_SENSE,
        "a part-of-speech label does not state the furniture sense",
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
    ]
    span = "\n".join(lines)
    for app in apps:
        assert app["cue"] in span and app["answer"] in span
        assert all(d in span for d in app["distractors"])
    return span, apps


def rewrite_phase3_hosts(pack: dict, record_id: str, span: str, apps: list[dict], binding: str) -> str:
    digest = sha(span)
    for record in pack["provenanceRecords"]:
        if record.get("sourceRecordId") != record_id:
            continue
        record["originalSourceText"] = span
        record["sourceHash"] = digest
        shipped = record.get("shippedText") or ""
        if shipped:
            new_shipped = voice(shipped)
            # Keep Russian fragments that belong to the new span.
            if OLD_EXAMPLE.rstrip(".") in shipped or "Книга лежит на столе" in shipped:
                new_shipped = shipped.replace(OLD_EXAMPLE, EXAMPLE_NOUN).replace(
                    OLD_EXAMPLE.rstrip("."), EXAMPLE_NOUN.rstrip(".")
                ).replace("Книга лежит на столе", EXAMPLE_NOUN.rstrip("."))
            if "a piece of furniture with a flat top" in shipped:
                new_shipped = new_shipped.replace("a piece of furniture with a flat top", NOUN_SENSE)
            if "remaining upright on a base" in shipped:
                new_shipped = new_shipped.replace("remaining upright on a base", VERB_SENSE)
            record["shippedText"] = new_shipped
            record["contentHash"] = sha(new_shipped)
        syn = record.get("synthesis")
        if syn:
            syn = copy.deepcopy(syn)
            syn["objectiveOrClaimBinding"] = binding
            syn["applications"] = copy.deepcopy(apps)
            record["synthesis"] = syn
    for cap in pack["sourceCapabilities"]:
        if cap.get("sourceRecordId") == record_id:
            cap["exactSpan"] = span
            cap["sourceHash"] = digest
    return digest


def update_dictionary_items(pack: dict) -> None:
    mapping = {
        "u30-g-dictionary-1": (
            "столом",
            NOUN_SENSE,
            [NOUN_SENSE, VERB_SENSE, "a part-of-speech label does not state the furniture sense"],
            "ENTRY_FORM_TO_SENSE",
            False,
            "Which English sense does the entry give for this inflected furniture form?",
        ),
        "u30-i-dictionary-1": (
            "на столе",
            NOUN_SENSE,
            [NOUN_SENSE, VERB_SENSE, "a part-of-speech label does not state the furniture sense"],
            "ENTRY_FORM_TO_SENSE",
            True,
            "Which English sense does the entry give for the inflected form in this phrase?",
        ),
        "u30-i-dictionary-2": (
            "стоит",
            VERB_SENSE,
            [VERB_SENSE, NOUN_SENSE, "a part-of-speech label does not state the furniture sense"],
            "ENTRY_VERB_FORM_TO_SENSE",
            True,
            "Which English sense does the entry give for this inflected standing form?",
        ),
        "u30-i-dictionary-3": (
            EXAMPLE_NOUN,
            NOUN_SENSE,
            [NOUN_SENSE, VERB_SENSE, "a part-of-speech label does not state the furniture sense"],
            "ENTRY_EXAMPLE_TO_SENSE",
            True,
            "Which English sense does the entry give for this example sentence?",
        ),
    }
    by_id = {i["id"]: i for i in pack["items"]}
    for item_id, (cue, answer, options, feature, independent, prompt) in mapping.items():
        item = by_id[item_id]
        item["prompt"] = prompt
        item["promptLetter"] = cue
        item["answer"] = answer
        item["options"] = options
        item["feedback"] = f"The entry sense is {answer}."
        item["distractorRationales"] = [
            "" if opt == answer else (
                f"{opt} belongs to the other entry, not this form."
                if opt in (NOUN_SENSE, VERB_SENSE)
                else "A part-of-speech label alone does not give the sense."
            )
            for opt in options
        ]
        if item.get("assessment"):
            a = item["assessment"]
            a["testedFeature"] = feature
            a["independent"] = independent
            a["relationKind"] = "STATED_APPLICATION"
            a["whyAnswerDemonstratesObjective"] = answer
            a["distractorDifference"] = item["distractorRationales"][:]
            a["contrastMembers"] = options[:]
            a["cueLanguage"] = "ru"

    # Keep 4/5 in the pack for Aud57 planted fixtures, but scrub governance wording
    # and leave them out of the required objective list.
    for item_id in ("u30-i-dictionary-4", "u30-i-dictionary-5"):
        item = by_id[item_id]
        item["prompt"] = voice(item.get("prompt") or "")
        item["feedback"] = voice(item.get("feedback") or "")
        item["answer"] = voice(item.get("answer") or "")
        item["options"] = [voice(o) for o in item.get("options") or []]
        item["distractorRationales"] = [
            "" if not r else voice(r) if not r.startswith("Rejected reading:") else (
                "A part-of-speech label alone does not give the sense."
                if "label" in r else "A row of forms alone does not give the sense."
                if "row" in r or "forms" in r else f"{r.split(':',1)[-1].strip()} is not supported by the label alone."
            )
            for r in (item.get("distractorRationales") or [])
        ]


def scrub_unit_strings(pack: dict) -> None:
    unit = next(u for u in pack["units"] if u["number"] == UNIT)
    unit["topicSummary"] = voice(unit.get("topicSummary") or "")
    unit["shortLabel"] = voice(unit.get("shortLabel") or "")
    unit["mappingNote"] = voice(unit.get("mappingNote") or "").replace("PENDING_CURRICULUM_REVIEWER", "pending curriculum reviewer")
    # mappingNote still cannot contain governance terms like admitted/frozen/retained
    unit["mappingNote"] = re.sub(
        r"\b(?:admitted|frozen|retained)\b", "", unit["mappingNote"], flags=re.I
    )
    unit["mappingNote"] = re.sub(r" {2,}", " ", unit["mappingNote"]).strip()

    for session in unit.get("sessions") or []:
        session["title"] = voice(session.get("title") or "")
        for step in session.get("steps") or []:
            step["title"] = voice(step.get("title") or "")
            if step.get("body"):
                step["body"] = voice(step["body"])

    for item in pack["items"]:
        if not (item["id"].startswith("u30-") or str(item.get("objectiveId", "")).startswith("obj-u30")):
            continue
        if item["id"] in (
            "u30-g-dictionary-1",
            "u30-i-dictionary-1",
            "u30-i-dictionary-2",
            "u30-i-dictionary-3",
            "u30-i-dictionary-4",
            "u30-i-dictionary-5",
        ):
            continue  # handled above
        for field in ("prompt", "feedback", "answer", "promptLetter"):
            if item.get(field):
                item[field] = voice(item[field])
        if item.get("options"):
            item["options"] = [voice(o) for o in item["options"]]
        if item.get("distractorRationales"):
            item["distractorRationales"] = [voice(r) if r else r for r in item["distractorRationales"]]
        a = item.get("assessment")
        if a:
            for field in ("whyAnswerDemonstratesObjective",):
                if a.get(field):
                    a[field] = voice(a[field])
            if a.get("distractorDifference"):
                a["distractorDifference"] = [voice(x) if x else x for x in a["distractorDifference"]]
            if a.get("contrastMembers"):
                a["contrastMembers"] = [voice(x) for x in a["contrastMembers"]]

    for example in pack["examples"]:
        if example["id"].startswith("ex-u30") or str(example.get("objectiveId", "")).startswith("obj-u30"):
            if example.get("display"):
                example["display"] = voice(example["display"])
                if "Книга лежит на столе" in example["display"]:
                    example["display"] = EXAMPLE_NOUN.rstrip(".")

    # Shared attribution reference: keep licence text; scrub governance if any.
    for ref in pack["references"]:
        if ref["id"] == "ref-u2630-attribution":
            for field in ("title", "summary", "detail"):
                if ref.get(field):
                    # Do not strip licence words; only clear governance terms.
                    val = ref[field]
                    for term in ("admitted", "frozen", "retained"):
                        val = re.sub(rf"\b{term}\b", "", val, flags=re.I)
                    ref[field] = re.sub(r" {2,}", " ", val).strip()


def retire_dictionary_label_checks(pack: dict) -> None:
    unit = next(u for u in pack["units"] if u["number"] == UNIT)
    objective = next(o for o in unit["objectives"] if o["id"] == DICT_OBJ)
    objective["title"] = "Use the dictionary entry"
    retired = {"u30-i-dictionary-4", "u30-i-dictionary-5"}
    objective["checkItemIds"] = [i for i in objective["checkItemIds"] if i not in retired]
    for session in unit["sessions"]:
        if session["id"] != "u30-s-dictionary":
            continue
        session["title"] = "Use the dictionary entry"
        for step in session["steps"]:
            if step["kind"] == "CHECK" and step.get("itemIds"):
                step["itemIds"] = [i for i in step["itemIds"] if i not in retired]


def attach_typed_letter_names(pack: dict) -> list[str]:
    by_id = {r["itemId"]: r for r in pack["provenanceRecords"]}
    forms = []
    for name, letter, citation in FORMS:
        record = by_id[citation]
        if record["shippedText"] != name:
            raise SystemExit(f"{citation} ships {record['shippedText']!r}, not {name!r}")
        forms.append((name, letter, citation, record))

    for index, (name, letter, citation, record) in enumerate(forms):
        copy_rec = dict(record)
        copy_rec["itemId"] = f"prov-u30-recall-form-{index}"
        copy_rec["unitNumber"] = UNIT
        copy_rec["objectiveId"] = LETTER_OBJ
        pack["provenanceRecords"].append(copy_rec)

    template = next(r for r in pack["provenanceRecords"] if r["itemId"] == "prov-ca-4-1")
    item_ids = []
    for index, (name, letter, citation, _) in enumerate(forms):
        item_id = f"u30-i-type-{index}"
        item_ids.append(item_id)
        cue = f"{TYPED_CUE_PREFIX}{letter}"
        key_id = f"key-{item_id}"
        # Cue label coverage (English)
        note = (
            f"New English wording authored on {DATE} ({TASK}); it did not exist before that date. "
            "It covers the wording only; Russian facts are cited from frozen source records.\n" + cue
        )
        cue_rec = copy.deepcopy(template)
        cue_rec["itemId"] = f"prov-ca-t19e-u30-type-cue-{index}"
        cue_rec["unitNumber"] = UNIT
        cue_rec["objectiveId"] = LETTER_OBJ
        cue_rec["recordType"] = "label"
        cue_rec["sourceRecordId"] = f"ca-coverage:{LETTER_OBJ}:type-cue-{index}"
        cue_rec["shippedText"] = cue
        cue_rec["originalSourceText"] = note
        cue_rec["sourceHash"] = sha(note)
        cue_rec["contentHash"] = sha(cue)
        cue_rec["transformation"] = "content-audit research synthesis"
        cue_rec["attribution"] = f"Russian Companion content-audit research synthesis. English text authored for {TASK}."
        syn = copy.deepcopy(cue_rec.get("synthesis") or {})
        syn["bibliography"] = note
        syn["authorshipDeclaration"] = note
        syn["objectiveOrClaimBinding"] = f"{LETTER_OBJ}:typed-form"
        syn["applications"] = []
        cue_rec["synthesis"] = syn
        pack["provenanceRecords"].append(cue_rec)

        pack["items"].append({
            "id": item_id,
            "kind": "TYPED_FORM",
            "language": "en",
            "prompt": TYPED_PROMPT,
            "promptLetter": cue,
            "options": [],
            "answer": name,
            "feedback": TYPED_FEEDBACK,
            "objectiveId": LETTER_OBJ,
            "sourceId": by_id[citation]["sourceId"],
            "reviewStatus": "IMPLEMENTED_PENDING_FINAL_AUDIT",
            "containsGeneratedRussian": False,
            "keyCitation": f"prov-u30-recall-form-{index}",
            "typedAnswerKey": {
                "id": key_id,
                "version": 1,
                "acceptedAnswers": [name],
                "schema": 1,
                "review": {
                    "reviewer": "prepared by Cursor (implementer); final audit pending",
                    "status": "IMPLEMENTED_PENDING_FINAL_AUDIT",
                    "reviewedDigest": key_digest(key_id, [name]),
                },
            },
        })

    unit = next(u for u in pack["units"] if u["number"] == UNIT)
    objective = next(o for o in unit["objectives"] if o["id"] == LETTER_OBJ)
    for item_id in item_ids:
        if item_id not in objective["checkItemIds"]:
            objective["checkItemIds"].append(item_id)

    # Ensure a check step lists the typed items (Units 21-27 pattern).
    for session in unit["sessions"]:
        if session["id"] != "u30-s-letter-names":
            continue
        check = next((s for s in session["steps"] if s["kind"] == "CHECK"), None)
        rem = next((s for s in session["steps"] if s["kind"] == "REMEDIATE"), None)
        if check is not None:
            check.setdefault("itemIds", [])
            for item_id in item_ids:
                if item_id not in check["itemIds"]:
                    check["itemIds"].append(item_id)
            if rem is not None and rem["id"] not in (check.get("remediationStepIds") or []):
                # Link remediation if the schema uses that field on the step.
                pass
        # Add a dedicated typed check step if remediation linkage is required.
        if not any(s.get("id") == "u30-st-check-typed" for s in session["steps"]):
            rem_id = rem["id"] if rem else "u30-st-rem-letter-names"
            session["steps"].append({
                "id": "u30-st-check-typed",
                "kind": "CHECK",
                "title": "Type the letter names",
                "body": "Type each Russian letter name. Stress marks are optional when you type.",
                "itemIds": item_ids[:],
                "exampleIds": [],
                "remediationStepIds": [rem_id],
            })
            if "u30-st-check-typed" not in (objective.get("practiceStepIds") or []):
                # Keep practice as guided; typed lives in checkItemIds only.
                pass
    return item_ids


def set_binder_tutor(pack: dict) -> None:
    unit = next(u for u in pack["units"] if u["number"] == UNIT)
    names = "\n".join(f"{name} — typed letter name from this unit" for name, _, _ in FORMS)
    unit["binderTask"] = {
        "id": "binder-u30-letter-names-dictionary",
        "objectiveIds": [
            "obj-u30-letter-names",
            "obj-u30-abbrev-examples",
            "obj-u30-address-marks",
            "obj-u30-abbreviation",
            "obj-u30-particle",
            "obj-u30-capstone",
            "obj-u30-dictionary",
        ],
        "prompt": "Write the eight typed letter names from this unit, then compare with the model.",
        "modelAnswer": names,
    }
    unit["tutorTask"] = {
        "id": "tutor-u30-letter-names-dictionary",
        "bring": "Bring your binder work. Practise the letter names and the dictionary sense checks from this unit.",
    }


def drop_sense_length_gate() -> None:
    text = VALIDATOR.read_text(encoding="utf-8")
    old = text
    text = text.replace(
        "                sense.length >= 12 &&\n",
        "                sense.isNotBlank() &&\n",
        1,
    )
    text = text.replace(
        "        if (cue.isBlank() || answer.length < 12) return false\n",
        "        if (cue.isBlank() || answer.isBlank()) return false\n",
        1,
    )
    if text == old:
        raise SystemExit("V2Validator sense/answer length patch failed")
    VALIDATOR.write_text(text, encoding="utf-8")


def patch_kotlin_hashes(dictionary_hash: str, tuple_hash: str) -> None:
    phase3 = PHASE3.read_text(encoding="utf-8")
    phase32, n1 = re.subn(
        r'(val DICTIONARY = Admission\(\n\s*recordId = "phase3:dictionary-use",\n\s*sourceHash = ")[0-9a-f]+(")',
        rf"\g<1>{dictionary_hash}\2",
        phase3,
        count=1,
    )
    phase32, n2 = re.subn(
        r'(val DICTIONARY = Admission\([\s\S]*?independentFeatures = setOf\()[\s\S]*?(\),)',
        r'''\1
            "ENTRY_FORM_TO_SENSE",
            "ENTRY_VERB_FORM_TO_SENSE",
            "ENTRY_EXAMPLE_TO_SENSE",
        \2''',
        phase32,
        count=1,
    )
    if n1 != 1 or n2 != 1:
        raise SystemExit(f"Phase3Sources DICTIONARY patch failed n1={n1} n2={n2}")
    PHASE3.write_text(phase32, encoding="utf-8")

    pins = TUPLE_PINS.read_text(encoding="utf-8")
    pins2, n3 = re.subn(
        r'(private const val DICTIONARY_APPLICATIONS = ")[0-9a-f]+(")',
        rf"\g<1>{tuple_hash}\2",
        pins,
        count=1,
    )
    if n3 != 1:
        raise SystemExit("OriginalApplicationTuplePins DICTIONARY patch failed")
    TUPLE_PINS.write_text(pins2, encoding="utf-8")


def rewrite_citations(pack: dict) -> None:
    typed = [i for i in pack["items"] if i["kind"].startswith("TYPED")]
    lines = ["item\tprompt\tkey\tcitation\tsourceId\tsourceRecordId"]
    records = {r["itemId"]: r for r in pack["provenanceRecords"]}

    def clean(value: str) -> str:
        return value.replace("\t", " ").replace("\n", "\\n")

    for item in typed:
        cited = [(item["answer"], item["keyCitation"])]
        cited.extend(item.get("acceptedAnswerCitations", {}).items())
        for text, citation in cited:
            record = records[citation]
            lines.append("\t".join(clean(v) for v in [
                item["id"], item["prompt"], text, record["itemId"], record["sourceId"], record["sourceRecordId"],
            ]))
    CITATIONS.write_text("\n".join(lines) + "\n", encoding="utf-8")


def shrink_allowlist() -> None:
    text = ALLOWLIST.read_text(encoding="utf-8")
    kept = []
    for line in text.splitlines(keepends=True):
        if line.startswith("30 |") and (
            "Книга лежит на столе" in line or "| сущ |" in line or line.rstrip().endswith("| сущ | UNATTESTED")
        ):
            continue
        if "30 |" in line and "сущ" in line and "UNATTESTED" in line:
            continue
        kept.append(line)
    new = "".join(kept)
    ALLOWLIST.write_text(new, encoding="utf-8")
    if ALLOWLIST_ASSET.exists():
        ALLOWLIST_ASSET.write_text(new, encoding="utf-8")


def append_findings() -> None:
    rows = [
        'D17b,Unit 30 dictionary label checks,OWNER_ACCEPTED,T19e,Product Owner,2026-11-30,"u30-i-dictionary-4/5 (POS_LABEL_INSUFFICIENT, FORMS_ROW_INSUFFICIENT) retired; no frozen-supported semantic redesign distinct from form-to-sense checks; taught by the Penguin book; deferred to S2 (D17b/D75b)."',
        'D77e,Unit 30 short gloss length,OWNER_ACCEPTED,T19e,Product Owner,2026-11-30,"Sense-length >= 12 and answer-length < 12 gates dropped for dictionary-use (D17b); senses taken from OpenRussian N:32 and V:11."',
    ]
    existing = FINDINGS.read_text(encoding="utf-8")
    for row in rows:
        key = row.split(",", 2)[1]
        if key not in existing:
            existing = existing.rstrip() + "\n" + row + "\n"
    FINDINGS.write_text(existing, encoding="utf-8")


def main() -> None:
    pack = loads(CURRICULUM.read_text(encoding="utf-8"))
    if any(i["id"] == "u30-i-type-0" for i in pack["items"]):
        raise SystemExit("typed forms already present; refuse double apply")

    drop_sense_length_gate()

    span, apps = build_dictionary_span()
    dictionary_hash = rewrite_phase3_hosts(
        pack, "phase3:dictionary-use", span, apps, f"{DICT_OBJ}:dictionary-use"
    )
    tuple_hash = applications_tuple_hash(apps)

    update_dictionary_items(pack)
    retire_dictionary_label_checks(pack)
    scrub_unit_strings(pack)
    attach_typed_letter_names(pack)
    set_binder_tutor(pack)

    # English option provenance: formatting/labels, never selection.
    for record in pack["provenanceRecords"]:
        if record.get("unitNumber") != UNIT:
            continue
        shipped = record.get("shippedText") or ""
        if record.get("transformation") == "selection" and shipped and not any(
            "\u0400" <= ch <= "\u04FF" for ch in shipped
        ):
            record["transformation"] = "formatting"

    unit = next(u for u in pack["units"] if u["number"] == UNIT)
    live = learner_texts(pack)
    template = next(r for r in pack["provenanceRecords"] if r["itemId"] == "prov-ca-4-1")
    records = {r["itemId"]: r for r in pack["provenanceRecords"]}
    for session in unit["sessions"]:
        for step in session["steps"]:
            if step.get("body"):
                obj = DICT_OBJ if "dictionary" in step["id"] else (
                    LETTER_OBJ if "letter" in step["id"] or "typed" in step["id"] else "obj-u30-capstone"
                )
                coverage(pack, records, obj, step["id"], step["body"], template)
            if step.get("title"):
                coverage(pack, records, LETTER_OBJ, f"{step['id']}-title", step["title"], template)
    for item in pack["items"]:
        if not item["id"].startswith("u30-"):
            continue
        obj = item.get("objectiveId") or DICT_OBJ
        for field in ("prompt", "feedback", "answer"):
            if item.get(field):
                coverage(pack, records, obj, f"{item['id']}-{field}", item[field], template)
        for opt in item.get("options") or []:
            coverage(pack, records, obj, f"{item['id']}-opt-{sha(opt)[:8]}", opt, template)
        for rat in item.get("distractorRationales") or []:
            if rat:
                coverage(pack, records, obj, f"{item['id']}-rat-{sha(rat)[:8]}", rat, template)
    if unit.get("binderTask"):
        coverage(pack, records, LETTER_OBJ, "binder-prompt", unit["binderTask"]["prompt"], template)
        coverage(pack, records, LETTER_OBJ, "binder-model", unit["binderTask"]["modelAnswer"], template)
    if unit.get("tutorTask"):
        coverage(pack, records, LETTER_OBJ, "tutor-bring", unit["tutorTask"]["bring"], template)

    removed = retire_stale_ca(pack, learner_texts(pack))

    CURRICULUM.write_text(dumps(pack), encoding="utf-8")
    CHECKS.write_text(json.dumps(pack["contentChecks"], ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    rewrite_citations(loads(CURRICULUM.read_text(encoding="utf-8")))
    patch_kotlin_hashes(dictionary_hash, tuple_hash)
    shrink_allowlist()
    append_findings()

    fresh = loads(CURRICULUM.read_text(encoding="utf-8"))
    typed = [i for i in fresh["items"] if i["id"].startswith("u30-i-type-")]
    obj = next(o for u in fresh["units"] if u["number"] == 30 for o in u["objectives"] if o["id"] == DICT_OBJ)
    print(
        f"typed_u30={len(typed)} dict_checks={obj['checkItemIds']} removed_ca={removed} "
        f"dictionary={dictionary_hash[:12]} tuple={tuple_hash[:12]}"
    )


if __name__ == "__main__":
    main()
