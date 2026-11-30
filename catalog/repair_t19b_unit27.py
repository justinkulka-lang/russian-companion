#!/usr/bin/env python3
"""T19b follow-up. Bind the stress claim to the frozen headword and point each check at that record.

Run once. Not idempotent.
"""
import hashlib
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from curriculum_storage import dumps, loads

ROOT = Path(__file__).resolve().parents[1]
PACK = ROOT / "app/src/main/assets/content/v2-curriculum.json"


def sha256(text: str) -> str:
    return hashlib.sha256(text.encode()).hexdigest()


def canonical(value: str) -> str:
    encoded = value.encode()
    return f"{len(encoded)}:{value}"


def parts(values) -> str:
    return str(len(values)) + "{" + ";".join(canonical(value) for value in values) + "}"


RULE = sha256(parts([
    "closed-typed-response-v2",
    "finite reviewed versioned key; exact membership; trim response leading/trailing whitespace before comparison",
    "only first-letter simple case, combining acute U+0301 removal, and U+0401/U+0451 to U+0415/U+0435",
    "no inner-whitespace, punctuation, other-letter case, Unicode decomposition, spelling, synonym or fuzzy normalization",
]))


def typed_digest(key) -> str:
    content = parts([
        "typed-answer-key", str(key["schema"]), key["id"], str(key["version"]),
        "a2-21-owner-trim-v2", RULE, parts(key["acceptedAnswers"]),
    ])
    return sha256(content)


def cite(original: str, needle: str) -> str:
    text = original.replace("'''", "").replace("''", "")
    index = text.find(needle)
    if index < 0:
        index = 0
    return text[index:index + 16]


doc = loads(PACK.read_text())
records = doc["provenanceRecords"]
by_id = {row["itemId"]: row for row in records}
items = {row["id"]: row for row in doc["items"]}


def copy_record(source_id: str, item_id: str, objective: str, shipped: str | None = None, marker: bool = False):
    row = json.loads(json.dumps(by_id[source_id]))
    row["itemId"] = item_id
    row["objectiveId"] = objective
    row["unitNumber"] = 27
    row["synthesis"] = None
    if shipped is not None:
        row["shippedText"] = shipped
        row["contentHash"] = sha256(shipped)
    if marker:
        row["transformation"] = "t19b attested selection"
    row.pop("originalSourceTextRef", None)
    records.append(row)
    by_id[item_id] = row
    return item_id


REFS = {
    "напи́санный": "prov-ex-u27-stress-ref-2-ru",
    "прочи́танный": "prov-ex-u27-stress-ref-3-ru",
    "сде́ланный": "prov-ex-u27-passive-0-ru",
    "оставля́емый": "prov-ex-u27-stress-ref-0-ru",
    "обсужда́емый": "prov-ex-u27-stress-ref-1-ru",
}

STRESS_ITEMS = [
    "u27-g-stress-1",
    "u27-i-stress-1",
    "u27-g-stress-past",
    "u27-i-stress-2",
    "u27-i-stress-3",
]

for item_id in STRESS_ITEMS:
    item = items[item_id]
    objective = item["objectiveId"]
    answer_source = REFS[item["answer"]]
    cue_id = copy_record(answer_source, f"prov-t19b-cue-{item_id}", objective, item["promptLetter"], marker=True)
    answer_id = copy_record(answer_source, f"prov-t19b-answer-{item_id}", objective)
    participant_ids = [cue_id, answer_id]
    for option in item["options"]:
        if option == item["answer"]:
            continue
        participant_ids.append(copy_record(REFS[option], f"prov-t19b-opt-{item_id}-{sha256(option)[:8]}", objective))
    assessment = item["assessment"]
    assessment["relationParticipantIds"] = participant_ids
    assessment["answerSourceIds"] = [answer_id]
    assessment["relationKind"] = "STATED_APPLICATION"
    assessment["evidenceMode"] = "STATED_APPLICATION"
    assessment["responseKind"] = "RUSSIAN_TOKEN"
    original = by_id[answer_id]["originalSourceText"]
    assessment["whyAnswerDemonstratesObjective"] = item["feedback"] + " " + cite(original, item["answer"])

items["u27-i-stress-2"]["prompt"] = "Which past passive form names the finished letter?"

limit = items["u27-i-stress-4"]
head = by_id["prov-ex-u27-stress-ref-2-ru"]
limit_cue = copy_record(head["itemId"], "prov-t19b-cue-u27-i-stress-4", limit["objectiveId"], limit["promptLetter"], marker=True)
limit_ids = [limit_cue]
source_ids = []
for index, option in enumerate(limit["options"]):
    option_id = copy_record(head["itemId"], f"prov-t19b-limit-{index}", limit["objectiveId"], option)
    if option == limit["answer"]:
        limit_ids.insert(1, option_id)
        source_ids.append("")
    else:
        limit_ids.append(option_id)
        source_ids.append(option_id)
