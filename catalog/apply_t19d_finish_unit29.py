#!/usr/bin/env python3
"""T19d finish Unit 29 (D77d, D78a).

1. Retire the four unfrozen punctuation checks (D75b) and reading stays rebuilt.
2. Add nine typed forms on obj-u29-bookish-note (Units 21-27 pattern: check step
   linked to remediation; feature-valid closed checks already on that objective).
3. Replace Anna register/reading learner Russian with frozen G:2169 and V:47 text.
4. Rebuild phase3 bookish-register / bookish-reading spans and pins.
5. D78a: retire stale Unit 29 prov-ca-* whose shipped text no longer ships; add
   prov-ca-t19d-* coverage for new English card text.
6. English option/cue labels use formatting / content-audit label transformations.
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
FINDINGS = ROOT / "audit/FINDINGS_DISPOSITION.csv"

TASK, DATE = "T19d", "2026-11-30"
UNIT = 29

RETIRED_PUNCT = [
    "u29-i-punctuation-after",
    "u29-i-punctuation-pronoun",
    "u29-i-punctuation-cause",
    "u29-i-punctuation-terminal",
]
CONTEXT_EXAMPLES = [
    "ex-u29-punctuation-context-after",
    "ex-u29-punctuation-context-pronoun",
    "ex-u29-punctuation-context-cause",
    "ex-u29-punctuation-context-terminal",
]
FORMS = [
    ("думая", "prov-ex-u28-imperfective-adverb-0-ru"),
    ("учась", "prov-ex-u28-imperfective-adverb-1-ru"),
    ("сказав", "prov-ex-u28-perfective-adverb-0-ru"),
    ("научившись", "prov-ex-u28-perfective-adverb-1-ru"),
    ("войдя", "prov-ex-u28-perfective-adverb-2-ru"),
    ("устав писать", "prov-ex-u28-readings-0-ru"),
    ("отдыхал читая", "prov-u28-readings-rem-r2"),
    ("стоит", "prov-ex-u28-readings-1-ru"),
    ("сложа руки", "prov-ex-u28-readings-1-en"),
]
BOOKISH_OBJ = "obj-u29-bookish-note"
CUE = "Type this form."
PROMPT = "Type the Russian form described."
FEEDBACK = "Compare your spelling with the answer."

# Frozen Russian (verbatim).
BOOKISH = "Пообедав, я пошёл гулять"
ORDINARY = "Я пообедал и пошёл гулять"
PASSIVE = "письмо написано Иваном"
ACTOR = "Павел Сергеич Вязовский"
BEFORE_REST = "устав писать"
DURING_REST = "отдыхал читая"
RESUME = "потом опять садился писать"
ROUTINE = "устав писать ложился на\u00a0диван и\u00a0отдыхал читая, потом опять садился писать"

ANNA_RU = [
    "Закончив письмо, Анна пошла на почту.",
    "Анна закончила письмо и пошла на почту.",
    "Закончив письмо, Анна пошла на почту и отправила его.",
    "Написанное письмо лежит на столе.",
    "Закончив письмо",
    "Анна пошла на почту",
    "отправила его",
    "Анна",
]


def sha(text: str) -> str:
    return hashlib.sha256(text.encode("utf-8")).hexdigest()


def canonical_text(value: str) -> str:
    return f"{len(value.encode('utf-8'))}:{value}"


def canonical_parts(parts: list[str]) -> str:
    return str(len(parts)) + "{" + ";".join(canonical_text(p) for p in parts) + "}"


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


def replace_anna(text: str) -> str:
    if not text:
        return text
    out = text
    replacements = [
        ("Закончив письмо, Анна пошла на почту и отправила его.", ROUTINE + "."),
        ("Закончив письмо, Анна пошла на почту.", BOOKISH),
        ("Анна закончила письмо и пошла на почту.", ORDINARY),
        ("Написанное письмо лежит на столе.", PASSIVE),
        ("Закончив письмо, Анна пошла на почту", BOOKISH),
        ("Анна закончила письмо и пошла на почту", ORDINARY),
        ("Написанное письмо лежит на столе", PASSIVE),
        ("Закончив письмо", BEFORE_REST),
        ("пошла на почту", DURING_REST),
        ("отправила его", RESUME),
        ("Анна", ACTOR),
        ("Anna", "Pavel"),
        ("she finished the letter before leaving", "he grows tired of writing before he lies down"),
        ("she went to the post office after finishing", "he rests and reads together"),
        ("she sent the letter from the post office", "he sits down to write again afterward"),
        ("Anna is the person who did the actions", "the named man performs the quoted routine"),
        ("the letter went to the post office alone", "the housekeeper performs the quoted routine"),
        ("the post office wrote the letter", "unrelated actors perform the quoted routine"),
        ("she sent the letter before writing it", "he reads before he grows tired of writing"),
        ("she left before the letter existed", "he lies down before writing"),
        ("she stayed at the table after finishing", "he only writes while resting"),
        ("she finished the letter at the market", "he only reads before the rest"),
        ("she left the letter at home", "he continues resting afterward"),
        ("she received a letter at home", "he starts an activity absent from the excerpt"),
        ("what Anna finished, where she went, and what she sent", "what he does before resting, during rest, and afterward"),
        ("finishing the letter", "finishing the meal"),
        ("post office", "rest"),
        ("Admitted reading: ", ""),
        ("Rejected reading: ", ""),
    ]
    for old, new in replacements:
        out = out.replace(old, new)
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
        if str(item.get("objectiveId", "")).startswith("obj-u29") or item["id"].startswith("u29-"):
            walk(item)
    for example in pack["examples"]:
        if str(example.get("objectiveId", "")).startswith("obj-u29") or example["id"].startswith("ex-u29"):
            walk(example)
    return texts


def coverage(pack: dict, records: dict, objective: str, key: str, text: str, template: dict) -> None:
    if not text or any(r.get("shippedText") == text and r.get("unitNumber") == UNIT for r in pack["provenanceRecords"]):
        return
    item_id = f"prov-ca-t19d-{key}"
    if len(item_id) > 80:
        item_id = f"prov-ca-t19d-{sha(key)[:16]}"
    if item_id in records and records[item_id].get("shippedText") != text:
        item_id = f"prov-ca-t19d-{sha(key + text)[:16]}"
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
    record["sourceRecordId"] = f"ca-coverage:{objective}:{key}"
    record["shippedText"] = text
    record["originalSourceText"] = note + "\n" + text
    record["sourceHash"] = sha(record["originalSourceText"])
    record["contentHash"] = sha(text)
    record["transformation"] = "content-audit research synthesis"
    record["synthesis"] = {
        "bibliography": note,
        "authorshipDeclaration": note + f' New text: "{text}"',
        "objectiveOrClaimBinding": f"{objective}:coverage",
        "sourceDateOrVersion": "2026-10-08",
        "applications": [],
        "finalAudit": {"artifactIdentity": "", "disposition": ""},
    }
    pack["provenanceRecords"].append(record)
    records[item_id] = record


def retire_stale_ca(pack: dict, live: set[str]) -> int:
    kept = []
    removed = 0
    for record in pack["provenanceRecords"]:
        if (
            record.get("unitNumber") == UNIT
            and str(record.get("itemId", "")).startswith("prov-ca-")
            and not str(record.get("itemId", "")).startswith("prov-ca-t19d-")
            and record.get("shippedText")
            and record["shippedText"] not in live
            and record.get("recordType") in (None, "label", "instruction", "feedback", "coverage")
        ):
            # Keep rule-context and capability-bound synthesis hosts.
            sid = record.get("sourceRecordId", "")
            if sid.startswith("ca-rule-context:") or sid.startswith("phase3:"):
                kept.append(record)
                continue
            if sid.startswith("ca-corrected-capability:"):
                kept.append(record)
                continue
            removed += 1
            continue
        kept.append(record)
    pack["provenanceRecords"] = kept
    return removed


def build_register_span() -> tuple[str, list[dict]]:
    apps = [
        {
            "cue": "Пообедав",
            "answer": "the adverbial word opens the bookish sentence",
            "distractors": [
                "the finite coordination is the ordinary option in this pair",
                "a passive participle is outside this bookish pair",
            ],
        },
        {
            "cue": BOOKISH,
            "answer": "the adverbial opening is the bookish option in this pair",
            "distractors": [
                "the finite coordination is the ordinary option in this pair",
                "appearance in writing is outside this bookish pair",
            ],
        },
        {
            "cue": ORDINARY,
            "answer": "the finite coordination is the ordinary option in this pair",
            "distractors": [
                "the adverbial opening is the bookish option in this pair",
                "appearance in writing is outside this bookish pair",
            ],
        },
        {
            "cue": PASSIVE,
            "answer": "a passive participle is outside this bookish pair",
            "distractors": [
                "the adverbial opening is the bookish option in this pair",
                "the finite coordination is the ordinary option in this pair",
            ],
        },
        {
            "cue": "a sentence that is only on paper",
            "answer": "appearance in writing is outside this bookish pair",
            "distractors": [
                "the adverbial opening is the bookish option in this pair",
                "a passive participle is outside this bookish pair",
            ],
        },
        {
            "cue": "an adverbial in a different sentence",
            "answer": "this pair does not license every adverbial as bookish",
            "distractors": [
                "every adverbial participle is bookish in every sentence",
                "appearance in writing is outside this bookish pair",
            ],
        },
    ]
    lines = [
        "In this admitted pair, the adverbial opening is the bookish option and the finite coordination is the ordinary option.",
        "A passive participle, text that is merely on paper, or a different sentence does not extend this pair.",
        "This pair is not a universal stylistic rule.",
        "Return to the adverbial opening versus the finite coordination in this pair.",
        BOOKISH,
        "the adverbial opening is the bookish option in this pair",
        ORDINARY,
        "the finite coordination is the ordinary option in this pair",
        "Which English description identifies the opening word of the bookish sentence in this pair?",
        "Пообедав",
        "the adverbial word opens the bookish sentence",
        "a passive participle is outside this bookish pair",
        "Which English description identifies the bookish option in this admitted pair?",
        "appearance in writing is outside this bookish pair",
        "Which English description identifies the ordinary option in this admitted pair?",
        "Which English description identifies a passive participle that is outside this admitted pair?",
        PASSIVE,
        "Which English description identifies text that is merely on paper?",
        "a sentence that is only on paper",
        "Which English description states the limit of this admitted pair?",
        "an adverbial in a different sentence",
        "this pair does not license every adverbial as bookish",
        "every adverbial participle is bookish in every sentence",
        "Пообедав,",
        "я пошёл гулять",
        "Я пообедал и пошёл гулять",
    ]
    span = "\n".join(lines)
    for app in apps:
        assert app["cue"] in span and app["answer"] in span
        assert all(d in span for d in app["distractors"])
    return span, apps


def build_reading_span() -> tuple[str, list[dict]]:
    apps = [
        {
            "cue": ACTOR,
            "answer": "the named man performs the quoted routine",
            "distractors": [
                "the housekeeper performs the quoted routine",
                "unrelated actors perform the quoted routine",
            ],
        },
        {
            "cue": BEFORE_REST,
            "answer": "he grows tired of writing before he lies down",
            "distractors": [
                "he reads before he grows tired of writing",
                "he lies down before writing",
            ],
        },
        {
            "cue": DURING_REST,
            "answer": "he rests and reads together",
            "distractors": [
                "he only writes while resting",
                "he only reads before the rest",
            ],
        },
        {
            "cue": RESUME,
            "answer": "he sits down to write again afterward",
            "distractors": [
                "he continues resting afterward",
                "he starts an activity absent from the excerpt",
            ],
        },
    ]
    lines = [
        "Read the passage for the actions, not for whether the style is bookish.",
        "Register classification is a different objective and does not answer these readings.",
        "Return to what he does before resting, during rest, and afterward.",
        ROUTINE + ".",
        ACTOR,
        "the named man performs the quoted routine",
        "the housekeeper performs the quoted routine",
        "unrelated actors perform the quoted routine",
        BEFORE_REST,
        "he grows tired of writing before he lies down",
        "he reads before he grows tired of writing",
        "he lies down before writing",
        DURING_REST,
        "he rests and reads together",
        "he only writes while resting",
        "he only reads before the rest",
        RESUME,
        "he sits down to write again afterward",
        "he continues resting afterward",
        "he starts an activity absent from the excerpt",
        "Which English reading matches the person who acts in this passage?",
        "Which English reading matches what happens before he lies down?",
        "Which English reading matches which activities happen together during his rest?",
        "Which English reading matches what he resumes afterward?",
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
        if record.get("shippedText") and any(a in (record.get("shippedText") or "") for a in ANNA_RU):
            record["shippedText"] = replace_anna(record["shippedText"])
            record["contentHash"] = sha(record["shippedText"])
        syn = record.get("synthesis")
        if syn:
            syn = copy.deepcopy(syn)
            syn["objectiveOrClaimBinding"] = binding
            syn["applications"] = copy.deepcopy(apps)
            # Drop admitted/rejected boilerplate from bibliography if present.
            for field in ("bibliography", "authorshipDeclaration"):
                if syn.get(field):
                    syn[field] = replace_anna(syn[field])
            record["synthesis"] = syn
    for cap in pack["sourceCapabilities"]:
        if cap.get("sourceRecordId") == record_id:
            cap["exactSpan"] = span
            cap["sourceHash"] = digest
    return digest


def update_register_items(pack: dict) -> None:
    mapping = {
        "u29-g-register-1": ("Пообедав", "the adverbial word opens the bookish sentence",
                             ["the adverbial word opens the bookish sentence",
                              "the finite coordination is the ordinary option in this pair",
                              "a passive participle is outside this bookish pair"]),
        "u29-i-register-1": (BOOKISH, "the adverbial opening is the bookish option in this pair",
                             ["the adverbial opening is the bookish option in this pair",
                              "the finite coordination is the ordinary option in this pair",
                              "appearance in writing is outside this bookish pair"]),
        "u29-i-register-2": (ORDINARY, "the finite coordination is the ordinary option in this pair",
                             ["the finite coordination is the ordinary option in this pair",
                              "the adverbial opening is the bookish option in this pair",
                              "appearance in writing is outside this bookish pair"]),
        "u29-i-register-3": (PASSIVE, "a passive participle is outside this bookish pair",
                             ["a passive participle is outside this bookish pair",
                              "the adverbial opening is the bookish option in this pair",
                              "the finite coordination is the ordinary option in this pair"]),
        "u29-i-register-4": ("a sentence that is only on paper", "appearance in writing is outside this bookish pair",
                             ["appearance in writing is outside this bookish pair",
                              "the adverbial opening is the bookish option in this pair",
                              "a passive participle is outside this bookish pair"]),
        "u29-i-register-5": ("an adverbial in a different sentence", "this pair does not license every adverbial as bookish",
                             ["this pair does not license every adverbial as bookish",
                              "every adverbial participle is bookish in every sentence",
                              "appearance in writing is outside this bookish pair"]),
    }
    for item in pack["items"]:
        if item["id"] not in mapping:
            continue
        cue, answer, options = mapping[item["id"]]
        item["promptLetter"] = cue
        item["answer"] = answer
        item["options"] = options
        item["feedback"] = f"{cue} — {answer}."
        item["distractorRationales"] = [
            "" if opt == answer else f"{opt} — a different reading of this pair."
            for opt in options
        ]
        if item.get("assessment"):
            a = item["assessment"]
            a["whyAnswerDemonstratesObjective"] = answer
            a["distractorDifference"] = [
                "" if opt == answer else f"{opt}: a different reading of this pair."
                for opt in options
            ]
            a["contrastMembers"] = options[:]
            # Keep relationKind / features; refresh cue language for Russian cues.
            if any(ch.encode("utf-8")[0] >= 0xD0 for ch in cue if ord(ch) > 127) or any(
                "\u0400" <= ch <= "\u04FF" for ch in cue
            ):
                a["cueLanguage"] = "ru"
            else:
                a["cueLanguage"] = "rule"


def update_reading_items(pack: dict) -> None:
    mapping = {
        "u29-g-reading-1": (
            ACTOR,
            "the named man performs the quoted routine",
            [
                "the named man performs the quoted routine",
                "the housekeeper performs the quoted routine",
                "unrelated actors perform the quoted routine",
            ],
            "AGENT_NAMED_MAN",
            False,
        ),
        "u29-i-reading-1": (
            BEFORE_REST,
            "he grows tired of writing before he lies down",
            [
                "he grows tired of writing before he lies down",
                "he reads before he grows tired of writing",
                "he lies down before writing",
            ],
            "GREW_TIRED_OF_WRITING",
            True,
        ),
        "u29-i-reading-2": (
            DURING_REST,
            "he rests and reads together",
            [
                "he rests and reads together",
                "he only writes while resting",
                "he only reads before the rest",
            ],
            "RESTING_AND_READING",
            True,
        ),
        "u29-i-reading-3": (
            RESUME,
            "he sits down to write again afterward",
            [
                "he sits down to write again afterward",
                "he continues resting afterward",
                "he starts an activity absent from the excerpt",
            ],
            "RESUMED_WRITING",
            True,
        ),
    }
    by_id = {i["id"]: i for i in pack["items"]}
    # Ensure reading-3 exists (may have been removed in earlier WIP).
    if "u29-i-reading-3" not in by_id and "u29-i-reading-2" in by_id:
        clone = copy.deepcopy(by_id["u29-i-reading-2"])
        clone["id"] = "u29-i-reading-3"
        pack["items"].append(clone)
        by_id["u29-i-reading-3"] = clone
    for item_id, (cue, answer, options, feature, independent) in mapping.items():
        item = by_id[item_id]
        item["prompt"] = {
            "u29-g-reading-1": "Which English reading matches the person who acts in this passage?",
            "u29-i-reading-1": "Which English reading matches what happens before he lies down?",
            "u29-i-reading-2": "Which English reading matches which activities happen together during his rest?",
            "u29-i-reading-3": "Which English reading matches what he resumes afterward?",
        }[item_id]
        item["promptLetter"] = cue
        item["answer"] = answer
        item["options"] = options
        item["feedback"] = f"{cue} — {answer}."
        item["distractorRationales"] = [
            "" if opt == answer else f"{opt} — a different reading of this passage."
            for opt in options
        ]
        if not item.get("assessment"):
            item["assessment"] = {}
        a = item["assessment"]
        a["testedFeature"] = feature
        a["independent"] = independent
        a["cueLanguage"] = "ru"
        a["evidenceMode"] = a.get("evidenceMode") or "SOURCE_SUPPLIED_PAIR"
        a["relationKind"] = "STATED_APPLICATION"
        a["whyAnswerDemonstratesObjective"] = answer
        a["distractorDifference"] = [
            "" if opt == answer else f"{opt}: a different reading of this passage."
            for opt in options
        ]
        a["contrastMembers"] = options[:]
        a["contrastSetId"] = a.get("contrastSetId") or item_id
        a["responseKind"] = a.get("responseKind") or "ENGLISH_GLOSS"


def scrub_unit_strings(pack: dict) -> None:
    unit = next(u for u in pack["units"] if u["number"] == UNIT)

    def scrub_obj(obj):
        if isinstance(obj, dict):
            for key, value in list(obj.items()):
                if isinstance(value, str):
                    obj[key] = replace_anna(value)
                else:
                    scrub_obj(value)
        elif isinstance(obj, list):
            for value in obj:
                scrub_obj(value)

    scrub_obj(unit)
    for item in pack["items"]:
        if item["id"].startswith("u29-") or str(item.get("objectiveId", "")).startswith("obj-u29"):
            scrub_obj(item)
    for example in pack["examples"]:
        if example["id"].startswith("ex-u29") or str(example.get("objectiveId", "")).startswith("obj-u29"):
            scrub_obj(example)
            if example["id"] == "ex-u29-register-1":
                example["display"] = BOOKISH
                example["note"] = "the adverbial opening is the bookish option in this pair"
            elif example["id"] == "ex-u29-register-2":
                example["display"] = ORDINARY
                example["note"] = "the finite coordination is the ordinary option in this pair"
            elif example["id"] == "ex-u29-reading-1":
                example["display"] = ACTOR
                example["note"] = "the named man in the passage"
            elif example["id"] == "ex-u29-reading-2":
                example["display"] = ROUTINE
                example["note"] = "the quoted routine from the passage"

    # Teaching bodies for register/reading (plain learner English; no Anna).
    bodies = {
        "u29-register-teach-1": (
            f"In {BOOKISH}, the opening verbal adverb is the bookish option for these events. "
            f"In {ORDINARY}, coordinated finite verbs express the same event order. "
            "A passive participle or mere appearance in writing sits outside this pair."
        ),
        "u29-register-teach-2": (
            "This pair does not license every adverbial as bookish in every sentence. "
            f"Compare {BOOKISH} with {ORDINARY}."
        ),
        "u29-register-remediate": (
            f"In {BOOKISH}, the opening verbal adverb is the bookish option for these events. "
            f"In {ORDINARY}, coordinated finite verbs express the same event order. "
            f"{PASSIVE} is a passive construction outside this pair."
        ),
        "u29-reading-teach-1": (
            f"In the passage, {ACTOR} performs the routine. "
            f"Before resting he is {BEFORE_REST}; during rest he {DURING_REST}; "
            f"afterward, {RESUME}."
        ),
        "u29-reading-teach-2": (
            "Read the actions in order. Register classification is a different objective "
            "and does not answer these readings."
        ),
        "u29-reading-remediate": (
            f"{ACTOR} performs the quoted routine. "
            f"Before he lies down: {BEFORE_REST}. During rest: {DURING_REST}. "
            f"Afterward: {RESUME}."
        ),
    }
    for session in unit["sessions"]:
        for step in session["steps"]:
            if step["id"] in bodies:
                step["body"] = bodies[step["id"]]


def attach_typed_to_bookish(pack: dict) -> list[str]:
    """Units 21-27 pattern: typed checks live on an objective that already has feature-valid checks."""
    by_id = {r["itemId"]: r for r in pack["provenanceRecords"]}
    forms = []
    for text, citation in FORMS:
        record = by_id[citation]
        if record["shippedText"] != text:
            raise SystemExit(f"{citation} ships {record['shippedText']!r}, not {text!r}")
        forms.append((text, citation, record))

    # Copy frozen form provenance into unit 29 citations.
    for index, (text, citation, record) in enumerate(forms):
        copy_rec = dict(record)
        copy_rec["itemId"] = f"prov-u29-recall-form-{index}"
        copy_rec["unitNumber"] = UNIT
        copy_rec["objectiveId"] = BOOKISH_OBJ
        pack["provenanceRecords"].append(copy_rec)

    template = next(r for r in pack["provenanceRecords"] if r["itemId"] == "prov-ca-4-1")
    note = (
        "Content-audit research note dated 2026-10-08. Bibliography includes the Gramota "
        "dictionary entries for некто and быть, the Gramota statement of vowels after hushers "
        "and ц, and Litnevskaya on the verbal adverb as search evidence for relative time. "
        "An imperfective form can report a completed event without asserting completion. "
        "Authorship: independently authored for Russian Companion. Status remains "
        "IMPLEMENTED_PENDING_FINAL_AUDIT. This note is not linguistic acceptance, mapping "
        "approval, installation, or owner acceptance. No owned-book prose, exercise, or "
        "answer key is copied.\n" + CUE
    )
    cue = dict(template)
    cue["itemId"] = "prov-ca-u29-recall-cue"
    cue["unitNumber"] = UNIT
    cue["objectiveId"] = BOOKISH_OBJ
    cue["sourceRecordId"] = f"ca-coverage:{BOOKISH_OBJ}:cue"
    cue["originalSourceText"] = note
    cue["shippedText"] = CUE
    cue["sourceHash"] = sha(note)
    cue["contentHash"] = sha(CUE)
    synthesis = dict(template.get("synthesis") or {})
    synthesis["objectiveOrClaimBinding"] = f"{BOOKISH_OBJ}:typed-form"
    synthesis["applications"] = []
    cue["synthesis"] = synthesis
    pack["provenanceRecords"].append(cue)

    item_ids = []
    for index, (text, citation, _) in enumerate(forms):
        item_id = f"u29-i-type-{index}"
        item_ids.append(item_id)
        key_id = f"key-{item_id}"
        pack["items"].append({
            "id": item_id,
            "kind": "TYPED_FORM",
            "language": "en",
            "prompt": PROMPT,
            "promptLetter": CUE,
            "options": [],
            "answer": text,
            "feedback": FEEDBACK,
            "objectiveId": BOOKISH_OBJ,
            "sourceId": by_id[citation]["sourceId"],
            "reviewStatus": "IMPLEMENTED_PENDING_FINAL_AUDIT",
            "containsGeneratedRussian": False,
            "keyCitation": f"prov-u29-recall-form-{index}",
            "typedAnswerKey": {
                "id": key_id,
                "version": 1,
                "acceptedAnswers": [text],
                "schema": 1,
                "review": {
                    "reviewer": "prepared by Cursor (implementer); final audit pending",
                    "status": "IMPLEMENTED_PENDING_FINAL_AUDIT",
                    "reviewedDigest": key_digest(key_id, [text]),
                },
            },
        })

    unit = next(u for u in pack["units"] if u["number"] == UNIT)
    objective = next(o for o in unit["objectives"] if o["id"] == BOOKISH_OBJ)
    for item_id in item_ids:
        if item_id not in objective["checkItemIds"]:
            objective["checkItemIds"].append(item_id)

    body = ". ".join(text for text, _, _ in forms) + "."
    # Teach the typed forms inside the bookish-note session before checks.
    bookish_session = next(s for s in unit["sessions"] if s["id"] == "u29-s-bookish-note")
    if not any(st["id"] == "u29-st-teach-recall" for st in bookish_session["steps"]):
        rem = next(st for st in bookish_session["steps"] if st["id"] == "u29-st-rem-bookish-note")
        # Extend remediation with the typed forms (still bound to admitted spans via copies).
        rem["body"] = rem["body"].rstrip() + "\n\n" + body
        teach = {
            "id": "u29-st-teach-recall",
            "kind": "TEACH",
            "title": "Forms to type later",
            "body": body,
            "referenceIds": ["ref-u2630-attribution"],
            "exampleIds": ["ex-u29-bookish-note-0", "ex-u29-bookish-note-1"],
            "itemIds": [],
        }
        # Insert teach before guided.
        guided_index = next(i for i, st in enumerate(bookish_session["steps"]) if st["kind"] == "GUIDED")
        bookish_session["steps"].insert(guided_index, teach)
        if "u29-st-teach-recall" not in objective["instructionStepIds"]:
            objective["instructionStepIds"].append("u29-st-teach-recall")

    # End-of-unit typed check step linked to bookish remediation (U27 shape).
    # Prefer a dedicated checks session if present; else append after reading session.
    check_step = {
        "id": "u29-st-check-typed",
        "kind": "CHECK",
        "title": "Type the forms",
        "body": "Type each form from its description.",
        "itemIds": item_ids,
        "remediationStepId": "u29-st-rem-bookish-note",
    }
    checks = next((s for s in unit["sessions"] if s["id"] == "u29-s-checks"), None)
    if checks is None:
        # Move companion directions out of reading session if needed; create checks session.
        reading = next(s for s in unit["sessions"] if s["id"] == "u29-s-gap-reading")
        trailing = [st for st in reading["steps"] if st["kind"] in ("ANKI", "BINDER", "TUTOR", "ORIENT") and "direction" in st["id"]]
        # Keep directions in reading; add checks session before them by splitting.
        checks = {
            "id": "u29-s-checks",
            "title": "End-of-unit checks",
            "estimatedMinutes": 12,
            "objectiveIds": [BOOKISH_OBJ],
            "steps": [],
        }
        unit["sessions"].append(checks)
    if not any(st["id"] == "u29-st-check-typed" for st in checks["steps"]):
        checks["steps"].insert(0, check_step)
    if BOOKISH_OBJ not in checks.get("objectiveIds", []):
        checks.setdefault("objectiveIds", []).append(BOOKISH_OBJ)

    for index in (0, 1):
        eid = f"ex-u29-recall-{index}"
        if any(e["id"] == eid for e in pack["examples"]):
            continue
        text = forms[index][0]
        pack["examples"].append({
            "id": eid,
            "kind": "LEXICAL",
            "letterId": "a",
            "display": text,
            "note": text,
            "objectiveId": BOOKISH_OBJ,
            "sourceId": forms[index][2]["sourceId"],
            "reviewStatus": "IMPLEMENTED_PENDING_FINAL_AUDIT",
        })
    return item_ids


def retire_punctuation(pack: dict) -> None:
    unit = next(u for u in pack["units"] if u["number"] == UNIT)
    program = next(e for e in pack["examples"] if e["id"] == "ex-u29-punctuation-0")
    label = program["note"]
    for example in pack["examples"]:
        if example["id"] in CONTEXT_EXAMPLES:
            example["display"] = program["display"]
            example["note"] = label
    session = next(s for s in unit["sessions"] if s["id"] == "u29-s-punctuation")
    teach = {s["id"]: s for s in session["steps"] if s["kind"] == "TEACH"}
    kept = teach["u29-st-teach-punctuation-1"]["body"]
    teach["u29-st-teach-punctuation-3"]["body"] = kept
    teach["u29-st-teach-punctuation-4"]["body"] = kept
    bodies = [s["body"] for s in session["steps"] if s["kind"] == "TEACH"]
    rem = next(s for s in session["steps"] if s["kind"] == "REMEDIATE")
    rem["body"] = "\n\n".join(bodies)
    check = next(s for s in session["steps"] if s["id"] == "u29-st-check-punctuation")
    check["itemIds"] = [i for i in check["itemIds"] if i not in RETIRED_PUNCT]
    objective = next(o for o in unit["objectives"] if o["id"] == "obj-u29-punctuation")
    objective["checkItemIds"] = [i for i in objective["checkItemIds"] if i not in RETIRED_PUNCT]
    pack["items"] = [i for i in pack["items"] if i["id"] not in RETIRED_PUNCT]
    pin = next(c for c in pack["contentChecks"] if c["id"] == "obj-u29-punctuation")
    pin["objectives"][0]["checkItemIds"] = list(objective["checkItemIds"])
    pin["items"] = [i for i in pin["items"] if i["id"] not in RETIRED_PUNCT]


def ensure_reading_objective(pack: dict) -> None:
    unit = next(u for u in pack["units"] if u["number"] == UNIT)
    objective = next(o for o in unit["objectives"] if o["id"] == "obj-u29-reading")
    for item_id in ["u29-i-reading-1", "u29-i-reading-2", "u29-i-reading-3"]:
        if item_id not in objective["checkItemIds"]:
            objective["checkItemIds"].append(item_id)
    reading_check = None
    for session in unit["sessions"]:
        for step in session["steps"]:
            if step["id"] == "u29-reading-check":
                reading_check = step
    if reading_check is not None:
        reading_check["itemIds"] = list(objective["checkItemIds"])
        if reading_check.get("remediationStepId") is None:
            reading_check["remediationStepId"] = "u29-reading-remediate"


def patch_kotlin_hashes(register_hash: str, reading_hash: str, reading_tuple: str) -> None:
    text = PHASE3.read_text(encoding="utf-8")
    text2 = re.sub(
        r'(val REGISTER = Admission\(\n\s*recordId = "phase3:bookish-register",\n\s*sourceHash = ")[0-9a-f]+(")',
        rf"\g<1>{register_hash}\2",
        text,
        count=1,
    )
    text2 = re.sub(
        r'(val READING = Admission\(\n\s*recordId = "phase3:bookish-reading",\n\s*sourceHash = ")[0-9a-f]+(")',
        rf"\g<1>{reading_hash}\2",
        text2,
        count=1,
    )
    # Update independent features for reading.
    text2 = re.sub(
        r'(val READING = Admission\([\s\S]*?independentFeatures = setOf\()[\s\S]*?(\),)',
        r'\1\n'
        r'            "GREW_TIRED_OF_WRITING",\n'
        r'            "RESTING_AND_READING",\n'
        r'            "RESUMED_WRITING",\n'
        r'        \2',
        text2,
        count=1,
    )
    if text2 == text:
        raise SystemExit("Phase3Sources.kt hash patch failed")
    PHASE3.write_text(text2, encoding="utf-8")

    pins = TUPLE_PINS.read_text(encoding="utf-8")
    pins2 = re.sub(
        r'(private const val READING_APPLICATIONS = ")[0-9a-f]+(")',
        rf"\g<1>{reading_tuple}\2",
        pins,
        count=1,
    )
    if pins2 == pins:
        raise SystemExit("OriginalApplicationTuplePins.kt patch failed")
    TUPLE_PINS.write_text(pins2, encoding="utf-8")


def append_findings() -> None:
    rows = [
        'D75b,Unit 29 unfrozen punctuation checks,OWNER_ACCEPTED,T19d,Product Owner,2026-11-30,"u29-i-punctuation-after/pronoun/cause/terminal depend on unfrozen Obosoblenie and Boltraffio pages; retired pending S1 freeze (D75b/D77d)."',
    ]
    existing = FINDINGS.read_text(encoding="utf-8")
    if "Unit 29 unfrozen punctuation checks" not in existing:
        FINDINGS.write_text(existing.rstrip() + "\n" + "\n".join(rows) + "\n", encoding="utf-8")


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


def main() -> None:
    assert key_digest("key-u26-i-type-closing", ["С уважением"]) == (
        "cc9ec3603c9c3d3912a0b3cf039a5f52c3cdcb9fc6dbe5d22b0c8f3f71a5cd38"
    )
    pack = loads(CURRICULUM.read_text(encoding="utf-8"))
    if any(i["id"] == "u29-i-type-0" for i in pack["items"]):
        raise SystemExit("typed forms already present; refuse double apply")

    retire_punctuation(pack)
    attach_typed_to_bookish(pack)

    register_span, register_apps = build_register_span()
    reading_span, reading_apps = build_reading_span()
    register_hash = rewrite_phase3_hosts(
        pack, "phase3:bookish-register", register_span, register_apps, "obj-u29-register:bookish-register"
    )
    reading_hash = rewrite_phase3_hosts(
        pack, "phase3:bookish-reading", reading_span, reading_apps, "obj-u29-reading:bookish-reading"
    )
    reading_tuple = applications_tuple_hash(reading_apps)

    update_register_items(pack)
    update_reading_items(pack)
    scrub_unit_strings(pack)
    ensure_reading_objective(pack)

    # Drop separate form-recall objective if a prior partial apply left one.
    unit = next(u for u in pack["units"] if u["number"] == UNIT)
    unit["objectives"] = [o for o in unit["objectives"] if o["id"] != "obj-u29-form-recall"]
    unit["sessions"] = [s for s in unit["sessions"] if s["id"] != "u29-s-recall"]

    # Mark English option provenance transformations as formatting/labels where they are selections of synthesis English.
    for record in pack["provenanceRecords"]:
        if record.get("unitNumber") != UNIT:
            continue
        shipped = record.get("shippedText") or ""
        if record.get("transformation") == "selection" and shipped and not any(
            "\u0400" <= ch <= "\u04FF" for ch in shipped
        ):
            record["transformation"] = "formatting"

    live = learner_texts(pack)
    template = next(r for r in pack["provenanceRecords"] if r["itemId"] == "prov-ca-4-1")
    records = {r["itemId"]: r for r in pack["provenanceRecords"]}
    # Cover new teaching bodies and feedback answers.
    for session in unit["sessions"]:
        for step in session["steps"]:
            if step.get("body"):
                coverage(pack, records, "obj-u29-register" if "register" in step["id"] else (
                    "obj-u29-reading" if "reading" in step["id"] else BOOKISH_OBJ
                ), step["id"], step["body"], template)
    for item in pack["items"]:
        if not item["id"].startswith("u29-"):
            continue
        for field in ("prompt", "feedback", "answer"):
            if item.get(field):
                coverage(pack, records, item.get("objectiveId") or BOOKISH_OBJ, f"{item['id']}-{field}", item[field], template)
        for opt in item.get("options") or []:
            coverage(pack, records, item.get("objectiveId") or BOOKISH_OBJ, f"{item['id']}-opt-{sha(opt)[:8]}", opt, template)

    removed = retire_stale_ca(pack, learner_texts(pack))
    # Final Anna sweep on unit 29 learner fields.
    blob = "\n".join(sorted(learner_texts(pack)))
    if "Анна" in blob or "Anna" in blob or "Закончив письмо" in blob:
        raise SystemExit("Anna/register residue remains in learner fields")

    CURRICULUM.write_text(dumps(pack), encoding="utf-8")
    CHECKS.write_text(json.dumps(pack["contentChecks"], ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    rewrite_citations(loads(CURRICULUM.read_text(encoding="utf-8")))
    patch_kotlin_hashes(register_hash, reading_hash, reading_tuple)
    append_findings()

    fresh = loads(CURRICULUM.read_text(encoding="utf-8"))
    typed = [i for i in fresh["items"] if i["id"].startswith("u29-i-type-")]
    print(
        f"items={len(fresh['items'])} typed_u29={len(typed)} removed_ca={removed} "
        f"register={register_hash[:12]} reading={reading_hash[:12]} tuple={reading_tuple[:12]}"
    )


if __name__ == "__main__":
    main()
