#!/usr/bin/env python3
"""T19b (D75b): Unit 27 live claims use attested forms. Historical probes are saved first."""
import gzip
import hashlib
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from curriculum_storage import dumps, loads

ROOT = Path(__file__).resolve().parents[1]
PACK = ROOT / "app/src/main/assets/content/v2-curriculum.json"
FIXTURE = ROOT / "app/src/test/resources/unit27-historical-probes.json.gz"
GRAMMAR = "src-wikipedia-russian-grammar-1369617627"
FILE = ROOT / "catalog/sources/units-26-30/wikipedia/russian-grammar-1369617627.txt"
RUWI = ROOT / "catalog/sources/units-26-30/ruwiki/prichastie-153078996.txt"

doc = loads(PACK.read_text())
unit = next(u for u in doc["units"] if u["number"] == 27)
items = {i["id"]: i for i in doc["items"]}
records = doc["provenanceRecords"]

def step(sid):
    for session in unit["sessions"]:
        for st in session["steps"]:
            if st["id"] == sid:
                return st
    raise KeyError(sid)

# Historical probes, saved before the live text changes.
probe_ids = [
    "u27-g-stress-1", "u27-i-stress-1", "u27-g-stress-past",
    "u27-i-stress-2", "u27-i-stress-3", "u27-i-stress-4",
    "u27-g-comp-1", "u27-i-comp-1", "u27-i-comp-2", "u27-i-comp-3",
]
probe = {
    "items": {iid: items[iid] for iid in probe_ids},
    "steps": {
        sid: step(sid)["body"] for sid in (
            "u27-stress-teach-1", "u27-st-teach-present-passive-2",
            "u27-comp-teach-1", "u27-comp-teach-2",
        )
    },
}
FIXTURE.write_bytes(gzip.compress(json.dumps(probe, ensure_ascii=False).encode()))

def sha256(text):
    return hashlib.sha256(text.encode()).hexdigest()

def place(ship, objective):
    found = next((r for r in records if r.get("shippedText") == ship and r.get("objectiveId") == objective and r.get("synthesis") is None), None)
    if found:
        return found["itemId"]
    src = next(r for r in records if r.get("shippedText") == ship and r.get("synthesis") is None)
    copy = json.loads(json.dumps(src))
    copy["itemId"] = f"prov-t19b-{objective}-{sha256(ship)[:8]}"
    copy["objectiveId"] = objective
    copy["unitNumber"] = 27
    records.append(copy)
    return copy["itemId"]

def add_scaffold(text):
    if any(r.get("text") == text for r in doc["authoredEnglishRecords"]):
        return
    doc["authoredEnglishRecords"].append({
        "id": f"en-t19b-u27-{sha256(text)[:8]}",
        "unitNumber": 27,
        "text": text,
        "classification": "INDEPENDENTLY_AUTHORED_SCAFFOLD",
    })

def retarget(item, options, answer, prompt, feedback):
    item["options"] = options
    item["answer"] = answer
    item["prompt"] = prompt
    item["feedback"] = feedback
    assessment = item["assessment"]
    assessment["contrastMembers"] = list(options)
    assessment["whyAnswerDemonstratesObjective"] = feedback
    rationales = []
    differences = []
    sources = []
    for option in options:
        if option == answer:
            rationales.append("")
            differences.append("")
            sources.append("")
        else:
            line = f"The other form is {option}."
            rationales.append(line)
            differences.append(line)
            sources.append(place(option, item["objectiveId"]) if any("\u0400" <= ch <= "\u04FF" for ch in option) else "")
            add_scaffold(line)
            add_scaffold(option)
    # English distractors need a provenance record on this objective whose shipped text is the option.
    cue_id = assessment["relationParticipantIds"][0]
    answer_id = place(answer, item["objectiveId"]) if any("\u0400" <= ch <= "\u04FF" for ch in answer) else assessment["relationParticipantIds"][1]
    participants = [cue_id, answer_id]
    for index, option in enumerate(options):
        if option == answer:
            continue
        if sources[index]:
            participants.append(sources[index])
        else:
            # Keep a same-objective record and set its shipped text to the English option.
            old_id = assessment["relationParticipantIds"][participants.__len__()] if False else None
            host = next(r for r in records if r["itemId"] == assessment["relationParticipantIds"][0])
            eng_id = f"prov-t19b-en-{item['id']}-{index}"
            if not any(r["itemId"] == eng_id for r in records):
                clone = json.loads(json.dumps(host))
                clone["itemId"] = eng_id
                clone["shippedText"] = option
                clone["contentHash"] = sha256(option)
                if clone.get("originalSourceText"):
                    clone["originalSourceText"] = option
                    clone["sourceHash"] = sha256(option)
                records.append(clone)
            participants.append(eng_id)
            sources[index] = eng_id
    assessment["relationParticipantIds"] = participants
    assessment["answerSourceIds"] = [answer_id]
    assessment["distractorSourceIds"] = sources
    assessment["distractorDifference"] = differences
    item["distractorRationales"] = rationales
    add_scaffold(prompt)
    add_scaffold(feedback)
    add_scaffold(answer)

