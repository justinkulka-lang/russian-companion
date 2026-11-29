#!/usr/bin/env python3
"""Apply the frozen Unit 26 postal notation scope authorized by D75a."""
import copy
import csv
import hashlib
import gzip
import json
from pathlib import Path

from apply_d7b_selection_records import selectable
from curriculum_storage import dumps, loads

ROOT = Path(__file__).resolve().parents[1]
ASSET = ROOT / "app/src/main/assets/content/v2-curriculum.json"
OBJECTIVE = "obj-u26-postal-address"
SOURCE = "units-26-30/wikibooks/various-stuff-3353858.txt"


def sha(text):
    return hashlib.sha256(text.encode()).hexdigest()


def main():
    pack = loads(ASSET.read_text())
    unit = pack["units"][25]
    objective = next(o for o in unit["objectives"] if o["id"] == OBJECTIVE)
    session = next(s for s in unit["sessions"] if OBJECTIVE in s["objectiveIds"])
    capability = next(c for c in pack["sourceCapabilities"] if c["objectiveId"] == OBJECTIVE)
    assert capability["sourceId"] == "src-content-audit-research"
    items = [i for i in pack["items"] if i["objectiveId"] == OBJECTIVE]
    examples = [e for e in pack["examples"] if e.get("objectiveId") == OBJECTIVE]
    records = [r for r in pack["provenanceRecords"] if r["objectiveId"] == OBJECTIVE]

    # Store the old objective, unchanged, for negative tests of its historical guards.
    fixture = {
        **{key: pack[key] for key in ("packId", "schemaVersion", "packVersion", "publicReleaseEligible",
                                      "linguisticReview", "admissions")},
        "sources": [], "letters": [], "references": [],
        "units": [dict(unit, objectives=[objective], sessions=[session])], "items": items, "examples": examples, "provenanceRecords": records,
        "sourceCapabilities": [capability],
    }
    fixture_path = ROOT / "app/src/test/resources/unit26-postal-pre-d75.json.gz"
    fixture_path.write_bytes(gzip.compress(dumps(fixture).encode(), mtime=0))
    before = {obj["id"]: copy.deepcopy(obj) for obj in [objective, capability, *items, *examples, *session["steps"]]}

    raw = "\n".join((ROOT / "catalog/sources" / SOURCE).read_text().splitlines()[154:157])
    recipient, locality, premises = (line.removesuffix(" <br>") for line in raw.splitlines())
    city = locality.rsplit(" ", 1)[-1]
    template = next(r for r in pack["provenanceRecords"] if r["itemId"] == "prov-ex-u26-address-notation-0-ru")
    pack["provenanceRecords"] = [r for r in pack["provenanceRecords"] if r["objectiveId"] != OBJECTIVE]

    def record(name, shown):
        assert selectable(raw, shown), shown
        ident = f"prov-t19a-u26-postal-{name}"
        pack["provenanceRecords"].append(dict(
            template, itemId=ident, objectiveId=OBJECTIVE, recordType="lexical record",
            sourceRecordId="address:lines-155-157", originalSourceText=raw, sourceHash=sha(raw),
            shippedText=shown, contentHash=sha(shown),
        ))
        return ident

    witnessed_lines = [recipient, locality, premises]
    lines = [recipient, locality, premises.split(", ", 1)[0]]
    premises_line_record = record("premises-line", premises)
    names = ["recipient", "locality", "premises"]
    line_records = [record(name, line) for name, line in zip(names, lines)]
    city_record = record("city", city)
    name_part = recipient.rsplit(" ", 1)[-1]
    name_part_record = record("name-part", name_part)
    premises_part = premises.split(", ")[-1]
    premises_part_record = record("premises-part", premises_part)
    postcode = locality.split(" ", 1)[0]
    postcode_record = record("postcode", postcode)
    source_id = template["sourceId"]
    capability.update(sourceId=source_id, sourceRevision=template["sourceRevision"],
                      sourceRecordId="address:lines-155-157", sourceHash=sha(raw), exactSpan=raw)

    details = [
        "This line gives the recipient’s name.",
        "This line gives the postcode and city.",
        "This line gives the street, building and apartment.",
    ]
    fact_sources = {detail: [rec] for detail, rec in zip(details, [*line_records[:2], premises_line_record])}
    checks = [
        ("u26-g-postal-1", postcode, postcode_record, 1, "LOCALITY_ROLE", "Which entry combines the city with a postcode?"),
        ("u26-i-postal-1", premises_part, premises_part_record, 0, "ADDRESSEE_ROLE", "Which entry gives the name of the person receiving the letter?"),
        ("u26-i-postal-2", city, city_record, 2, "STREET_AND_PREMISES", "Which entry gives the street name?"),
        ("u26-i-postal-3", name_part, name_part_record, 1, "SIX_DIGIT_POSTCODE", "Which entry places the postcode beside the city?"),
    ]
    current = {x["id"]: x for x in items}
    kept = {row[0] for row in checks}
    for ident, cue, cue_id, key, feature, prompt in checks:
        item = current[ident]
        picks = [key, *(i for i in range(3) if i != key)]
        options = [lines[i] for i in picks]
        ids = [line_records[i] for i in picks]
        rationales = ["", *(f"{witnessed_lines[i]}\n{details[i]}" for i in picks[1:])]
        feedback = f"{witnessed_lines[key]}\n{details[key]}"
        item.update(prompt=prompt, promptLetter=cue, options=options, answer=options[0],
                    feedback=feedback, sourceId=source_id, distractorRationales=rationales,
                    russianFacts=details, russianFactSources=fact_sources)
        item["assessment"].update(testedFeature=feature, cueLanguage="number" if cue.isdigit() else "ru", relationParticipantIds=[cue_id, *ids],
                                  answerSourceIds=ids[:1], distractorSourceIds=["", *ids[1:]],
                                  contrastMembers=options, distractorDifference=rationales,
                                  whyAnswerDemonstratesObjective=feedback, responseKind="RUSSIAN_PHRASE")
    pack["items"] = [i for i in pack["items"] if i["objectiveId"] != OBJECTIVE or i["id"] in kept]

    for example, line, description in zip(examples, witnessed_lines[1:], details[1:]):
        example.update(display=line, note=description, sourceId=source_id)
    objective["title"] = "Read the parts of a three-line address"
    objective["checkItemIds"] = [row[0] for row in checks[1:]]
    steps = {s["id"]: s for s in session["steps"]}
    lesson = [
        ("Recipient and city", f"{recipient}\n{details[0]}\n\n{locality}\n{details[1]}"),
        ("Street, building and apartment", f"{premises}\n{details[2]}"),
    ]
    for key, (title, body) in zip(objective["instructionStepIds"], lesson):
        steps[key].update(title=title, body=body)
    steps["u26-postal-guided"].update(title="Read an address entry", body="Find the entry that gives the city and postcode.")
    steps["u26-postal-remediate"].update(title="Review the three entries", body="\n\n".join(body for _, body in lesson),
                                        russianFacts=details, russianFactSources=fact_sources)
    check = steps["u26-postal-check"]
    check.update(title="Read the address entries", body="Read each entry and choose the one the question asks for.",
                 itemIds=objective["checkItemIds"])
    session["steps"].remove(check)
    unit["sessions"].append(dict(id="u26-s-postal-checks", title="Address notation checks", estimatedMinutes=4,
                                objectiveIds=[OBJECTIVE], steps=[check]))

    # English coverage records bind the new prose. Fact markers above cite the separate frozen evidence.
    coverage = next(r for r in pack["provenanceRecords"] if r["itemId"] == "prov-t15an1-u6-possessive-our-your")
    authored = {
        **{f"{x['id']}.title": x["title"] for x in [*steps.values(), unit["sessions"][-1]] if x["id"] in {
            "u26-postal-teach-1", "u26-postal-teach-2", "u26-postal-guided",
            "u26-postal-remediate", "u26-postal-check", "u26-s-postal-checks",
        }},
        **{f"{steps[x]['id']}.body": steps[x]["body"] for x in (
            "u26-postal-teach-1", "u26-postal-teach-2", "u26-postal-guided", "u26-postal-remediate", "u26-postal-check",
        )},
        f"{OBJECTIVE}.title": objective["title"],
    }
    for ident in sorted(kept):
        item = current[ident]
        for field in ("prompt", "feedback"):
            authored[f"{ident}.{field}"] = item[field]
        for index, rationale in enumerate(item["distractorRationales"]):
            authored[f"{ident}.rationale-{index}"] = rationale
    for example in examples:
        authored[f"{example['id']}.note"] = example["note"]
    authored.update({f"fact-{index}": text for index, text in enumerate(details)})
    shipped = {r["shippedText"] for r in pack["provenanceRecords"] if r["unitNumber"] == 26}
    for owner, text in authored.items():
        if not text or text in shipped:
            continue
        note = "T19a English directions and address explanations. Frozen facts refer to Wikibooks 3353858 lines 155–157."
        span = f"{note}\n{text}"
        row = copy.deepcopy(coverage)
        row["synthesis"].update(bibliography=note, authorshipDeclaration=f'{note} New text: "{text}"',
                                objectiveOrClaimBinding=f"{OBJECTIVE}:{owner}")
        row.update(itemId="prov-ca-t19a-" + owner.replace(".", "-"), unitNumber=26, objectiveId=OBJECTIVE,
                   sourceRecordId=f"ca-coverage:{OBJECTIVE}:{owner}", shippedText=text, originalSourceText=span,
                   contentHash=sha(text), sourceHash=sha(span),
                   attribution="Russian Companion content-audit research synthesis. English text authored for T19a.")
        pack["provenanceRecords"].append(row)
        shipped.add(text)

    # Protect every item and example hung off the retired objective shape.
    after = {obj["id"]: obj for obj in [objective, capability, *[current[i] for i in kept], *examples, *session["steps"], check]}
    original_ids = {x["itemId"] for x in records}
    remaining_text = json.dumps(pack, ensure_ascii=False)
    assert not any(f'"{i}"' in remaining_text for i in original_ids)
    with (ROOT / "audit/T19a-postal-changes.csv").open("w", newline="") as out:
        writer = csv.writer(out, lineterminator="\n")
        writer.writerow(["id", "old", "new", "decision"])
        writer.writerow([check["id"] + ".session", session["id"], "u26-s-postal-checks", "D75a / A2-24"])
        for key, value in before.items():
            if value != after.get(key):
                writer.writerow([key, json.dumps(value, ensure_ascii=False), json.dumps(after.get(key), ensure_ascii=False), "D75a"])
    ASSET.write_text(dumps(pack))


if __name__ == "__main__":
    main()
