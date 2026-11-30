#!/usr/bin/env python3
"""T19c (D77c): Unit 28 timing live claims use frozen R14 episodes; drop unattested sentences."""
import gzip
import hashlib
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from curriculum_storage import dumps, loads

ROOT = Path(__file__).resolve().parents[1]
PACK = ROOT / "app/src/main/assets/content/v2-curriculum.json"
FIXTURE = ROOT / "app/src/test/resources/unit28-historical-probes.json.gz"
VECHERA = ROOT / "catalog/sources/units-26-30/wikisource/vechera-5336197.txt"
SOURCE = "src-ruwikisource-vechera-5336197"
REVISION = "5336197"
LICENSE = "Public domain"
LICENSE_URL = "https://ru.wikisource.org/w/index.php?title=Викитека:Авторские_права&oldid=5723825"
# Filled from an existing vechera timing record at runtime.
NATIVE_ATTR = None
NATIVE_SHARE = None
NATIVE_RECORD_TYPE = "example"
URL = "https://ru.wikisource.org/w/index.php?title=Вечера_у_княгини_Старобельской_(Чернышевский)&oldid=5336197"

TIMING_HASH = "f5a8d1c819401c77eafb9cce88010acdfbee067ae3f9da640bc55ba464bb2c16"
TIMING_RECORD = f"vechera-timing-full-paragraph:{TIMING_HASH}"
FUTURE_HASH = "a9d6f9252b8355bf7ded66ff1a28183fa22d24ae50e10931f8ecd07c25a9b9c8"
FUTURE_RECORD = f"vechera-timing-future-acceptance:{FUTURE_HASH}"

doc = loads(PACK.read_text())
unit = next(u for u in doc["units"] if u["number"] == 28)
items = {i["id"]: i for i in doc["items"]}
records = doc["provenanceRecords"]
timing_host = next(r for r in records if r.get("sourceHash") == TIMING_HASH and r.get("originalSourceText"))
timing_span = timing_host["originalSourceText"]
NATIVE_ATTR = timing_host["attribution"]
NATIVE_SHARE = timing_host["shareAlikeTreatment"]
NATIVE_RECORD_TYPE = timing_host.get("recordType", "example")
assert hashlib.sha256(timing_span.encode()).hexdigest() == TIMING_HASH
future_span = next(line for line in VECHERA.read_text().splitlines() if "выслушав его" in line)
assert hashlib.sha256(future_span.encode()).hexdigest() == FUTURE_HASH

GUIDED_IMP = "отдыхал читая"
INDEP_IMP = "устав писать ложился на\xa0диван и\xa0отдыхал читая"
GUIDED_PERF = "устав писать ложился на\xa0диван"
INDEP_PERF = "примете, выслушав его"

assert GUIDED_IMP in timing_span and INDEP_IMP in timing_span and GUIDED_PERF in timing_span
assert INDEP_PERF in future_span


def sha256(text: str) -> str:
    return hashlib.sha256(text.encode()).hexdigest()


def step(sid: str):
    for session in unit["sessions"]:
        for st in session["steps"]:
            if st["id"] == sid:
                return st
    raise KeyError(sid)


# Historical probes before live text changes.
probe_ids = [
    "u28-g-imperfective-adverb-0",
    "u28-i-imperfective-adverb-1",
    "u28-i-imperfective-adverb-2",
    "u28-g-perfective-adverb-0",
    "u28-i-perfective-adverb-1",
    "u28-i-perfective-adverb-2",
]
probe = {
    "items": {iid: items[iid] for iid in probe_ids},
    "steps": {
        sid: step(sid)["body"]
        for sid in (
            "u28-st-teach-imperfective-adverb-1",
            "u28-st-teach-imperfective-adverb-2",
            "u28-st-teach-imperfective-timing-context",
            "u28-st-rem-imperfective-adverb",
            "u28-st-teach-perfective-adverb-1",
            "u28-st-teach-perfective-adverb-2",
            "u28-st-teach-perfective-adverb-3",
            "u28-st-teach-perfective-timing-context",
            "u28-st-rem-perfective-adverb",
        )
    },
    "capabilities": {
        c["id"]: c
        for c in doc["sourceCapabilities"]
        if c["id"] in ("cap-obj-u28-imperfective-adverb", "cap-obj-u28-perfective-adverb")
    },
}
FIXTURE.write_bytes(gzip.compress(json.dumps(probe, ensure_ascii=False).encode()))