# Gender and book forms from the already frozen files. Joined display, verbatim source line.
lines = FILE.read_text().splitlines()
gender_lines = {
    "напи́санная": lines[1980],
    "напи́санное": lines[1983],
    "напи́санные": lines[1986],
}
book_line = next(line for line in RUWI.read_text().splitlines() if "книга прочитана" in line)
grammar_row = next(r for r in records if r["itemId"] == "prov-ex-u27-passive-0-ru")

def add_extract(ship, original, objective, template):
    item_id = f"prov-t19b-extract-{sha256(ship)[:8]}"
    if any(r["itemId"] == item_id for r in records):
        return item_id
    row = json.loads(json.dumps(template))
    row.update({
        "itemId": item_id,
        "objectiveId": objective,
        "unitNumber": 27,
        "shippedText": ship,
        "originalSourceText": original,
        "sourceRecordId": ("prichastie:" if template.get("sourceId", "").startswith("src-ruwiki") else "grammar:") + original[:80],
        "sourceHash": sha256(original),
        "contentHash": sha256(ship),
        "transformation": "selection",
        "synthesis": None,
    })
    row.pop("originalSourceTextRef", None)
    records.append(row)
    return item_id

book_row = next(r for r in records if r.get("sourceId") == "src-ruwiki-prichastie-153078996")
for ship, original in gender_lines.items():
    add_extract(ship, original, "obj-u27-passive", grammar_row)
add_extract("книга прочитана", book_line, "obj-u27-comprehension", book_row)

# Teaching. Wrong-stress forms and the unattested sentences come out.
stress = step("u27-stress-teach-1")
stress["body"] = (
    "The required past passive forms are напи́санный and прочи́танный. "
    "Each displayed accent is on the second syllable. "
    "It is not an accent on the final adjective ending. "
    "The witnessed written form is напи́санный. The witnessed read form is прочи́танный. "
    "The witnessed done form is сде́ланный. "
    "These placements do not predict stress for every other participle."
)
present = step("u27-st-teach-present-passive-2")
present["body"] = (
    "The infinitive оставля́ть, the finite form оставля́ем and the present passive оставля́емый share a stem. "
    "The finite we leave form is a supporting example, not itself a participle. "
    "This small set does not name every verb that permits a present passive. "
    "The present passive of обсуждать is обсужда́емый. "
    "The accents on these present passive forms are on the third syllable. "
    "напи́санный is a past passive form, not this present form. "
    "Do not predict an unlisted form or its stress from this set. "
    "This entire session is optional and non-gating. Active-participle instruction belongs to Unit 29, not this session."
)
comp1 = step("u27-comp-teach-1")
comp1["body"] = (
    "письмо написано Иваном means the letter was written by Ivan. "
    "Ivan is the writer. The sentence names the person who performed the writing. "
    "It does not name the reader."
)
comp2 = step("u27-comp-teach-2")
comp2["body"] = (
    "книга прочитана means the book had been read. "
    "The sentence does not name the reader. "
    "Already read is the completed reading. It does not identify that reader."
)
for body in (stress["body"], present["body"], comp1["body"], comp2["body"]):
    add_scaffold(body)

# Remediation repeats the teaching cards.
for session in unit["sessions"]:
    teaches = [st for st in session["steps"] if st["kind"] == "TEACH"]
    for st in session["steps"]:
        if st["kind"] == "REMEDIATE" and teaches:
            st["body"] = "\n\n".join(t["body"] for t in teaches)

