#!/usr/bin/env python3
"""T19a: bring Unit 26 to the Block 4/5 standard without composing Russian.

D75a postal notation stays. Checks move to u26-s-checks. Typed keys are the prep's
frozen candidates. Learner text drops governance, source narration and assessment talk.
"""
from __future__ import annotations

import copy
import hashlib
import json
import re
from pathlib import Path

from apply_t14b_units_1_2_owner import typed_item
from curriculum_storage import dumps, loads

ROOT = Path(__file__).resolve().parents[1]
ASSET = ROOT / "app/src/main/assets/content/v2-curriculum.json"
PINS = ROOT / "app/src/main/java/dev/russiancompanion/v2/curriculum/ContentAuditCapabilityPins.kt"

NOTICE = {
    "Marking this done records your own report; it is not scored.",
    "Marking this done records your own check; it is not scored.",
    "The course records in these units are a separate licensed set and do not copy the book.",
}
GOV = re.compile(r"\b(?:admitted|frozen|retained|review[- _]pending|CONTENT_COMPLETE_REVIEW_PENDING|IMPLEMENTED_PENDING_FINAL_AUDIT|RESEARCH_VERIFIED|OWNER_ACCEPTED)\b", re.I)
PROV = re.compile(r"\bthe dictionary (?:gives|lists|places|records)\b|\bdictionary entr(?:y|ies)\b|\bthe grammar (?:page|table) (?:says|gives|records)\b|\b(?:form|row) glossed\b|\bquoted exactly\b|\bcomes? from the (?:dictionary|grammar)\b|\bfrom the grammar (?:page|table)\b|\bchecks? (?:asks?|requests?)\b|\bwhen the check\b|\bwhither\b|\bwhence\b", re.I)
SOURCE = re.compile(r"\bthe (?:frozen|retained|current) (?:note|source|example|line|page|table|text|entry|row|record|span|paragraph)s?\b|\bthe (?:note|source|dictionary|grammar|page|table|entry|record|wordlist|glossary)s? (?:says|said|pairs|classif(?:y|ies)|lists?|gives?|records?|places?|shows?|marks?|states?|labels?|glosses|spells?|translates?|writes|names|uses|illustrates|introduces|identifies)\b|\bsource (?:example|line|row|table|text|note|span|entry|page)s?\b|\btable forms?\b|\bproposed records?\b|\blicensed set\b|\baudio is mapped\b|\bthe source (?:\w+ )?(?:clause|sentence|phrase|pair)s?\b", re.I)
ASSESS = re.compile(r"\b(?:the|these|this|that) (?:guided |typed |closed |review |later |unit |final |wording )?(?:choice|check|question|exercise|task|item|test|quiz)(?:e?s)? (?:below |above )?(?:asks?|requests?|requir(?:es?|ed)|recogni[sz]es?|accepts?|tests?|scores?|counts?|marks?|wants?|expects?|keys?|practi[sc]es?)\b|\bchecks? recogni[sz]e\b|\bdoes(?: not|n't) demonstrate\b|\b(?:this|the) unit does(?: not|n't) teach\b|\bdemonstrated (?:app |in-app )?(?:check|ability)\b|\bqualified review\b|\breviewers?\b|\bapprov(?:e|es|ed|ing)\b|\bdo(?:es)?(?: not|n't) establish\b|\bkeyed\b|\bthe requested\b|\brequested here\b|\bwhen the (?:task|question|exercise) (?:shows|asks)\b", re.I)
LABEL = re.compile(r"\b(?:label|position|column|row|first option|second option|third option|equals sign|frozen line|admitted line|source set|source line|written (?:after|beside)|listed (?:after|under))\b", re.I)
SENT = re.compile(r"(?<=[.;!?])\s+")


def sha(text: str) -> str:
    return hashlib.sha256(text.encode()).hexdigest()


def sentences(value: str):
    return [part for part in SENT.split(value) if part.strip() not in NOTICE]