def add_scaffold(text: str) -> None:
    if any(r.get("text") == text for r in doc["authoredEnglishRecords"]):
        return
    doc["authoredEnglishRecords"].append(
        {
            "id": f"en-t19c-u28-{sha256(text)[:8]}",
            "unitNumber": 28,
            "text": text,
            "classification": "INDEPENDENTLY_AUTHORED_SCAFFOLD",
        }
    )


def upsert_record(item_id: str, objective: str, shipped: str, span: str, record_id: str, source_hash: str) -> str:
    existing = next((r for r in records if r["itemId"] == item_id), None)
    row = {
        "itemId": item_id,
        "unitNumber": 28,
        "objectiveId": objective,
        "recordType": NATIVE_RECORD_TYPE,
        "sourceId": SOURCE,
        "sourceRevision": REVISION,
        "sourceRecordId": record_id,
        "shippedText": shipped,
        "originalSourceText": span,
        "transformation": "selection",
        "licenseId": LICENSE,
        "licenseUrl": LICENSE_URL,
        "attribution": NATIVE_ATTR,
        "shareAlikeTreatment": NATIVE_SHARE,
        "sourceHash": source_hash,
        "contentHash": sha256(shipped),
        "reviewStatus": "IMPLEMENTED_PENDING_FINAL_AUDIT",
    }
    if existing:
        existing.clear()
        existing.update(row)
    else:
        records.append(row)
    return item_id


def upsert_english(item_id: str, objective: str, text: str, host_record_id: str, host_hash: str) -> str:
    """English option/answer text bound to the same frozen host span."""
    span = timing_span if host_hash == TIMING_HASH else future_span
    return upsert_record(item_id, objective, text, span, host_record_id, host_hash)


def retarget(item, prompt_letter, options, answer, prompt, feedback, feature, independent, objective, record_id, source_hash):
    item["promptLetter"] = prompt_letter
    item["options"] = options
    item["answer"] = answer
    item["prompt"] = prompt
    item["feedback"] = feedback
    item["sourceId"] = SOURCE
    item["containsGeneratedRussian"] = False
    cue_id = f"prov-t19c-{item['id']}-cue"
    answer_id = f"prov-t19c-{item['id']}-answer"
    host_span = timing_span if source_hash == TIMING_HASH else future_span
    upsert_record(cue_id, objective, prompt_letter, host_span, record_id, source_hash)
    upsert_english(answer_id, objective, answer, record_id, source_hash)
    participants = [cue_id, answer_id]
    rationales = []
    differences = []
    distractor_sources = []
    for index, option in enumerate(options):
        if option == answer:
            rationales.append("")
            differences.append("")
            distractor_sources.append("")
            continue
        line = f"The competing description is {option}."
        rationales.append(line)
        differences.append(line)
        add_scaffold(line)
        add_scaffold(option)
        did = f"prov-t19c-{item['id']}-d{index}"
        upsert_english(did, objective, option, record_id, source_hash)
        participants.append(did)
        distractor_sources.append(did)
    assessment = item.setdefault("assessment", {})
    assessment.update(
        {
            "testedFeature": feature,
            "independent": independent,
            "relationKind": "STATED_APPLICATION",
            "relationParticipantIds": participants,
            "answerSourceIds": [answer_id],
            "distractorSourceIds": distractor_sources,
            "distractorDifference": differences,
            "contrastMembers": list(options),
            "whyAnswerDemonstratesObjective": feedback,
        }
    )
    item["distractorRationales"] = rationales
    for text in (prompt, feedback, answer, *options):
        add_scaffold(text)


# --- Live capabilities ---
def set_cap(cap_id, objective, claim, span, record_id, source_hash):
    for cap in doc["sourceCapabilities"]:
        if cap["id"] == cap_id:
            cap.update(
                {
                    "unitNumber": 28,
                    "objectiveId": objective,
                    "supportedClaim": claim,
                    "sourceId": SOURCE,
                    "sourceRevision": REVISION,
                    "sourceRecordId": record_id,
                    "sourceHash": source_hash,
                    "exactSpan": span,
                }
            )
            return
    raise KeyError(cap_id)


set_cap(
    "cap-obj-u28-imperfective-adverb",
    "obj-u28-imperfective-adverb",
    "imperfective-verbal-adverb",
    timing_span,
    TIMING_RECORD,
    TIMING_HASH,
)
set_cap(
    "cap-obj-u28-perfective-adverb",
    "obj-u28-perfective-adverb",
    "perfective-verbal-adverb",
    future_span,
    FUTURE_RECORD,
    FUTURE_HASH,
)