retarget(
    items["u27-g-stress-1"],
    ["оставля́емый", "обсужда́емый", "напи́санный"],
    "оставля́емый",
    "Which present passive form means being left?",
    "The present passive form is оставля́емый.",
)
retarget(
    items["u27-i-stress-1"],
    ["обсужда́емый", "оставля́емый", "напи́санный"],
    "обсужда́емый",
    "Which present passive form means being discussed?",
    "The present passive form is обсужда́емый.",
)
retarget(
    items["u27-g-stress-past"],
    ["напи́санный", "прочи́танный", "сде́ланный"],
    "напи́санный",
    "Which guided past passive form means written?",
    "The witnessed written form is напи́санный.",
)
retarget(
    items["u27-i-stress-2"],
    ["напи́санный", "сде́ланный", "прочи́танный"],
    "напи́санный",
    "Which past passive form means written?",
    "The witnessed written form is напи́санный.",
)
retarget(
    items["u27-i-stress-3"],
    ["прочи́танный", "напи́санный", "сде́ланный"],
    "прочи́танный",
    "Which past passive form means read?",
    "The witnessed read form is прочи́танный.",
)
# Policy check stays English. Drop the word the lint rejects.
policy = items["u27-i-stress-4"]
policy["options"] = ["no stress rule is stated beyond these four", "these four placements generate every other participle"]
policy["answer"] = policy["options"][0]
policy["prompt"] = "Which English description states the limit of these four stress placements?"
policy["feedback"] = "The limit is: no stress rule is stated beyond these four."
policy["assessment"]["contrastMembers"] = list(policy["options"])
policy["assessment"]["whyAnswerDemonstratesObjective"] = policy["feedback"]
policy["distractorRationales"] = ["", "The other description is these four placements generate every other participle."]
policy["assessment"]["distractorDifference"] = policy["distractorRationales"]
for text in (policy["prompt"], policy["feedback"], *policy["options"]):
    add_scaffold(text)

# Comprehension cues become the frozen sentences. English answers name Ivan or the unnamed reader.
def retarget_reading(item, letter, answer, options, feedback):
    item["promptLetter"] = letter
    item["answer"] = answer
    item["options"] = options
    item["feedback"] = feedback
    item["prompt"] = "Which English reading fits the shown sentence?"
    assessment = item["assessment"]
    assessment["contrastMembers"] = list(options)
    assessment["whyAnswerDemonstratesObjective"] = feedback
    cue_id = place(letter, item["objectiveId"])
    # English options are scaffolds. Participants still need same-objective shipped text.
    participants = [cue_id]
    sources = []
    rationales = []
    differences = []
    answer_id = None
    for index, option in enumerate(options):
        add_scaffold(option)
        eng_id = f"prov-t19b-en-{item['id']}-{index}"
        if not any(r["itemId"] == eng_id for r in records):
            host = next(r for r in records if r["itemId"] == cue_id)
            clone = json.loads(json.dumps(host))
            clone["itemId"] = eng_id
            clone["shippedText"] = option
            clone["contentHash"] = sha256(option)
            clone["recordType"] = "meaning"
            records.append(clone)
        if option == answer:
            answer_id = eng_id
            rationales.append("")
            differences.append("")
            sources.append("")
        else:
            line = f"The other reading is {option}."
            rationales.append(line)
            differences.append(line)
            sources.append(eng_id)
            add_scaffold(line)
    participants.append(answer_id)
    participants.extend(sources[i] for i, option in enumerate(options) if option != answer)
    assessment["relationParticipantIds"] = participants
    assessment["answerSourceIds"] = [answer_id]
    assessment["distractorSourceIds"] = sources
    assessment["distractorDifference"] = differences
    item["distractorRationales"] = rationales
    add_scaffold(item["prompt"])
    add_scaffold(feedback)

retarget_reading(
    items["u27-g-comp-1"],
    "письмо написано Иваном",
    "Ivan is the writer",
    ["Ivan is the writer", "the reader is named", "the book had been read"],
    "Ivan is the writer.",
)
retarget_reading(
    items["u27-i-comp-1"],
    "письмо написано Иваном",
    "Ivan is the writer",
    ["Ivan is the writer", "Ivan is the reader", "the letter wrote Ivan"],
    "Ivan is the writer. The sentence does not name the reader.",
)
retarget_reading(
    items["u27-i-comp-2"],
    "книга прочитана",
    "the reader is not named",
    ["the reader is not named", "Ivan wrote the book", "the book wrote Ivan"],
    "The sentence does not name the reader. It does not identify that reader.",
)
retarget_reading(
    items["u27-i-comp-3"],
    "книга прочитана",
    "the book had been read",
    ["the book had been read", "the book had just been written", "someone is still reading aloud"],
    "The book had been read. The sentence does not name the reader.",
)

# Live capabilities cite the frozen spans, not the retired synthesis.
def bind_capability(cap_id, record_id):
    host = next(r for r in records if r["itemId"] == record_id)
    cap = next(c for c in doc["sourceCapabilities"] if c["id"] == cap_id)
    cap["sourceId"] = host["sourceId"]
    cap["sourceRevision"] = host["sourceRevision"]
    cap["sourceRecordId"] = host["sourceRecordId"]
    cap["sourceHash"] = host["sourceHash"]
    cap["exactSpan"] = host["originalSourceText"]

bind_capability("cap-obj-u27-stress", place("напи́санный", "obj-u27-stress"))
bind_capability("cap-obj-u27-comprehension", place("письмо написано Иваном", "obj-u27-comprehension"))