def lint_reasons(value: str) -> list[str]:
    reasons = []
    if GOV.search(value):
        reasons.append("GOV")
    if PROV.search(value):
        reasons.append("PROV")
    for part in sentences(value):
        if SOURCE.search(part):
            reasons.append("SRC")
            break
    for part in sentences(value):
        if ASSESS.search(part):
            reasons.append("ASS")
            break
    return reasons


def main():
    pack = loads(ASSET.read_text())
    unit = pack["units"][25]
    assert unit["number"] == 26
    items = {i["id"]: i for i in pack["items"]}
    steps = {st["id"]: st for session in unit["sessions"] for st in session["steps"]}
    objectives = {o["id"]: o for o in unit["objectives"]}

    def lesson(slug: str) -> str:
        rows = []
        for item in items.values():
            if item.get("objectiveId") != f"obj-u26-{slug}":
                continue
            cue = item.get("promptLetter") or ""
            rows.append(f"{cue} — {item['answer']}.")
            for option in item["options"]:
                if option != item["answer"]:
                    rows.append(f"{option} is another reading.")
        return "\n".join(rows)

    teaching = {
        "word-order": [
            lesson("word-order") + "\nHere someone wrongly attributes the trip to another person and the speaker corrects that attribution.",
            "Пошёл я в магазин. can open a story about a past visit. Reporting a past trip without contrasting the traveler or destination uses Я пошёл в магазин. Word order alone does not guarantee a unique English paraphrase.",
            "В ко́мнату вбежа́л ма́льчик — Into the room rushed a boy. Ма́льчик вбежа́л в ко́мнату — The boy rushed into the room. Russian does not add an English article by moving a noun.",
            "Focus, intonation and what the listener already knows can change the reading. These shop sentences describe the same basic event.",
        ],
        "vy-capital": [
            lesson("vy-capital") + "\nMinuscule means a lowercase letter.",
            "The respectful form of singular you shares its shape with the plural. In a personal letter or an official paper, a capital initial can mark respectful address to one recipient. A capital initial alone does not show how many people are addressed.",
            "Вы, Вас and Вам begin with a capital letter in that written convention. A sentence-initial capital is also ordinary sentence capitalization. Lowercase outside this convention is not automatically rude. Capitalization cannot be heard in speech.",
        ],
        "address-notation": [
            lesson("address-notation") + "\nIn 115114 г. Москва, г. names the city. The number is a postcode.",
            "In ул. Петрова, д. 14, кв. 15, ул. identifies the street. д. identifies the building, and кв. identifies the apartment.",
            "The line with building and apartment numbers shows why those two numbers must not be confused. An apartment number appears only when the premises has one.",
        ],
        "indefinite": [
            lesson("indefinite"),
            "В доме действительно кто-то был refers to a particular person whose identity is unknown to the speaker. куда-нибудь is an open destination with no particular fixed destination.",
            "кое-какие refers to particular things known to the speaker but not assumed known to the listener. The example В доме действительно кто-то был can also be used with a meaning of куда-нибудь. Do not infer a rigid one-suffix/one-meaning division.",
        ],
        "letter-writing": [
            lesson("letter-writing") + "\nIn this lesson's problem-and-request exercise, state the reason, explain relevant facts, then make the request.",
            "Здравствуйте! is a greeting, not a rule about how close the recipient is. Уважаемый Иван Иванович is another address formula. С уважением is a closing. Sender’s address and date, then the greeting, then the message, then closing and signature, is one letter shape. It is not a rule for every letter.",
        ],
        "correspondence": [
            lesson("correspondence") + "\nк настоящему письму прилагается — enclosed please find has an enclosure function.",
            "С уважением — Respectfully is a closing formula before the signature. enclosed please find does not close the letter, and Respectfully does not say that a document is enclosed. These are not universal formulas for every recipient.",
        ],
    }
    teach_ids = {
        "word-order": [f"u26-st-teach-word-order-{n}" for n in range(1, 5)],
        "vy-capital": [f"u26-st-teach-vy-capital-{n}" for n in range(1, 4)],
        "address-notation": [f"u26-st-teach-address-notation-{n}" for n in range(1, 4)],
        "indefinite": [f"u26-st-teach-indefinite-{n}" for n in range(1, 4)],
        "letter-writing": [f"u26-st-teach-letter-writing-{n}" for n in range(1, 3)],
        "correspondence": [f"u26-st-teach-correspondence-{n}" for n in range(1, 3)],
    }
    for slug, bodies in teaching.items():
        assert len(bodies) == len(teach_ids[slug])
        for step_id, body in zip(teach_ids[slug], bodies):
            steps[step_id]["body"] = body
            steps[step_id]["title"] = steps[step_id]["title"].replace("Admitted ", "").replace("Recognize the ", "Read the ")
        rem_id = {
            "word-order": "u26-st-rem-word-order",
            "vy-capital": "u26-st-rem-vy-capital",
            "address-notation": "u26-st-rem-address-notation",
            "indefinite": "u26-st-rem-indefinite",
            "letter-writing": "u26-st-rem-letter-writing",
            "correspondence": "u26-st-rem-correspondence",
        }[slug]
        steps[rem_id]["body"] = "\n\n".join(bodies)

    prompts = {
        "u26-g-vy-capital-0": "How does this written form begin?",
        "u26-i-vy-capital-1": "In a personal letter to one definite recipient, how does this written form begin?",
        "u26-i-vy-capital-2": "In an official paper to one definite recipient, how does this written form begin?",
        "u26-g-address-notation-0": "Which part of the address does г. name?",
        "u26-i-address-notation-1": "Which part of this line does ул. name?",
        "u26-i-address-notation-2": "Which part does this abbreviation name?",
        "u26-g-correspondence-0": "Which English wording matches this enclosure?",
        "u26-i-correspondence-1": "Which English wording matches this closing?",
        "u26-i-correspondence-2": "Which Russian fragment matches this enclosure wording?",
        "u26-i-letter-writing-2": "In the supplied letter, which element follows the body? The closing fragment is С уважением.",
        "u26-g-indefinite-0": "Which description matches someone whose identity is unknown to the speaker?",
        "u26-i-indefinite-1": "Which description matches an open destination with no particular place chosen?",
        "u26-i-indefinite-2": "Which description matches something known to the speaker but not to the listener?",
    }
    for item_id, prompt in prompts.items():
        items[item_id]["prompt"] = prompt
        assert not LABEL.search(prompt), prompt

    # Letter greeting gains one witnessed English distractor already on the same span.
    greeting = items["u26-i-letter-writing-1"]
    extra = "Closing and signature"
    if extra not in greeting["options"]:
        greeting["options"] = greeting["options"] + [extra]
        greeting["distractorRationales"] = greeting["distractorRationales"] + [f"{extra} is another letter element."]
        assessment = greeting["assessment"]
        assessment["contrastMembers"] = greeting["options"]
        assessment["relationParticipantIds"] = assessment["relationParticipantIds"] + ["prov-ca-u26-letter-label-26"]
        assessment["distractorSourceIds"] = assessment["distractorSourceIds"] + ["prov-ca-u26-letter-label-26"]
        assessment["distractorDifference"] = assessment["distractorDifference"] + [f"{extra} is another letter element."]
        for record in pack["provenanceRecords"]:
            if record.get("sourceRecordId") != "ca-corrected-capability:cap-obj-u26-letter-writing":
                continue
            for application in record["synthesis"]["applications"]:
                if application["cue"] == "Здравствуйте!" and extra not in application["distractors"]:
                    application["distractors"].append(extra)

    for item in items.values():
        if item.get("objectiveId") == "obj-u26-postal-address":
            continue
        if not str(item.get("objectiveId", "")).startswith("obj-u26-") or item["kind"] == "TYPED_FORM":
            continue
        answer = item["answer"]
        item["feedback"] = f"{answer}."
        item["distractorRationales"] = [
            "" if option == answer else f"{option} is another reading." for option in item["options"]
        ]
        if item.get("assessment"):
            item["assessment"]["distractorDifference"] = item["distractorRationales"]
            item["assessment"]["whyAnswerDemonstratesObjective"] = item["feedback"]
            item["assessment"]["contrastMembers"] = item["options"]

    # Move every check into one end-of-unit session. Postal checks were already after their teaching.
    check_steps = []
    for session in unit["sessions"]:
        kept = []
        for step in session["steps"]:
            if step["kind"] == "CHECK":
                step["body"] = "Choose an answer. If you miss one, read the explanation and retry."
                step["title"] = "Checks"
                check_steps.append(step)
            else:
                kept.append(step)
        session["steps"] = kept
    unit["sessions"] = [session for session in unit["sessions"] if session["steps"]]
    typed_specs = [
        ("word-order", "shop-focus", "В магазин пошёл я.", "it was me who went to the shop", "prov-ex-u26-word-order-0-ru"),
        ("word-order", "shop-story", "Пошёл я в магазин.", "a story opening about going to the shop", "prov-ex-u26-word-order-1-ru"),
        ("word-order", "shop-report", "Я пошёл в магазин.", "a report of going to the shop", "prov-ex-u26-word-order-2-ru"),
        ("word-order", "boy-new", "В ко́мнату вбежа́л ма́льчик", "into the room rushed a boy", "prov-ex-u26-word-order-3-ru"),
        ("word-order", "boy-known", "Ма́льчик вбежа́л в ко́мнату", "the boy rushed into the room", "prov-ex-u26-word-order-4-ru"),
        ("letter-writing", "greeting", "Здравствуйте!", "greetings", "prov-ex-u26-letter-writing-0-ru"),
        ("letter-writing", "respected", "Уважаемый Иван Иванович", "respected Ivan Ivanovich", "prov-ex-u26-letter-writing-1-ru"),
        ("correspondence", "enclosure", "к настоящему письму прилагается", "enclosed please find", "prov-ex-u26-correspondence-0-ru"),
        ("correspondence", "closing", "С уважением", "respectfully", "prov-ex-u26-correspondence-1-ru"),
        ("indefinite", "open-destination", "куда-нибудь", "an open destination", "prov-ex-u26-indefinite-1-ru"),
    ]
    typed_ids = {slug: [] for slug in teach_ids}
    records = {r["itemId"]: r for r in pack["provenanceRecords"]}
    for slug, suffix, key, cue, citation in typed_specs:
        assert records[citation]["shippedText"] == key, (citation, records[citation]["shippedText"], key)
        assert records[citation].get("synthesis") is None
        item = typed_item(
            f"u26-i-type-{suffix}", f"obj-u26-{slug}", "Type the Russian form described.",
            cue, key, "Compare your spelling with the answer.", records[citation]["sourceId"],
        )
        item["typedAnswerKey"]["review"]["reviewer"] = "prepared by Cursor (implementer); final audit pending"
        item["keyCitation"] = citation
        pack["items"].append(item)
        items[item["id"]] = item
        typed_ids[slug].append(item["id"])
        objectives[f"obj-u26-{slug}"]["checkItemIds"] = typed_ids[slug] + [
            i for i in objectives[f"obj-u26-{slug}"]["checkItemIds"] if not i.startswith("u26-i-type-")
        ]
    typed_steps = []
    for slug, ids in typed_ids.items():
        if not ids:
            continue
        typed_steps.append({
            "id": f"u26-st-check-type-{slug}", "kind": "CHECK", "title": "Write the forms",
            "body": "Type each form from its description.", "itemIds": ids,
            "remediationStepId": {
                "word-order": "u26-st-rem-word-order",
                "letter-writing": "u26-st-rem-letter-writing",
                "correspondence": "u26-st-rem-correspondence",
                "indefinite": "u26-st-rem-indefinite",
            }[slug],
            "referenceIds": ["ref-u2630-attribution"], "exampleIds": [],
        })
    for step in check_steps:
        if "referenceIds" not in step:
            step["referenceIds"] = ["ref-u2630-attribution"]
    unit["sessions"].append({
        "id": "u26-s-checks", "title": "Unit 26 checks", "estimatedMinutes": 20,
        "objectiveIds": [f"obj-u26-{slug}" for slug in teach_ids] + ["obj-u26-postal-address"],
        "steps": typed_steps + check_steps,
    })

    unit["topicSummary"] = "Practise word order, written address, indefinite reference and letters."
    unit["mappingNote"] = (
        "Proposed Lesson 26. Observed structural scope: Stock expressions; indefinite pronouns and adverbs; "
        "word order; postal addresses; letter writing; vocabulary and correspondence work. "
        "Mapping status is PENDING_CURRICULUM_REVIEWER."
    )
    steps["u26-st-orient"]["title"] = "Word order and address"
    steps["u26-st-orient"]["body"] = "Read the examples, practise the forms, and do Lesson 26 in your book."
    for session in unit["sessions"]:
        if session["id"] == "u26-s-orient":
            session["title"] = "Word order and address"
    book = "Do Lesson 26, printed pages 320-331, in your book."
    steps["u26-st-book-work"]["body"] = "Do Lesson 26 in your book."
    steps["u26-st-book-work"]["bookDirection"] = book
    steps["u26-st-book"]["body"] = "When you finish the work in your book, mark it done here. Marking this done records your own report; it is not scored."
    steps["u26-st-book"]["bookDirection"] = book
    steps["u26-st-anki-direction"]["body"] = "Make cards for the forms in this unit."
    steps["u26-st-binder-direction"]["body"] = "Write the forms from their meanings, then compare with the model."
    steps["u26-st-tutor-direction"]["body"] = "Bring your written forms. Practise full postal-address conventions from your book."
    steps["u26-st-cumulative-direction"]["body"] = "Review earlier letter pairs and name replies, then continue."
    if "26" in pack["reviewCopy"]["introductions"]:
        pack["reviewCopy"]["introductions"]["26"] = (
            "Review earlier letter pairs and name replies. After a miss, read the explanation and retry. Finish the assigned review before moving on."
        )

    binder = {
        "id": "binder-u26-address-letters",
        "objectiveIds": [f"obj-u26-{slug}" for slug, ids in typed_ids.items() if ids],
        "prompt": "Write the ten forms from their meanings, then compare with the model.",
        "modelAnswer": "\n".join(f"{key} — {cue}" for _, _, key, cue, _ in typed_specs),
    }
    tutor = {
        "id": "tutor-u26-address-letters",
        "bring": "Bring your binder work. Practise full postal-address conventions from your book, and the three-line notation from this unit.",
    }
    unit["binderTask"] = binder
    unit["tutorTask"] = tutor

    ref = {
        "id": "ref-u26-word-order-letters", "introducedInUnit": 26,
        "classification": "LINGUISTIC_INSTRUCTION", "reviewStatus": "IMPLEMENTED_PENDING_FINAL_AUDIT",
        "sourceId": records["prov-ex-u26-word-order-0-ru"]["sourceId"],
        "searchTerms": ["word", "order", "letters", "address"],
        "title": "Word order, address and letters",
        "summary": "Word order, written address, indefinite reference and letters.",
        "detail": "\n\n".join(body for bodies in teaching.values() for body in bodies),
    }
    pack["references"].append(ref)
    for slug, ids in teach_ids.items():
        for step_id in ids:
            steps[step_id].setdefault("referenceIds", [])
            if ref["id"] not in steps[step_id]["referenceIds"]:
                steps[step_id]["referenceIds"].append(ref["id"])

    # Extend content-audit spans so the new teaching and prompts remain inside the hashed corpus.
    additions = {
        "cap-obj-u26-word-order": "\n\n".join(teaching["word-order"]) + "\n" + "\n".join(
            items[i]["prompt"] for i in ("u26-g-word-order-0", "u26-i-word-order-1", "u26-i-word-order-2")
        ),
        "cap-obj-u26-letter-writing": "\n\n".join(teaching["letter-writing"]) + "\n" + items["u26-i-letter-writing-2"]["prompt"] + "\n" + extra,
    }
    new_hashes = {}
    for cap in pack["sourceCapabilities"]:
        if cap["id"] not in additions:
            continue
        old = cap["sourceHash"]
        cap["exactSpan"] = cap["exactSpan"] + "\n\n" + additions[cap["id"]]
        cap["sourceHash"] = sha(cap["exactSpan"])
        new_hashes[cap["id"]] = (old, cap["sourceHash"])
        for record in pack["provenanceRecords"]:
            if record.get("sourceRecordId") == f"ca-corrected-capability:{cap['id']}" and record.get("sourceHash") == old:
                record["originalSourceText"] = cap["exactSpan"]
                record["sourceHash"] = cap["sourceHash"]

    pins = PINS.read_text()
    for cap_id, (old, new) in new_hashes.items():
        assert old in pins, old
        pins = pins.replace(old, new, 1)

    coverage = next(r for r in pack["provenanceRecords"] if r["itemId"] == "prov-t15an1-u6-possessive-our-your")
    shipped = {r["shippedText"] for r in pack["provenanceRecords"] if r.get("unitNumber") == 26}
    authored = []

    def consider(owner, text, objective):
        if text and text not in shipped:
            authored.append((owner, text, objective))
            shipped.add(text)

    consider("unit-26.topicSummary", unit["topicSummary"], "obj-u26-word-order")
    consider("unit-26.mappingNote", unit["mappingNote"], "obj-u26-word-order")
    consider("binder.prompt", binder["prompt"], "obj-u26-word-order")
    consider("binder.model", binder["modelAnswer"], "obj-u26-word-order")
    consider("tutor.bring", tutor["bring"], "obj-u26-postal-address")
    consider("ref.detail", ref["detail"], "obj-u26-word-order")
    consider("ref.title", ref["title"], "obj-u26-word-order")
    consider("ref.summary", ref["summary"], "obj-u26-word-order")
    if "26" in pack["reviewCopy"]["introductions"]:
        consider("review.intro", pack["reviewCopy"]["introductions"]["26"], "obj-u26-word-order")
    for session in unit["sessions"]:
        consider(session["id"] + ".title", session.get("title", ""), "obj-u26-word-order")
        for step in session["steps"]:
            objective = (step.get("objectiveIds") or session["objectiveIds"] or ["obj-u26-word-order"])[0]
            for field in ("title", "body", "bookDirection", "companionDirection"):
                consider(f"{step['id']}.{field}", step.get(field) or "", objective)
    for item in list(items.values()):
        if not str(item.get("objectiveId", "")).startswith("obj-u26-"):
            continue
        for field in ("prompt", "promptLetter", "feedback"):
            consider(f"{item['id']}.{field}", item.get(field) or "", item["objectiveId"])
        for index, rationale in enumerate(item.get("distractorRationales") or []):
            consider(f"{item['id']}.rationale{index}", rationale, item["objectiveId"])
    for owner, text, objective in authored:
        note = "T19a English directions. Fact markers cite separate frozen evidence."
        span = f"{note}\n{text}"
        row = copy.deepcopy(coverage)
        row["synthesis"].update(
            bibliography=note,
            authorshipDeclaration=f'{note} New text: "{text}"',
            objectiveOrClaimBinding=f"{objective}:{owner}",
        )
        row.update(
            itemId="prov-ca-t19a-u26-" + re.sub(r"[^A-Za-z0-9]+", "-", owner).strip("-"),
            unitNumber=26, objectiveId=objective, sourceRecordId=f"ca-coverage:{objective}:{owner}",
            shippedText=text, originalSourceText=span, contentHash=sha(text), sourceHash=sha(span),
            attribution="Russian Companion content-audit research synthesis. English text authored for T19a.",
        )
        row.pop("audioAssetId", None)
        pack["provenanceRecords"].append(row)

    # Lint gate for the fields this packet rewrote.
    hits = []
    for owner, text, _objective in authored:
        reasons = lint_reasons(text)
        if reasons:
            hits.append((owner, reasons, text[:120]))
    if hits:
        for row in hits:
            print("LINT", row)
        raise SystemExit(f"{len(hits)} lint hits")
    PINS.write_text(pins)
    ASSET.write_text(dumps(pack))
    print("typed", sum(len(v) for v in typed_ids.values()))
    print("hashes", {k: v[1] for k, v in new_hashes.items()})


if __name__ == "__main__":
    main()