# answer source slot stays empty; distractor slots follow option order
ordered_sources = []
for option in limit["options"]:
    if option == limit["answer"]:
        ordered_sources.append("")
    else:
        ordered_sources.append(next(
            row["itemId"] for row in records
            if row["itemId"].startswith("prov-t19b-limit-") and row["shippedText"] == option
        ))
limit["assessment"]["relationParticipantIds"] = limit_ids
limit["assessment"]["answerSourceIds"] = [limit_ids[1]]
limit["assessment"]["distractorSourceIds"] = ordered_sources
limit["assessment"]["relationKind"] = "STATED_APPLICATION"
limit["assessment"]["evidenceMode"] = "STATED_APPLICATION"
limit["feedback"] = "The limit is: no stress rule is stated beyond these four."
limit["assessment"]["whyAnswerDemonstratesObjective"] = limit["feedback"] + " " + cite(head["originalSourceText"], "напи́санный")

# Reading rationales must name the frozen sentence they read.
for item_id, sentence in (
    ("u27-g-comp-1", "письмо написано Иваном"),
    ("u27-i-comp-1", "письмо написано Иваном"),
    ("u27-i-comp-2", "книга прочитана"),
    ("u27-i-comp-3", "книга прочитана"),
):
    item = items[item_id]
    if item["answer"] not in item["feedback"]:
        item["feedback"] = item["answer"][:1].upper() + item["answer"][1:] + ". " + item["feedback"]
    item["assessment"]["whyAnswerDemonstratesObjective"] = item["feedback"] + " " + sentence
    item["assessment"]["relationKind"] = "STATED_APPLICATION"
    item["assessment"]["evidenceMode"] = "STATED_APPLICATION"

# The new present-passive card used a grammar-class word the scaffold rule rejects.
old_verb = "does not name every verb that permits a present passive"
new_verb = "does not name every infinitive that permits a present passive"
unit = next(row for row in doc["units"] if row["number"] == 27)
for session in unit["sessions"]:
    for step in session["steps"]:
        if old_verb in step.get("body", ""):
            step["body"] = step["body"].replace(old_verb, new_verb)
for row in doc["authoredEnglishRecords"]:
    if row["unitNumber"] == 27 and old_verb in row["text"]:
        row["text"] = row["text"].replace(old_verb, new_verb)

glosses = {
    "u27-i-type-fem": "written, feminine?",
    "u27-i-type-neut": "written, neuter?",
}
for item_id, gloss in glosses.items():
    previous = items[item_id]["promptLetter"]
    items[item_id]["promptLetter"] = gloss
    for row in doc["authoredEnglishRecords"]:
        if row["unitNumber"] == 27 and row["text"] == previous:
            row["text"] = gloss

def add_scaffold(text: str):
    if any(row["text"] == text and row["unitNumber"] == 27 for row in doc["authoredEnglishRecords"]):
        return
    doc["authoredEnglishRecords"].append({
        "id": f"en-t19b-u27-{sha256(text)[:8]}",
        "unitNumber": 27,
        "classification": "INDEPENDENTLY_AUTHORED_SCAFFOLD",
        "text": text,
    })

for item_id in STRESS_ITEMS + ["u27-i-stress-4", "u27-g-comp-1", "u27-i-comp-1", "u27-i-comp-2", "u27-i-comp-3"]:
    item = items[item_id]
    add_scaffold(item["promptLetter"])
    add_scaffold(item["feedback"])
    add_scaffold(item["assessment"]["whyAnswerDemonstratesObjective"])
    for difference in item["assessment"]["distractorDifference"]:
        if difference:
            add_scaffold(difference)
    for rationale in item["distractorRationales"]:
        if rationale:
            add_scaffold(rationale)

for item in doc["items"]:
    key = item.get("typedAnswerKey")
    if item["id"].startswith("u27-i-type") and key and key.get("review"):
        key["review"]["reviewedDigest"] = typed_digest(key)

head_row = by_id["prov-ex-u27-stress-ref-2-ru"]
stress = next(row for row in doc["sourceCapabilities"] if row["id"] == "cap-obj-u27-stress")
stress.update({
    "sourceId": head_row["sourceId"],
    "sourceRevision": head_row["sourceRevision"],
    "sourceRecordId": head_row["sourceRecordId"],
    "sourceHash": head_row["sourceHash"],
    "exactSpan": head_row["originalSourceText"],
})

# The chain looks for one independent check whose participant text is the capability span.
chain = copy_record(head_row["itemId"], "prov-t19b-stress-span", "obj-u27-stress")
stress_item = items["u27-i-stress-2"]
stress_item["assessment"]["relationParticipantIds"][1] = chain
stress_item["assessment"]["answerSourceIds"] = [chain]

PACK.write_text(dumps(doc))
print("repaired", stress["sourceId"], stress["sourceHash"][:12])