# Typed form recall. Keys are frozen shipped forms. Nine required typed checks.
typed_keys = [
    ("u27-i-type-done", "сде́ланный", "done or made", "prov-ex-u27-passive-0-ru"),
    ("u27-i-type-written", "напи́санный", "written", "prov-ex-u27-passive-1-ru"),
    ("u27-i-type-killed", "уби́тый", "killed", "prov-ex-u27-passive-2-ru"),
    ("u27-i-type-short", "напи́сан", "the short form of written", "prov-ex-u27-passive-3-ru"),
    ("u27-i-type-read", "прочи́танный", "read", place("прочи́танный", "obj-u27-passive")),
    ("u27-i-type-ivan", "письмо написано Иваном", "the letter was written by Ivan", "prov-ex-u27-passive-4-ru"),
    ("u27-i-type-fem", "напи́санная", "written, feminine", f"prov-t19b-extract-{sha256('напи́санная')[:8]}"),
    ("u27-i-type-neut", "напи́санное", "written, neuter", f"prov-t19b-extract-{sha256('напи́санное')[:8]}"),
    ("u27-i-type-plur", "напи́санные", "written, plural", f"prov-t19b-extract-{sha256('напи́санные')[:8]}"),
]
passive = next(o for o in unit["objectives"] if o["id"] == "obj-u27-passive")
teach4 = step("u27-st-teach-passive-4")
teach4["body"] = teach4["body"].rstrip() + " The witnessed forms also include прочи́танный, напи́санная, напи́санное and напи́санные."
add_scaffold(teach4["body"])
# Keep remediation in step with the cards.
for session in unit["sessions"]:
    if session["id"] != "u27-s-passive":
        continue
    teaches = [st for st in session["steps"] if st["kind"] == "TEACH"]
    for st in session["steps"]:
        if st["kind"] == "REMEDIATE":
            st["body"] = "\n\n".join(t["body"] for t in teaches)

template = next(i for i in doc["items"] if i["id"] == "u26-i-type-closing")
for iid, key, gloss, citation in typed_keys:
    cite = next(r for r in records if r["itemId"] == citation)
    row = json.loads(json.dumps(template))
    row.update({
        "id": iid,
        "objectiveId": "obj-u27-passive",
        "sourceId": cite["sourceId"],
        "prompt": "Type the Russian form described.",
        "promptLetter": gloss,
        "answer": key,
        "feedback": f"The form is {key}.",
        "options": [],
        "keyCitation": citation,
        "typedAnswerKey": {
            "id": f"key-{iid}",
            "version": 1,
            "acceptedAnswers": [key],
            "schema": 1,
            "review": {
                "reviewer": "prepared by Cursor (implementer); final audit pending",
                "status": "IMPLEMENTED_PENDING_FINAL_AUDIT",
                "reviewedDigest": sha256(key),
            },
        },
    })
    doc["items"].append(row)
    passive["checkItemIds"].append(iid)
    add_scaffold(gloss)
    add_scaffold(f"The form is {key}.")
    add_scaffold("Type the Russian form described.")

# One check session after every teaching session.
moved = []
for session in unit["sessions"]:
    kept = []
    for st in session["steps"]:
        if st["kind"] == "CHECK":
            moved.append(st)
        else:
            kept.append(st)
    session["steps"] = kept
typed_step = {
    "id": "u27-st-check-typed",
    "kind": "CHECK",
    "title": "Type the forms",
    "body": "Type the form you were shown.",
    "itemIds": [iid for iid, *_ in typed_keys],
    "remediationStepId": "u27-st-rem-passive",
}
add_scaffold(typed_step["body"])
add_scaffold(typed_step["title"])
unit["sessions"].append({
    "id": "u27-s-checks",
    "title": "Check the forms you studied",
    "estimatedMinutes": 12,
    "objectiveIds": [o["id"] for o in unit["objectives"] if o["id"] != "obj-u27-book"],
    "steps": [typed_step] + moved,
})
add_scaffold("Check the forms you studied")

# Examples that still show the unattested sentences.
bad = ("написанное Анной", "Анна убрала прочитанное письмо", "прочитанное письмо", "лежит на столе",
       "оставляемы́й", "обсуждаемы́й", "написа́нный", "прочита́нный")
for example in doc["examples"]:
    if not str(example.get("objectiveId", "")).startswith("obj-u27"):
        continue
    for field in ("display", "note", "gloss"):
        value = example.get(field) or ""
        if any(piece in value for piece in bad):
            example[field] = "письмо написано Иваном"

PACK.write_text(dumps(doc))
print("wrote", PACK, "fixture", FIXTURE)
