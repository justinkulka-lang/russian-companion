#!/usr/bin/env python3
"""Apply the T21-FIX-A findings to the offline curriculum."""
import argparse
from collections import defaultdict
from copy import deepcopy
from hashlib import sha256
from pathlib import Path
import re
import sys

sys.path.insert(0, str(Path(__file__).resolve().parent))
from curriculum_storage import dumps, loads

ROOT = Path(__file__).resolve().parents[1]
ASSET = ROOT / "app/src/main/assets/content/v2-curriculum.json"
NOTE = "T21-FIX (D90), 2026-12-04"


def digest(text):
    return sha256(text.encode("utf-8")).hexdigest()


def field(text):
    return f"{len(text.encode('utf-8'))}:{text}"


def canonical(parts):
    return f"{len(parts)}{{{';'.join(map(field, parts))}}}"


def key_digest(key):
    rules = digest(canonical([
        "closed-typed-response-v3",
        "finite reviewed versioned key; trim response leading and trailing whitespace before comparison",
        "compare exact spelling with only first-letter simple case, U+0401/U+0451 to U+0415/U+0435, and U+0301 ignored",
        "when the response contains U+0301 and a key of the matching spelling is marked, require an exact stress match to a marked key",
        "when the response omits U+0301 or all keys of the matching spelling are unmarked, compare spelling alone",
        "no inner-whitespace, punctuation, other-letter case, Unicode decomposition, spelling, synonym or fuzzy normalization",
    ]))
    return digest(canonical(["typed-answer-key", str(key.get("schema", 1)), key["id"], str(key["version"]),
                             "a2-21-owner-trim-v2", rules, canonical(key["acceptedAnswers"])]))


