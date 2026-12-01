#!/usr/bin/env python3
"""T19d Unit 29: retire the four punctuation checks that depend on the unfrozen
Obosoblenie and Boltraffio files, and add nine typed checks from forms that
already have frozen witnesses. Does not freeze a source and does not rebind
bookish-register or bookish-reading.
"""
from __future__ import annotations

import hashlib
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from curriculum_storage import dumps, loads

ROOT = Path(__file__).resolve().parents[1]
CURRICULUM = ROOT / "app/src/main/assets/content/v2-curriculum.json"
CHECKS = ROOT / "catalog/content-checks.json"
CITATIONS = ROOT / "app/src/test/resources/typed-key-citations.tsv"

RETIRED = [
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
# Frozen shipped forms already in the pack. Order is the check order.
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
CUE = "Type this form."
PROMPT = "Type the Russian form described."
FEEDBACK = "Compare your spelling with the answer."
OBJECTIVE = "obj-u29-form-recall"


def sha(text: str) -> str:
    return hashlib.sha256(text.encode("utf-8")).hexdigest()


def canonical_text(value: str) -> str:
    size = len(value.encode("utf-8"))
    return f"{size}:{value}"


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


def main() -> None:
    # The Unit 26 closing key pins this digest. A mismatch means the canonical form drifted.
    assert key_digest("key-u26-i-type-closing", ["С уважением"]) == (
        "cc9ec3603c9c3d3912a0b3cf039a5f52c3cdcb9fc6dbe5d22b0c8f3f71a5cd38"
    )
    doc = loads(CURRICULUM.read_text(encoding="utf-8"))
    if any(i["id"] == "u29-i-type-0" for i in doc["items"]):
        raise SystemExit("already applied")
    by_id = {r["itemId"]: r for r in doc["provenanceRecords"]}
    program = next(e for e in doc["examples"] if e["id"] == "ex-u29-punctuation-0")
    label = next(e for e in doc["examples"] if e["id"] == "ex-u29-punctuation-0")["note"]
    for example in doc["examples"]:
        if example["id"] in CONTEXT_EXAMPLES:
            example["display"] = program["display"]
            example["note"] = label

    unit = next(u for u in doc["units"] if u["number"] == 29)
    session = next(s for s in unit["sessions"] if s["id"] == "u29-s-punctuation")
    teach = {s["id"]: s for s in session["steps"] if s["kind"] == "TEACH"}
    kept = teach["u29-st-teach-punctuation-1"]["body"]
    teach["u29-st-teach-punctuation-3"]["body"] = kept
    teach["u29-st-teach-punctuation-4"]["body"] = kept
    bodies = [s["body"] for s in session["steps"] if s["kind"] == "TEACH"]
    rem = next(s for s in session["steps"] if s["kind"] == "REMEDIATE")
    rem["body"] = "\n\n".join(bodies)
    check = next(s for s in session["steps"] if s["id"] == "u29-st-check-punctuation")
    check["itemIds"] = [i for i in check["itemIds"] if i not in RETIRED]
    objective = next(o for o in unit["objectives"] if o["id"] == "obj-u29-punctuation")
    objective["checkItemIds"] = [i for i in objective["checkItemIds"] if i not in RETIRED]
    doc["items"] = [i for i in doc["items"] if i["id"] not in RETIRED]

    pin = next(c for c in doc["contentChecks"] if c["id"] == "obj-u29-punctuation")
    pin["objectives"][0]["checkItemIds"] = list(objective["checkItemIds"])
    pin["items"] = [i for i in pin["items"] if i["id"] not in RETIRED]

    forms = []
    for text, citation in FORMS:
        record = by_id[citation]
        if record["shippedText"] != text:
            raise SystemExit(f"{citation} ships {record['shippedText']!r}, not {text!r}")
        forms.append((text, citation, record))

    copies = []
    for index, (text, citation, record) in enumerate(forms):
        copy = dict(record)
        copy["itemId"] = f"prov-u29-recall-form-{index}"
        copy["unitNumber"] = 29
        copy["objectiveId"] = OBJECTIVE
        copies.append(copy)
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
    template = next(r for r in doc["provenanceRecords"] if r["itemId"] == "prov-ca-4-1")
    cue = dict(template)
    cue["itemId"] = "prov-ca-u29-recall-cue"
    cue["unitNumber"] = 29
    cue["objectiveId"] = OBJECTIVE
    cue["sourceRecordId"] = f"ca-coverage:{OBJECTIVE}:cue"
    cue["originalSourceText"] = note
    cue["shippedText"] = CUE
    cue["sourceHash"] = sha(note)
    cue["contentHash"] = sha(CUE)
    synthesis = dict(template["synthesis"])
    synthesis["objectiveOrClaimBinding"] = f"{OBJECTIVE}:typed-form"
    synthesis["applications"] = []
    cue["synthesis"] = synthesis
    doc["provenanceRecords"].extend(copies)
    doc["provenanceRecords"].append(cue)

    body = ". ".join(text for text, _, _ in forms) + "."
    teach_step = {
        "id": "u29-st-teach-recall",
        "kind": "TEACH",
        "title": "Forms to type later",
        "body": body,
        "referenceIds": ["ref-u2630-attribution"],
        "exampleIds": ["ex-u29-recall-0", "ex-u29-recall-1"],
        "itemIds": [],
    }
    guided = {
        "id": "u29-st-guided-recall",
        "kind": "GUIDED",
        "title": "Look back at the forms",
        "body": "The forms above are the ones to type at the end of the unit.",
        "referenceIds": ["ref-u2630-attribution"],
        "exampleIds": [],
        "itemIds": [],
    }
    remediate = {
        "id": "u29-st-rem-recall",
        "kind": "REMEDIATE",
        "title": "The forms again",
        "body": body,
        "referenceIds": ["ref-u2630-attribution"],
        "exampleIds": ["ex-u29-recall-0", "ex-u29-recall-1"],
        "itemIds": [],
    }
    item_ids = []
    new_items = []
    for index, (text, citation, _) in enumerate(forms):
        item_id = f"u29-i-type-{index}"
        item_ids.append(item_id)
        key_id = f"key-{item_id}"
        new_items.append({
            "id": item_id,
            "kind": "TYPED_FORM",
            "language": "en",
            "prompt": PROMPT,
            "promptLetter": CUE,
            "options": [],
            "answer": text,
            "feedback": FEEDBACK,
            "objectiveId": OBJECTIVE,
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
    check_step = {
        "id": "u29-st-check-recall",
        "kind": "CHECK",
        "title": "Type the forms",
        "body": "Type each form.",
        "referenceIds": ["ref-u2630-attribution"],
        "exampleIds": [],
        "itemIds": item_ids,
    }
    recall = {
        "id": "u29-s-recall",
        "title": "Forms from the adverbial lines",
        "estimatedMinutes": 8,
        "objectiveIds": [OBJECTIVE],
        "steps": [teach_step, guided, remediate],
    }
    checks = {
        "id": "u29-s-checks",
        "title": "Type the forms",
        "estimatedMinutes": 8,
        "objectiveIds": [OBJECTIVE],
        "steps": [check_step],
    }
    unit["sessions"].extend([recall, checks])
    unit["objectives"].append({
        "id": OBJECTIVE,
        "unitNumber": 29,
        "kind": "RECOGNITION",
        "title": "Type each shown form",
        "gating": True,
        "instructionStepIds": ["u29-st-teach-recall"],
        "exampleIds": ["ex-u29-recall-0", "ex-u29-recall-1"],
        "practiceStepIds": ["u29-st-guided-recall"],
        "checkItemIds": item_ids,
        "remediationStepIds": ["u29-st-rem-recall"],
    })
    for index in (0, 1):
        text = forms[index][0]
        doc["examples"].append({
            "id": f"ex-u29-recall-{index}",
            "kind": "LEXICAL",
            "letterId": "",
            "display": text,
            "note": text,
            "objectiveId": OBJECTIVE,
            "sourceId": forms[index][2]["sourceId"],
            "reviewStatus": "IMPLEMENTED_PENDING_FINAL_AUDIT",
        })
    doc["items"].extend(new_items)

    CURRICULUM.write_text(dumps(doc), encoding="utf-8")
    import json
    CHECKS.write_text(json.dumps(doc["contentChecks"], ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    fresh = loads(CURRICULUM.read_text(encoding="utf-8"))
    typed = [i for i in fresh["items"] if i["kind"].startswith("TYPED")]
    lines = ["item\tprompt\tkey\tcitation\tsourceId\tsourceRecordId"]
    records = {r["itemId"]: r for r in fresh["provenanceRecords"]}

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
    print(f"items {len(fresh['items'])} typed {len(typed)} citation rows {len(lines) - 1}")


if __name__ == "__main__":
    main()