# --- Items ---
retarget(
    items["u28-g-imperfective-adverb-0"],
    GUIDED_IMP,
    [
        "simultaneous with the main predicate",
        "an absolute present label",
        "a different subject from the main verb",
    ],
    "simultaneous with the main predicate",
    "Which English description identifies the relative timing in this clause?",
    "In отдыхал читая, simultaneous with the main predicate matches the overlapping rest and reading.",
    "IMPERFECTIVE_ADVERB_SIMULTANEOUS",
    False,
    "obj-u28-imperfective-adverb",
    TIMING_RECORD,
    TIMING_HASH,
)
retarget(
    items["u28-i-imperfective-adverb-1"],
    INDEP_IMP,
    [
        "simultaneous with the main predicate",
        "an absolute present label",
        "a different subject from the main verb",
    ],
    "simultaneous with the main predicate",
    "Which English description identifies the timing of reading in this longer clause?",
    "In устав писать ложился на диван и отдыхал читая, reading overlaps resting: simultaneous with the main predicate.",
    "IMPERFECTIVE_ADVERB_SIMULTANEOUS",
    True,
    "obj-u28-imperfective-adverb",
    TIMING_RECORD,
    TIMING_HASH,
)
retarget(
    items["u28-i-imperfective-adverb-2"],
    INDEP_IMP,
    [
        "the reader and the resting person are the same person",
        "two unrelated people perform the actions",
        "the clause leaves the actor unnamed in the wider episode",
    ],
    "the reader and the resting person are the same person",
    "Which English description identifies the shared actor in this clause?",
    "In this resting-and-reading episode, the reader and the resting person are the same person: Павел Сергеич Вязовский.",
    "VERBAL_ADVERB_SHARED_SUBJECT",
    True,
    "obj-u28-imperfective-adverb",
    TIMING_RECORD,
    TIMING_HASH,
)
retarget(
    items["u28-g-perfective-adverb-0"],
    GUIDED_PERF,
    [
        "anterior to a past main action",
        "an absolute present label",
        "a different subject from the main verb",
    ],
    "anterior to a past main action",
    "Which English description identifies the relative timing in this clause?",
    "In устав писать ложился на диван, becoming tired of writing comes before lying down: anterior to a past main action.",
    "PERFECTIVE_ADVERB_ANTERIOR",
    False,
    "obj-u28-perfective-adverb",
    TIMING_RECORD,
    TIMING_HASH,
)
# Guided perfective uses the timing paragraph, not the future span — keep cue on timing host.
# Re-bind guided perfective cue/answers onto timing hash (already done above with TIMING_*).

retarget(
    items["u28-i-perfective-adverb-1"],
    INDEP_PERF,
    [
        "anterior to a future main action",
        "an absolute present label",
        "hearing happens at the same time as acceptance",
    ],
    "anterior to a future main action",
    "Which English description identifies the timing in this future clause?",
    "In примете, выслушав его, hearing precedes the prospective acceptance: anterior to a future main action.",
    "PERFECTIVE_ADVERB_ANTERIOR",
    True,
    "obj-u28-perfective-adverb",
    FUTURE_RECORD,
    FUTURE_HASH,
)
retarget(
    items["u28-i-perfective-adverb-2"],
    INDEP_PERF,
    [
        "the same addressee hears and may accept",
        "the speaker who hopes also performs the hearing",
        "two unrelated people perform the actions",
    ],
    "the same addressee hears and may accept",
    "Which English description identifies who hears and may accept?",
    "In примете, выслушав его, the same addressee hears and may accept; the verbal adverb shares that actor.",
    "VERBAL_ADVERB_SHARED_SUBJECT",
    True,
    "obj-u28-perfective-adverb",
    FUTURE_RECORD,
    FUTURE_HASH,
)

# Guided perfective capability is the future span for live claim identity, but guided practice
# still uses the past R14 clause. Keep a timing-span host record for guided practice provenance.
upsert_record(
    "prov-t19c-u28-g-perfective-host",
    "obj-u28-perfective-adverb",
    GUIDED_PERF,
    timing_span,
    TIMING_RECORD,
    TIMING_HASH,
)