class Packet:
    def __init__(self, pack):
        self.pack = pack
        self.items = {item["id"]: item for item in pack["items"]}
        self.records = {record["itemId"]: record for record in pack["provenanceRecords"]}
        self.examples = {example["id"]: example for example in pack["examples"]}
        self.units = {unit["number"]: unit for unit in pack["units"]}
        self.sessions = {session["id"]: session for unit in self.units.values() for session in unit["sessions"]}
        self.steps = {step["id"]: step for session in self.sessions.values() for step in session["steps"]}
        self.objectives = {objective["id"]: objective for unit in self.units.values() for objective in unit["objectives"]}
        self.reworded = defaultdict(dict)
        self.updated = set()
        self.retired = set()

    def set(self, row, field_name, value):
        if row.get(field_name) != value:
            row[field_name] = value
            self.updated.add(row.get("id", row.get("itemId")))

    def copy(self, row, field_name, value, objective):
        original = row.get(field_name)
        if original == value:
            return
        self.set(row, field_name, value)
        unit = self.objectives[objective]["unitNumber"]
        previous = original if isinstance(original, list) else [original]
        current = value if isinstance(value, list) else [value]
        for old, new in zip(previous, current):
            if old != new and new:
                self.reworded[unit][new] = (old, objective)

    def patch(self, row, objective, replacements, fields):
        for name in fields:
            original = row.get(name)
            if original is None:
                continue
            def rewrite(text):
                for old, new in replacements:
                    text = text.replace(old, new)
                return text
            value = [rewrite(text) for text in original] if isinstance(original, list) else rewrite(original)
            self.copy(row, name, value, objective)

    def add_record(self, record):
        identity = record["itemId"]
        if identity in self.records:
            if self.records[identity] != record:
                raise ValueError(f"Conflicting record {identity}")
            return
        self.records[identity] = record
        self.pack["provenanceRecords"].append(record)
        self.updated.add(identity)

    def retire_record(self, identity):
        if identity in self.records:
            record = self.records.pop(identity)
            self.pack["provenanceRecords"].remove(record)
            self.retired.add(identity)

    def add_item(self, item):
        if item["id"] not in self.items:
            self.items[item["id"]] = item
            self.pack["items"].append(item)
            self.updated.add(item["id"])

    def move_before(self, session_id, moving, following):
        session = self.sessions[session_id]
        steps = [step for step in session["steps"] if step["id"] != moving]
        steps.insert(steps.index(self.steps[following]), self.steps[moving])
        self.set(session, "steps", steps)

    def cover_wording(self):
        """Bind revised learner wording to frozen evidence without rewriting old notes."""
        # Repair the draft's binding on new T21 records only. Existing audit records retain their evidence.
        for record in self.records.values():
            if record["itemId"].startswith("prov-ca-t21a-") and record["sourceRecordId"].startswith("ca-coverage:"):
                record["synthesis"]["objectiveOrClaimBinding"] = f"{record['objectiveId']}:wording:{digest(record['shippedText'])[:16]}"
        template = self.records["prov-t15an1-u6-possessive-our-your"]
        frozen = defaultdict(list)
        for record in self.records.values():
            if record["sourceId"] not in {"src-content-audit-research", "src-app-english-v2"}:
                frozen[(record["unitNumber"], record["objectiveId"])].append(record)
        for unit, changes in self.reworded.items():
            if unit == 1:
                continue
            for text, (old, objective) in changes.items():
                records = [r for r in self.records.values() if r["unitNumber"] == unit and r["shippedText"] == text]
                if records:
                    continue
                evidence = frozen[(unit, objective)]
                if not evidence:
                    raise ValueError(f"No frozen evidence for {objective} wording {text!r}")
                # Preserve the source lineage of the old wording when that record exists.
                prior = next((r for r in self.records.values()
                              if r["objectiveId"] == objective and r["shippedText"] == old), None)
                matching = [r for r in evidence if r["shippedText"] in text or r["shippedText"] in (old or "")]
                sources = matching or evidence
                citations = ", ".join(r["itemId"] for r in sources)
                previous = f" Previous coverage: {prior['itemId']}." if prior else ""
                note = (f"English wording authored for {NOTE}. Frozen evidence: {citations}.{previous}"
                        " The wording declares no semantic or rights approval.")
                record = deepcopy(template)
                record.pop("audioAssetId", None)
                record.update(itemId=f"prov-ca-t21a-u{unit}-{digest(text)[:16]}", unitNumber=unit,
                              objectiveId=objective, recordType="meaning",
                              sourceRecordId=f"ca-coverage:{objective}:{digest(text)[:16]}",
                              originalSourceText=f"{note}\n{text}", shippedText=text,
                              contentHash=digest(text), sourceHash=digest(f"{note}\n{text}"),
                              attribution=f"Russian Companion content-audit research synthesis; wording authored for {NOTE}.",
                              synthesis={"bibliography": note, "authorshipDeclaration": note,
                                         "objectiveOrClaimBinding": f"{objective}:wording:{digest(text)[:16]}",
                                         "sourceDateOrVersion": "2026-10-08"})
                self.add_record(record)

    def fix_literacy(self):
        steps, items, objectives = self.steps, self.items, self.objectives
        self.set(steps["u1-st-vowels-check"], "itemIds", ["u1-g-guided-print"])
        pair = deepcopy(items["u1-i-print-о"])
        pair.update(id="u1-g-print-o", prompt="Which uppercase letter matches this lowercase letter?")
        # Reverse the direction using the same Unicode letter facts as the paired example.
        pair["promptLetter"] = pair["promptLetter"].lower()
        pair["options"] = [row.split(" / ")[0] for row in pair["options"][:2]] + [items["u1-i-print-т"]["promptLetter"]]
        pair["answer"] = pair["promptLetter"].upper()
        pair["distractorRationales"] = []
        pair["feedback"] = "Look for the uppercase version of the same shape."
        self.add_item(pair)
        self.set(steps["u1-st-guided-print"], "itemIds", [pair["id"]])
        self.set(steps["u1-st-cons-check"], "kind", "CHECK")
        objective = objectives["obj-u1-letter-identity"]
        self.set(objective, "practiceStepIds", [i for i in objective["practiceStepIds"] if i != "u1-st-cons-check"])

        guided = items["u1-g-guided-confusable"]
        check = items["u1-i-н-not-h"]
        capital = check["promptLetter"]
        self.set(guided, "options", [pair["answer"], capital, items["u1-i-р-not-p"]["promptLetter"]])
        self.set(guided, "answer", capital)
        self.set(guided, "prompt", "Which uppercase letter matches this lowercase letter?")
        self.set(guided, "promptLetter", capital.lower())
        self.set(guided, "feedback", "Match the same Cyrillic letter in uppercase and lowercase.")
        self.set(guided, "distractorRationales", [])

        v, b = "u2-i-в-not-b", "u2-i-print-б"
        self.set(steps["u2-st-review-guided"], "itemIds", [v])
        self.set(steps["u2-st-review-v"], "itemIds", [b])
        self.set(steps["u2-st-check"], "itemIds", ["u2-i-я-identity"])
        objective = objectives["obj-u2-review"]
        if v in objective["checkItemIds"]:
            self.retired.add(f"{v} as a required check (retained as guided practice)")
        self.set(objective, "checkItemIds", [i for i in objective["checkItemIds"] if i != v])
        self.move_before("u1-s-check", "u1-st-type-letter-names", "u1-st-cumul")
        self.move_before("u2-s-check", "u2-st-type-final", "u2-st-check-pairs")

        dictation = items["u2-i-dictation"]
        cat = dictation["answer"]
        code = self.records["prov-u2-key-код"]["shippedText"]
        # D92a supersedes the temporary dual-answer draft. Preserve the original key and clip.
        key = deepcopy(dictation["typedAnswerKey"])
        if key["acceptedAnswers"] == [cat, code] and key["version"] == 2:
            key.update(acceptedAnswers=[cat], version=1)
            key["review"]["reviewedDigest"] = key_digest(key)
            self.set(dictation, "typedAnswerKey", key)
            dictation.pop("acceptedAnswerCitations", None)
        draft = f"{cat} (cat) and {code} (code) end in the same sound. Both spellings fit this recording."
        for draft_id in ("prov-t21a-u2-dictation-homophone", f"prov-ca-t21a-u2-{digest(draft)[:16]}"):
            if draft_id in self.records:
                self.pack["provenanceRecords"].remove(self.records.pop(draft_id))
                self.updated.add(draft_id)
        self.set(dictation, "prompt", "Type the word you hear. It means cat.")
        self.copy(dictation, "feedback",
                  f"{cat} means cat. {code} (code) ends in the same sound, so the meaning tells you to write {cat[-1]}.",
                  dictation["objectiveId"])

        for row in [*items.values(), *self.examples.values()]:
            objective = self.objectives.get(row.get("objectiveId"))
            if not objective or objective["unitNumber"] not in (1, 2) or row.get("sourceId") != "src-app-english-v2":
                continue
            fields = [row.get("display", ""), row.get("answer", ""), *row.get("options", [])]
            if any(re.fullmatch(r"[\u0400-\u052f] / [\u0400-\u052f]", text) for text in fields):
                self.set(row, "sourceId", "src-unicode-cyrillic")

    def fix_case_role(self):
        objective = "obj-u4-nominative"
        item = self.items["u4-i-nom-role-train"]
        src = ROOT / "catalog/sources/units-3-5/wikibooks/personal-pronouns-3598527.txt"
        span = next(line for line in src.read_text(encoding="utf-8").splitlines() if line.startswith(":Accusative: I love thee"))
        cue = span.split("'''")[1]
        key = "The person being addressed is the direct object, in the accusative case."
        other = "The person being addressed is the subject, in the nominative case."
        prompt = "What role does the pronoun for the person being addressed have in this sentence?"
        feedback = "The person being addressed receives the action of the verb. That pronoun is the direct object."
        rationale = "The speaker performs the action. The person being addressed receives it."
        previous_ids = [f"prov-ca-u4-role-u4-i-nom-role-train-{index}" for index in range(3)]
        new_ids = [f"prov-ca-t21a-u4-direct-object-{index}" for index in range(3)]
        tuple_text = f"tuple-v1:1;{field(cue)}{field(key)}1;{field(other)}"
        original = f"Wikibooks Russian Personal pronouns, revision 3598527.\n{span}\n{feedback}\nTuple-v1:{tuple_text}"
        if new_ids[0] not in self.records:
            for old_id, new_id, text in zip(previous_ids, new_ids, [cue, key, other]):
                row = deepcopy(self.records[old_id])
                row.update(itemId=new_id, shippedText=text, originalSourceText=original,
                           sourceHash=digest(original), contentHash=digest(text))
                row["synthesis"].update(bibliography="Wikibooks Russian/Grammar/Personal pronouns, revision 3598527, accusative example.",
                                        authorshipDeclaration=f"Russian quoted verbatim. English authored for {NOTE}.",
                                        objectiveOrClaimBinding=f"{objective}:{new_id}",
                                        applications=[{"cue": cue, "answer": key, "distractors": [other]}])
                self.add_record(row)
                self.retire_record(old_id)
        native_id = "prov-t21a-u4-direct-object-clause"
        native = deepcopy(self.records["prov-u4-role-native-train"])
        native.update(itemId=native_id, sourceId="src-wikibooks-russian-cc-by-sa",
                      sourceRevision="3598527", sourceUrl="https://en.wikibooks.org/wiki/Russian/Grammar/Personal_pronouns?oldid=3598527",
                      sourceRecordId="t21a-direct-object:personal-pronouns-3598527:32",
                      shippedText=cue, originalSourceText=span, sourceHash=digest(span), contentHash=digest(cue))
        self.add_record(native)
        self.set(item, "promptLetter", cue)
        self.copy(item, "prompt", prompt, objective)
        self.copy(item, "answer", key, objective)
        self.copy(item, "options", [key, other], objective)
        self.copy(item, "feedback", feedback, objective)
        self.copy(item, "distractorRationales", ["", rationale], objective)
        assessment = dict(item["assessment"], answerSourceIds=[new_ids[1]], distractorSourceIds=["", new_ids[2]],
                          distractorDifference=["", rationale], whyAnswerDemonstratesObjective=feedback,
                          contrastMembers=[key, other], relationParticipantIds=new_ids)
        self.set(item, "assessment", assessment)

        check = next(check for check in self.pack["contentChecks"] if check["id"] == objective)
        source_pin = dict(check["sources"][0], id=native_id)
        for name in ("sourceId", "sourceRevision", "sourceUrl", "sourceRecordId", "sourceHash", "shippedText"):
            source_pin[name] = native[name]
        check["sources"] = [row for row in check["sources"] if row["id"] != native_id] + [source_pin]
        for pin in check["items"]:
            if pin["id"] == item["id"]:
                pin["promptSourceId"] = native_id
        session = self.sessions["u4-s-nominative"]
        teaching = [step for step in session["steps"] if step["kind"] == "TEACH"]
        contrast = f"{cue} means ‘I love you’. {key}"
        last = teaching[-1]
        if contrast not in last["body"]:
            self.copy(last, "body", f"{last['body']}\n\n{contrast}", objective)
        remediation = self.steps["u4-st-rem-nominative"]
        self.copy(remediation, "body", "\n\n".join(step["body"] for step in teaching), objective)
        print(f"{NOTE}: {item['id']} context pin dda4489bc809c77929b0faf6781fd81d77c3205eafbb0d60fcb1cb61c91523c7 -> {digest(original)}")

    def fix_prepositional(self):
        objective = "obj-u5-prepositional"
        form = self.records["prov-u5-prep-field-книга"]
        phrase = self.records["prov-u5-prep-o-knige"]["shippedText"]
        cue = phrase.split(" ", 1)[0]
        item = deepcopy(self.items["u5-i-type-kto"])
        item.update(id="u5-i-type-prep-book", objectiveId=objective, sourceId=form["sourceId"],
                    prompt="Complete the phrase meaning ‘about the book’. Type only the noun.",
                    promptLetter=cue, answer=form["shippedText"], keyCitation=form["itemId"],
                    feedback=f"The noun in the phrase {phrase} is in the prepositional case.")
        key = item["typedAnswerKey"]
        key.update(id="key-u5-i-type-prep-book", acceptedAnswers=[item["answer"]])
        key["review"]["reviewedDigest"] = key_digest(key)
        item.pop("acceptedAnswerCitations", None)
        self.add_item(item)
        self.reworded[5][item["feedback"]] = (None, objective)
        step = self.steps["u5-st-check-prepositional"]
        self.set(step, "itemIds", list(dict.fromkeys([item["id"], *step["itemIds"]])))
        obj = self.objectives[objective]
        self.set(obj, "checkItemIds", list(dict.fromkeys([*obj["checkItemIds"], item["id"]])))
        self.move_before("u5-s-check", "u5-st-type-questions", "u5-st-check-questions")

        first = self.steps["u5-st-teach-prepositional-5"]
        text = "Use the prepositional case after " + first["body"].split(". ", 1)[-1].strip() if first["body"].startswith("Use these words") else first["body"]
        if text != first["body"]:
            text = text.replace("after ", "after these prepositions in the meanings shown. ", 1)
        self.copy(first, "body", text, objective)
        second = self.steps["u5-st-teach-prepositional-6"]
        old = "Each pair shows the first form, then the second form of the same word."
        ending = form["shippedText"][-1]
        source = self.records["prov-u5-prep-o-knige"]
        ending_source = ROOT / "catalog/sources/units-3-5/wikibooks/prepositional-4567336.txt"
        ending_line = next(line for line in ending_source.read_text(encoding="utf-8").splitlines()
                           if line.startswith("* Feminine nouns ending in"))
        for identity, text, span in (
            ("prov-t21a-u5-prepositional-ending", ending, ending_line),
            ("prov-t21a-u5-preposition-about", cue, source["originalSourceText"]),
        ):
            if text not in span:
                raise ValueError(f"Text for {identity} has no frozen source span")
            record = deepcopy(source)
            record.update(itemId=identity, sourceRecordId=f"t21a-prepositional:{identity}",
                          shippedText=text, originalSourceText=span, sourceHash=digest(span), contentHash=digest(text))
            self.add_record(record)
        self.copy(second, "body", second["body"].replace(old, f"In each pair, the second form ends in -{ending} and is used in the prepositional case."), objective)

    def fix_english_1_5(self):
        replacements = [
            ("How do you do?/How're things?.", "How are things?"),
            ("How do you do?/How're things?", "How are things?"),
            ("Choose once with the explanation still in view. Practise with the explanation in view.", ""),
            ("Proposed Lesson 2 continues handwritten forms and pronunciation in the book.", "Use Lesson 2 of your book to practise handwriting and pronunciation."),
            (" Marked example words are not installed.", ""),
            (" Handwriting assets are not installed.", ""),
            (" This list is the app's name inventory.", ""),
            (" This guided step still does not score a whole word.", ""),
            (" Say decline for these nouns. Do not say they conjugate.", ""),
            ("the supplied form for this entry.", "present tense."),
            (" Written punctuation is not listening practice.", ""),
            (" No new form needs to be invented.", ""),
            ("Three greetings", "Greetings and polite expressions"),
            ("So, in Russian, nouns have an intrinsic property called 'gender', which comes in three types: masculine, feminine, and neuter.",
             "Russian nouns are masculine, feminine, or neuter."),
            ("говори́ть — to speak", "говори́ть — speak"),
        ]
        fields = ("title", "body", "bookDirection", "companionDirection")
        for unit in self.pack["units"][:5]:
            default = unit["objectives"][0]["id"]
            links = {step: o["id"] for o in unit["objectives"] for step in o.get("instructionStepIds", []) + o.get("remediationStepIds", [])}
            for session in unit["sessions"]:
                for step in session["steps"]:
                    self.patch(step, links.get(step["id"], default), replacements, fields)
        for item in self.items.values():
            if self.objectives[item["objectiveId"]]["unitNumber"] <= 5:
                self.patch(item, item["objectiveId"], replacements, ("prompt", "feedback", "answer", "options", "distractorRationales"))
        for example in self.examples.values():
            if self.objectives[example["objectiveId"]]["unitNumber"] <= 5:
                self.patch(example, example["objectiveId"], replacements, ("display", "note"))
        for ref in self.pack["references"]:
            if 1 <= ref["introducedInUnit"] <= 5:
                unit = self.units[ref["introducedInUnit"]]
                suffix = ref["id"].split("-", 2)[-1]
                obj = next((o["id"] for o in unit["objectives"] if o["id"].endswith("-" + suffix)), unit["objectives"][0]["id"])
                self.patch(ref, obj, replacements, ("summary", "detail"))
        for identity, body in (
            ("u1-st-orient", "Start with printed letters. Use Lesson 1 of your book for words and pronunciation practice."),
            ("u1-st-pronunciation", "Read the pronunciation notes in your book for each new letter. You can save a recording of your practice."),
        ):
            self.set(self.steps[identity], "body", body)
        signs = self.steps["u1-st-signs"]
        letter = self.items["u1-i-й-not-vowel"]["promptLetter"]
        sentence = f"{letter} is a consonant."
        if sentence not in signs["body"]:
            self.set(signs, "body", signs["body"] + " " + sentence)
        for item_id, old, new in (("u3-i-gender-город", "city", "town"), ("u3-i-gender-мама", "mother", "mom")):
            item = self.items[item_id]
            self.patch(item, item["objectiveId"], [(old, new), (old.title(), new.title())], ("feedback", "distractorRationales"))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.parse_args()
    old = ASSET.read_text(encoding="utf-8")
    packet = Packet(loads(old))
    packet.fix_literacy()
    packet.fix_case_role()
    packet.fix_prepositional()
    packet.fix_english_1_5()
    packet.cover_wording()
    new = dumps(packet.pack)
    if new != old:
        ASSET.write_text(new, encoding="utf-8")
    for identity in sorted(packet.updated):
        print(f"Updated {identity}")
    for identity in sorted(packet.retired):
        print(f"OWNER_ACCEPTED retirement {identity}")
    if new == old:
        print("No changes.")


if __name__ == "__main__":
    main()
