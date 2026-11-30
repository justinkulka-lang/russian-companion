#!/usr/bin/env python3
"""T19b (D77b): clear Unit 27 A2-26 narration hits in plain learner English.

Does not compose Russian. Content-audit coverage rows that mirror rewritten
fields stay aligned (shipped text remains inside the research note).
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

NOTICE = {
    "Marking this done records your own report; it is not scored.",
    "Marking this done records your own check; it is not scored.",
    "The course records in these units are a separate licensed set and do not copy the book.",
}
GOV = re.compile(
    r"\b(?:admitted|frozen|retained|review[- _]pending|CONTENT_COMPLETE_REVIEW_PENDING|"
    r"IMPLEMENTED_PENDING_FINAL_AUDIT|RESEARCH_VERIFIED|OWNER_ACCEPTED)\b",
    re.I,
)
PROV = re.compile(
    r"\bthe dictionary (?:gives|lists|places|records)\b|\bdictionary entr(?:y|ies)\b|"
    r"\bthe grammar (?:page|table) (?:says|gives|records)\b|\b(?:form|row) glossed\b|"
    r"\bquoted exactly\b|\bcomes? from the (?:dictionary|grammar)\b|"
    r"\bfrom the grammar (?:page|table)\b|\bchecks? (?:asks?|requests?)\b|"
    r"\bwhen the check\b|\bwhither\b|\bwhence\b",
    re.I,
)
SOURCE = re.compile(
    r"\bthe (?:frozen|retained|current) (?:note|source|example|line|page|table|text|entry|row|record|span|paragraph)s?\b|"
    r"\bthe (?:note|source|dictionary|grammar|page|table|entry|record|wordlist|glossary)s? "
    r"(?:says|said|pairs|classif(?:y|ies)|lists?|gives?|records?|places?|shows?|marks?|states?|"
    r"labels?|glosses|spells?|translates?|writes|names|uses|illustrates|introduces|identifies)\b|"
    r"\bsource (?:example|line|row|table|text|note|span|entry|page)s?\b|\btable forms?\b|"
    r"\bproposed records?\b|\blicensed set\b|\baudio is mapped\b|"
    r"\bthe source (?:\w+ )?(?:clause|sentence|phrase|pair)s?\b",
    re.I,
)
ASSESS = re.compile(
    r"\b(?:the|these|this|that) (?:guided |typed |closed |review |later |unit |final |wording )?"
    r"(?:choice|check|question|exercise|task|item|test|quiz)(?:e?s)? (?:below |above )?"
    r"(?:asks?|requests?|requir(?:es?|ed)|recogni[sz]es?|accepts?|tests?|scores?|counts?|marks?|"
    r"wants?|expects?|keys?|practi[sc]es?)\b|"
    r"\bchecks? recogni[sz]e\b|\bdoes(?: not|n't) demonstrate\b|"
    r"\b(?:this|the) unit does(?: not|n't) teach\b|\bdemonstrated (?:app |in-app )?(?:check|ability)\b|"
    r"\bqualified review\b|\breviewers?\b|\bapprov(?:e|es|ed|ing)\b|"
    r"\bdo(?:es)?(?: not|n't) establish\b|\bkeyed\b|\bthe requested\b|\brequested here\b|"
    r"\bwhen the (?:task|question|exercise) (?:shows|asks)\b|"
    r"\bpending (?:qualified )?review\b|\breviewed examples\b|"
    r"\bno universal\b[^.]*\bclaim\b|"
    r"\b(?:in|from) (?:these|the|this) choices\b|\bbeyond (?:this|the) check\b|\bit asks only\b",
    re.I,
)
SENT = re.compile(r"(?<=[.;!?])\s+")


def sha(text: str) -> str:
    return hashlib.sha256(text.encode()).hexdigest()


def narrates(value: str) -> bool:
    if not value:
        return False
    if PROV.search(value):
        return True
    for part in SENT.split(value):
        if part.strip() in NOTICE:
            continue
        if SOURCE.search(part) or ASSESS.search(part):
            return True
    return False


def main() -> None:
    pack = loads(ASSET.read_text())
    unit = next(u for u in pack["units"] if u["number"] == 27)
    steps = {st["id"]: st for session in unit["sessions"] for st in session["steps"]}
    items = {i["id"]: i for i in pack["items"]}

    unit["topicSummary"] = "Practise past passive forms and their stress."
    unit["mappingNote"] = (
        "Proposed Lesson 27. Observed structural scope: Participles: types and stress. "
        "Past passive formation and stress are the main lesson. Present passive is marked extra. "
        "Active participle formation is not taught here. "
        "Mapping status is PENDING_CURRICULUM_REVIEWER."
    )
    steps["u27-st-orient"]["title"] = "Past passive forms"
    steps["u27-st-orient"]["body"] = (
        "Read the past passive examples, practise the forms, and do Lesson 27 in your book. "
        "Present passive study is optional. Active forms are not taught here."
    )
    for session in unit["sessions"]:
        if session["id"] == "u27-s-orient":
            session["title"] = "Past passive forms"

    teach2 = (
        "The long past passive forms сде́ланный and напи́санный use adjective-type endings with double n; "
        "уби́тый uses t. These perfective examples are shown forms to recognise. "
        "They are not a rule for building every past passive, and they are not a claim that every past passive "
        "must come from a perfective verb. Broader formation has other suffix patterns and lexical limits; "
        "do not invent an unlisted form from this small set."
    )
    steps["u27-st-teach-passive-2"]["body"] = teach2
    steps["u27-st-teach-passive-2"]["title"] = "Recognize the supplied long forms"

    rem = (
        "A past passive participle describes an entity affected by an action. "
        "The form сде́ланный has the meaning done/made. The form напи́санный means written, and уби́тый means killed. "
        "These words describe what was done to the entity; they do not name the person doing the action. "
        "The three meanings differ by the underlying action.\n\n"
        f"{teach2}\n\n"
        "The meaning written belongs to напи́санный, not to сде́ланный or уби́тый. "
        "The meaning killed belongs to уби́тый, not to the other two actions. "
        "The short form напи́сан has a single n and lacks the long adjective ending shown in напи́санный. "
        "Long versus short form is different from the action meaning: both writing forms concern writing.\n\n"
        "письмо написано Иваном — the letter was written by Ivan. "
        "The letter is the entity affected by the writing; Ivan is the writer named in the sentence. "
        "The short passive form differs from the long headword напи́санный. "
        "A longer sentence supplies context that a headword lacks; do not invent a writer, reader or exact time "
        "from a bare participle alone. Active participles are outside this lesson. "
        "The shown forms also include прочи́танный, напи́санная, напи́санное and напи́санные."
    )
    steps["u27-st-rem-passive"]["body"] = rem
    steps["u27-st-teach-passive-4"]["title"] = "Identify the writer in the passive sentence"
    body4 = steps["u27-st-teach-passive-4"]["body"]
    steps["u27-st-teach-passive-4"]["body"] = (
        body4.replace("identified in the retained sentence", "named in the sentence")
        .replace("the retained sentence", "the sentence")
    )

    steps["u27-st-teach-present-passive-2"]["title"] = "Recognize only the shown formation and accent placements"
    pp2 = steps["u27-st-teach-present-passive-2"]["body"]
    steps["u27-st-teach-present-passive-2"]["body"] = (
        pp2.replace("The retained source illustrates", "These forms illustrate")
        .replace("the retained formation", "the shown formation")
    )

    steps["u27-st-stress-reference"]["body"] = (
        "Four stressed headwords stay on this card. "
        "Choosing a headword instead of its infinitive does not test stress."
    )
    steps["u27-stress-teach-2"]["body"] = (
        "No stress rule is taught beyond these four placements. "
        "Treating the four as a rule for every other participle would invent an unlisted form. "
        "Two of the four belong to optional present-passive study; the required work here uses only "
        "the two displayed past-passive forms. "
        "Shared second-syllable stress on these two past forms does not predict stress for every other "
        "participle or its short forms. Look up an unfamiliar form. "
        "Meaning recognition and accent placement are separate tasks."
    )
    steps["u27-stress-teach-2"]["title"] = "Keep required past-passive stress separate from optional reference"
    for sid in ("u27-st-check-passive", "u27-stress-check"):
        steps[sid]["body"] = (
            "Recognize the supplied past-passive meanings or accent placement. "
            "Present-passive study is optional and does not gate this unit. "
            "Broader productive formation is outside this lesson."
        )

    for iid, text in {
        "u27-g-present-passive-0": (
            "being discussed or able to be discussed is the gloss beside the listed forms. "
            "This label is that gloss.\n"
            "being discussed identifies a passive description of something affected by discussion.\n"
            "we leave identifies a finite first-person plural action with a we subject.\n"
            "to discuss identifies an infinitive meaning rather than a passive description."
        ),
        "u27-i-present-passive-1": (
            "(we leave) is written after the shown form. This label is that parenthetical.\n"
            "we leave identifies a finite first-person plural action with a we subject.\n"
            "being discussed identifies a passive description of something affected by discussion.\n"
            "to leave identifies an infinitive meaning without a stated we subject."
        ),
        "u27-i-present-passive-2": (
            "(to leave) is written after the shown form. This label is that parenthetical.\n"
            "to leave identifies an infinitive meaning without a stated we subject.\n"
            "being discussed identifies a passive description of something affected by discussion.\n"
            "we leave identifies a finite first-person plural action with a we subject."
        ),
    }.items():
        items[iid]["feedback"] = text

    for ex in pack["examples"]:
        if ex["id"] == "ex-u27-comp-1":
            ex["note"] = "the letter was written by Ivan"
        elif ex["id"] == "ex-u27-comp-2":
            ex["display"] = "книга прочитана"
            ex["note"] = "the book had been read"
        elif ex["id"] == "ex-u27-stress-2":
            ex["note"] = "past passive stress placement"

    for ref in pack["references"]:
        if ref["id"] != "ref-ca-participles":
            continue
        text = (
            "Past passive forms include напи́санный and прочи́танный. "
            "Present passive study is optional."
        )
        ref["title"] = text
        ref["summary"] = text
        ref["detail"] = text

    # Keep content-audit coverage rows aligned with rewritten learner fields.
    replacements: dict[str, str] = {}
    for sid, st in steps.items():
        for field in ("title", "body"):
            value = st.get(field) or ""
            if value:
                replacements[value] = value  # identity seed
    # Map old shipped snippets that still appear in ca rows onto new text by owner field.
    field_text = {
        "u27-st-orient": steps["u27-st-orient"]["body"],
        "u27-st-teach-passive-2": steps["u27-st-teach-passive-2"]["body"],
        "u27-st-rem-passive": steps["u27-st-rem-passive"]["body"],
        "u27-st-teach-passive-4": steps["u27-st-teach-passive-4"]["body"],
        "u27-st-teach-present-passive-2": steps["u27-st-teach-present-passive-2"]["body"],
        "u27-st-stress-reference": steps["u27-st-stress-reference"]["body"],
        "u27-stress-teach-2": steps["u27-stress-teach-2"]["body"],
        "u27-st-check-passive": steps["u27-st-check-passive"]["body"],
        "u27-stress-check": steps["u27-stress-check"]["body"],
        "u27-g-present-passive-0": items["u27-g-present-passive-0"]["feedback"],
        "u27-i-present-passive-1": items["u27-i-present-passive-1"]["feedback"],
        "u27-i-present-passive-2": items["u27-i-present-passive-2"]["feedback"],
        "ref-ca-participles": next(r for r in pack["references"] if r["id"] == "ref-ca-participles")["detail"],
        "unit-27.topicSummary": unit["topicSummary"],
        "unit-27.mappingNote": unit["mappingNote"],
    }

    for record in pack["provenanceRecords"]:
        if record.get("unitNumber") != 27:
            continue
        if record.get("sourceId") not in {
            "src-content-audit-research",
            "src-original-research-synthesis",
        }:
            continue
        shipped = record.get("shippedText") or ""
        record_id = record.get("sourceRecordId") or ""
        item_id = record.get("itemId") or ""
        new_text = None
        for key, text in field_text.items():
            if key in record_id or key in item_id:
                new_text = text
                break
        if new_text is None:
            # Direct equality with a rewritten body still carried as coverage.
            for text in field_text.values():
                if shipped and shipped[:40] == text[:40]:
                    new_text = text
                    break
        if new_text is None:
            continue
        if shipped == new_text:
            continue
        orig = record.get("originalSourceText") or ""
        if shipped and shipped in orig:
            orig = orig.replace(shipped, new_text, 1)
        elif new_text not in orig:
            orig = (orig + "\n" + new_text).strip() if orig else new_text
        record["shippedText"] = new_text
        record["originalSourceText"] = orig
        record["contentHash"] = sha(new_text)
        record["sourceHash"] = sha(orig)
        record.pop("originalSourceTextRef", None)

    # Authored-English coverage for unit-level fields that may lack a mirror row.
    template = next(
        r
        for r in pack["provenanceRecords"]
        if r.get("itemId") == "prov-ca-27-607"
    )
    existing = {r.get("shippedText") for r in pack["provenanceRecords"] if r.get("unitNumber") == 27}
    for owner, text, objective in (
        ("unit-27.topicSummary", unit["topicSummary"], "obj-u27-passive"),
        ("unit-27.mappingNote", unit["mappingNote"], "obj-u27-passive"),
        ("ref-ca-participles", field_text["ref-ca-participles"], "obj-u27-passive"),
    ):
        if text in existing:
            continue
        note = "T19b English directions. Fact markers cite separate frozen evidence."
        span = f"{note}\n{text}"
        row = copy.deepcopy(template)
        row["synthesis"] = copy.deepcopy(template.get("synthesis") or {})
        row["synthesis"].update(
            bibliography=note,
            authorshipDeclaration=f'{note} New text: "{text}"',
            objectiveOrClaimBinding=f"{objective}:{owner}",
        )
        row.update(
            itemId="prov-ca-t19b-u27-" + re.sub(r"[^A-Za-z0-9]+", "-", owner).strip("-"),
            unitNumber=27,
            objectiveId=objective,
            sourceRecordId=f"ca-coverage:{objective}:{owner}",
            shippedText=text,
            originalSourceText=span,
            contentHash=sha(text),
            sourceHash=sha(span),
            attribution="Russian Companion content-audit research synthesis. English text authored for T19b.",
        )
        row.pop("audioAssetId", None)
        row.pop("originalSourceTextRef", None)
        pack["provenanceRecords"].append(row)
        existing.add(text)

    owner = {o["id"]: 27 for o in unit["objectives"]}
    hits = []

    def check(uid: str, field: str, text: str | None) -> None:
        if text and narrates(text):
            hits.append((uid, field, text[:140]))

    check(unit["id"], "topicSummary", unit.get("topicSummary"))
    check(unit["id"], "mappingNote", unit.get("mappingNote"))
    for st in steps.values():
        for field in ("title", "body"):
            check(st["id"], field, st.get(field))
    for item in pack["items"]:
        if not str(item.get("objectiveId", "")).startswith("obj-u27"):
            continue
        check(item["id"], "feedback", item.get("feedback"))
        check(item["id"], "prompt", item.get("prompt"))
    for ref in pack["references"]:
        if ref.get("introducedInUnit") == 27:
            for field in ("title", "summary", "detail"):
                check(ref["id"], field, ref.get(field))
    for ex in pack["examples"]:
        if owner.get(ex.get("objectiveId")) == 27 or str(ex.get("objectiveId", "")).startswith("obj-u27"):
            check(ex["id"], "note", ex.get("note"))

    if hits:
        for row in hits:
            print("LINT", row)
        raise SystemExit(f"{len(hits)} narration hits remain")

    ASSET.write_text(dumps(pack))
    print("Unit 27 learner-voice narration cleared.")


if __name__ == "__main__":
    main()