# --- Teaching / remediation (attested Russian only; no assessment commentary) ---
TEACH = {
    "u28-st-teach-imperfective-adverb-1": (
        "An imperfective verbal adverb names an accompanying action. In отдыхал читая, "
        "reading goes on during resting. Relative timing follows the main predicate; "
        "читая is not an absolute present label on its own. Forms such as думая and учась "
        "are imperfective verbal-adverb shapes."
    ),
    "u28-st-teach-imperfective-adverb-2": (
        "In устав писать ложился на диван и отдыхал читая, the wider episode names "
        "Павел Сергеич Вязовский as the actor. The reader and the resting person are the same person. "
        "The verbal adverb does not introduce a second unrelated actor."
    ),
    "u28-st-teach-imperfective-timing-context": (
        "Keep the guided clause отдыхал читая distinct from the longer independent clause "
        "устав писать ложился на диван и отдыхал читая. Both come from the same resting-and-reading episode."
    ),
    "u28-st-teach-perfective-adverb-1": (
        "A perfective verbal adverb names an earlier circumstance for its main action. "
        "In устав писать ложился на диван, becoming tired of writing comes before lying down."
    ),
    "u28-st-teach-perfective-adverb-2": (
        "A future main action can follow a perfective verbal adverb. In примете, выслушав его, "
        "hearing precedes the prospective acceptance. That ordering is relative to the main verb, "
        "not an absolute present label."
    ),
    "u28-st-teach-perfective-adverb-3": (
        "In примете, выслушав его, the same addressee hears and may accept. "
        "Do not attach the verbal adverb to the speaker who hopes."
    ),
    "u28-st-teach-perfective-timing-context": (
        "Keep the guided past clause устав писать ложился на диван distinct from the "
        "independent future clause примете, выслушав его."
    ),
}
for sid, body in TEACH.items():
    st = step(sid)
    st["body"] = body
    add_scaffold(body)

# Remediation copies teaching bodies in order (Unit28TimingTransferTest).
imp_teach = [
    step(s)["body"]
    for s in (
        "u28-st-teach-imperfective-adverb-1",
        "u28-st-teach-imperfective-adverb-2",
        "u28-st-teach-imperfective-timing-context",
    )
]
perf_teach = [
    step(s)["body"]
    for s in (
        "u28-st-teach-perfective-adverb-1",
        "u28-st-teach-perfective-adverb-2",
        "u28-st-teach-perfective-adverb-3",
        "u28-st-teach-perfective-timing-context",
    )
]
step("u28-st-rem-imperfective-adverb")["body"] = "\n\n".join(imp_teach)
step("u28-st-rem-perfective-adverb")["body"] = "\n\n".join(perf_teach)
add_scaffold(step("u28-st-rem-imperfective-adverb")["body"])
add_scaffold(step("u28-st-rem-perfective-adverb")["body"])

# --- Content check item prompts ---
cc = next(c for c in doc["contentChecks"] if c["id"] == "unit28-timing")
# Add future source for perfective independent checks.
future_sources = [
    {
        "unitNumber": 28,
        "objectiveId": "obj-u28-perfective-adverb",
        "sourceId": SOURCE,
        "sourceRevision": REVISION,
        "sourceRecordId": FUTURE_RECORD,
        "sourceHash": FUTURE_HASH,
        "shippedText": INDEP_PERF,
        "transformation": "selection",
        "licenseId": LICENSE,
        "id": "prov-u28-timing-native-perfective-future-clause",
        "textMatch": "CONTAINS",
    }
]
# Keep existing timing sources; append future if missing.
if not any(s.get("id") == "prov-u28-timing-native-perfective-future-clause" for s in cc["sources"]):
    cc["sources"].extend(future_sources)
upsert_record(
    "prov-u28-timing-native-perfective-future-clause",
    "obj-u28-perfective-adverb",
    INDEP_PERF,
    future_span,
    FUTURE_RECORD,
    FUTURE_HASH,
)

for entry in cc["items"]:
    iid = entry["id"]
    if iid == "u28-i-imperfective-adverb-1":
        entry["prompt"] = INDEP_IMP
        entry["answer"] = "simultaneous with the main predicate"
    elif iid == "u28-i-imperfective-adverb-2":
        entry["prompt"] = INDEP_IMP
        entry["answer"] = "the reader and the resting person are the same person"
    elif iid == "u28-i-perfective-adverb-1":
        entry["prompt"] = INDEP_PERF
        entry["answer"] = "anterior to a future main action"
    elif iid == "u28-i-perfective-adverb-2":
        entry["prompt"] = INDEP_PERF
        entry["answer"] = "the same addressee hears and may accept"
    elif iid == "u28-g-imperfective-adverb-0":
        entry["prompt"] = GUIDED_IMP
    elif iid == "u28-g-perfective-adverb-0":
        entry["prompt"] = GUIDED_PERF

PACK.write_text(dumps(doc))
print("applied t19c unit28 live timing claims")
print("fixture", FIXTURE)
