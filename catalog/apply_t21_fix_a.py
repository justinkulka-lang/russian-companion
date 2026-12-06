#!/usr/bin/env python3
"""Apply the T21-FIX-A findings to the offline curriculum."""
import argparse
from collections import defaultdict
from copy import deepcopy
from hashlib import sha256
import json
from pathlib import Path
import re
import sys
import unicodedata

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


def normalized(text):
    """Compare display text as the sequence-aware assessment diagnostic does."""
    text = unicodedata.normalize("NFC", text).replace("\u0301", "").replace("ё", "е").replace("Ё", "Е")
    first_letter = re.search(r"[^\W\d_]", text)
    if first_letter:
        index = first_letter.start()
        text = text[:index] + text[index].lower() + text[index + 1:]
    return " ".join(text.split())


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
                if not evidence and self.objectives[objective]["kind"] == "SELF_ATTESTATION":
                    continue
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
            print(f"{NOTE}: {item['id']} context pin dda4489bc809c77929b0faf6781fd81d77c3205eafbb0d60fcb1cb61c91523c7 -> {digest(original)}")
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


    def native_selection(self, unit, objective, text, template, span, suffix):
        record = deepcopy(template)
        record.update(itemId=f"prov-t21a-u{unit}-{suffix}", unitNumber=unit, objectiveId=objective,
                      sourceRecordId=f"t21a:{template['sourceRevision']}:{suffix}",
                      shippedText=text, originalSourceText=span, sourceHash=digest(span), contentHash=digest(text))
        if text not in re.sub(r"'{2,}", "", span):
            raise ValueError(f"Frozen evidence for {record['itemId']} does not contain the selection")
        self.add_record(record)
        return record

    def render_rule(self, step_id, objective, sentence, title=None):
        step = self.steps[step_id]
        if sentence not in step["body"]:
            self.copy(step, "body", f"{step['body'].strip()}\n\n{sentence}", objective)
        if title is not None:
            self.set(step, "title", title)

    def revise_cue(self, identity, record_id, description=None, answer_description=None):
        item = self.items[identity]
        objective = item["objectiveId"]
        record = self.records[record_id]
        if item.get("promptLetter") == record["shippedText"]:
            return
        if record["objectiveId"] != objective and item.get("assessment"):
            record = dict(record, itemId=f"prov-t21a-{identity}-cue", objectiveId=objective)
            self.add_record(record)
        self.copy(item, "promptLetter", record["shippedText"], objective)
        if not item.get("assessment"):
            return
        a = item["assessment"]
        feedback = f"{record['shippedText']} is {description}. {item['answer']} is {answer_description} of the same word."
        old = item["feedback"]
        self.copy(item, "feedback", feedback, objective)
        updated = dict(a, whyAnswerDemonstratesObjective=feedback,
                       relationParticipantIds=[record["itemId"], *a["relationParticipantIds"][1:]])
        self.set(item, "assessment", updated)
        if old in item.get("russianFacts", []):
            sentences = re.findall(r"[^.!?]+[.!?]+", feedback)
            sentences = [sentence.strip() for sentence in sentences]
            self.set(item, "russianFacts", [fact for fact in item["russianFacts"] if fact != old] + sentences)
            sources = dict(item["russianFactSources"])
            del sources[old]
            unit = self.objectives[objective]["unitNumber"]
            for sentence in sentences:
                sources[sentence] = [record["itemId"], *a["answerSourceIds"]]
                self.reworded[unit][sentence] = (old, objective)
            self.set(item, "russianFactSources", sources)

    def use_english_cue(self, identity, cue, prompt):
        item = self.items[identity]
        self.copy(item, "promptLetter", cue, item["objectiveId"])
        self.set(item, "prompt", prompt)

    def english_application(self, identity, cue, distractor_reason=None):
        item = self.items[identity]
        a = item["assessment"]
        if item.get("promptLetter") == cue:
            return
        objective = item["objectiveId"]
        base = self.records[a["relationParticipantIds"][0]]
        note = f"Application wording authored for {NOTE}; frozen evidence: {base['itemId']}."
        distractors = [text for text in item["options"] if text != item["answer"]]
        texts = [cue, item["answer"], *distractors]
        original = "\n".join([base["originalSourceText"], note, *texts])
        template = self.records["prov-t15an1-u6-possessive-our-your"]
        participants = []
        for i, text in enumerate(texts):
            record = deepcopy(template)
            record.update(itemId=f"prov-ca-t21a-{identity}-{i}", unitNumber=base["unitNumber"], objectiveId=objective,
                          recordType="label", sourceRecordId=f"t21a-application:{identity}",
                          shippedText=text, originalSourceText=original, contentHash=digest(text), sourceHash=digest(original),
                          synthesis={"bibliography": note, "authorshipDeclaration": note,
                                     "objectiveOrClaimBinding": f"{objective}:{identity}",
                                     "sourceDateOrVersion": "2026-10-08",
                                     "applications": [{"cue": cue, "answer": item["answer"], "distractors": distractors}]})
            record.pop("audioAssetId", None)
            self.add_record(record)
            participants.append(record["itemId"])
        wrongs = dict(zip(distractors, participants[2:]))
        self.set(item, "promptLetter", cue)
        replacement = dict(a, evidenceMode="STATED_APPLICATION", relationKind="STATED_APPLICATION",
                           relationParticipantIds=participants, answerSourceIds=participants[1:2],
                           distractorSourceIds=[wrongs.get(option, "") for option in item["options"]])
        if distractor_reason:
            differences = ["" if option == item["answer"] else distractor_reason for option in item["options"]]
            self.set(item, "distractorRationales", differences)
            replacement.update(distractorDifference=differences,
                               whyAnswerDemonstratesObjective=item["feedback"], contrastMembers=item["options"])
            item.pop("russianFacts", None)
            item.pop("russianFactSources", None)
        self.set(item, "assessment", replacement)

    def reorder_checks(self, unit_number):
        unit = self.units[unit_number]
        for session in unit["sessions"]:
            steps = [step for step in session["steps"] if step["kind"] == "CHECK"]
            if len(steps) < 2 or any(step["kind"] == "TEACH" for step in session["steps"]):
                continue
            origin = {item_id: step for step in steps for item_id in step["itemIds"]}
            ids = list(origin)
            keys = {}
            displays = {}
            for identity in ids:
                item = self.items[identity]
                review_key = item.get("typedAnswerKey")
                keys[identity] = {normalized(text) for text in review_key["acceptedAnswers"] if text} if review_key else {normalized(item["answer"])}
                cue = item.get("promptLetter") if item.get("promptLetterRole", "CUE") == "CUE" else None
                prompts = {normalized(text) for text in (item["prompt"], cue) if text}
                feedback = {normalized(text) for text in item["options"] + [item["feedback"]] + item.get("distractorRationales", []) if text}
                displays[identity] = (prompts, feedback)
            blocked = {identity: set() for identity in ids}
            for following in ids:
                for earlier, (prompts, feedback) in displays.items():
                    if following == earlier:
                        continue
                    visible = prompts | feedback if self.items[following].get("typedAnswerKey") else prompts
                    if keys[following] & visible:
                        blocked[earlier].add(following)
            ordered = []
            while blocked:
                ready = [item_id for item_id in ids if item_id in blocked and not blocked[item_id]]
                if not ready:
                    raise ValueError(f"Disclosure cycle in {session['id']}: {blocked}")
                next_id = ready[0]
                ordered.append(next_id)
                del blocked[next_id]
                for needs in blocked.values():
                    needs.discard(next_id)
            if ids == ordered and len(origin) == sum(len(step["itemIds"]) for step in steps):
                continue
            rows = []
            runs = defaultdict(int)
            for item_id in ordered:
                step = origin[item_id]
                if not rows or rows[-1][0] != step["id"]:
                    runs[step["id"]] += 1
                    suffix = runs[step["id"]]
                    copy = dict(step, itemIds=[])
                    if suffix != 1:
                        copy["id"] = f"{step['id']}-continuation-{suffix}"
                        self.steps[copy["id"]] = copy
                        self.updated.add(copy["id"])
                    rows.append((step["id"], copy))
                rows[-1][1]["itemIds"].append(item_id)
            before = session["steps"].index(steps[0])
            others = [step for step in session["steps"] if step["kind"] != "CHECK"]
            others[before:before] = [row for _, row in rows]
            self.set(session, "steps", others)

    def original_teaching_repairs(self, first, last):
        matching = []
        for objective in self.objectives.values():
            if not first <= objective["unitNumber"] <= last:
                continue
            steps = [self.steps[x] for x in objective.get("instructionStepIds", [])]
            teaching = [step for step in steps if step["kind"] == "TEACH"]
            if not teaching:
                continue
            text = "\n\n".join(step["body"] for step in teaching)
            for identity in objective.get("remediationStepIds", []):
                repair = self.steps[identity]
                if repair["body"] == text:
                    matching.append((objective["id"], repair, teaching))
        return matching

    def restore_matching_repairs(self, repairs):
        for objective, repair, teaching in repairs:
            if self.objectives[objective]["kind"] == "GUIDANCE":
                continue
            self.copy(repair, "body", "\n\n".join(step["body"] for step in teaching), objective)
            self.patch_claim_markers(repair, objective, ())

    def fix_units_6_10(self):
        matching_repairs = self.original_teaching_repairs(6, 10)
        steps, items = self.steps, self.items
        for identity, cue in (
            ("u6-g-third-0", "a masculine or neuter singular possessor (his, its)"),
            ("u6-i-third-1", "a feminine singular possessor (her)"),
            ("u6-i-third-2", "several possessors (their)"),
        ):
            self.english_application(identity, cue)
        possessives = self.objectives["obj-u6-possessive"]
        checks = possessives["checkItemIds"]
        closed = "u6-i-possessive-1"
        self.set(possessives, "checkItemIds", [identity for identity in checks if identity != closed] + [closed])
        self.revise_genitive_dictionary_check()

        for identity in ("u6-st-teach-possessive-4", "u6-st-rem-possessive"):
            step = steps[identity]
            self.copy(step, "body", re.sub(r" For [^.]+ choose [^.]+\.", "", step["body"]), "obj-u6-possessive")
            self.patch_claim_markers(step, "obj-u6-possessive", ())
        for ending, former_gloss, meaning in (
            ("1", "the house", "I was walking into the house"),
            ("3", "the street", "I was walking onto the street"),
        ):
            step = steps[f"u6-st-teach-direction-{ending}"]
            example = self.examples[step["exampleIds"][0]]
            self.copy(example, "note", meaning, "obj-u6-direction")
            phrase = example["display"]
            for target in (step, steps["u6-st-rem-direction"]):
                body = target["body"]
                self.copy(target, "body", body.replace(f"{phrase} — {former_gloss}", f"{phrase} — {meaning}"), "obj-u6-direction")
        self.render_rule("u6-st-teach-object-2", "obj-u6-object", "Use the accusative case for the direct object of a verb.", "Direct objects")

        for identity, source, description, key_description in (
            ("u7-i-default-1", "prov-ex-or-u7-place-4", "a masculine or neuter singular prepositional form", "the masculine singular nominative form"),
            ("u7-i-default-4", "prov-ex-or-u7-question-3", "the plural nominative form", "the masculine singular nominative form"),
            ("u7-i-question-3", "prov-ex-or-u7-question-3", "the plural nominative form", "the masculine singular nominative form"),
            ("u7-i-demonstrative-3", "prov-ex-or-u7-demonstrative-2", "the neuter singular nominative form", "the feminine singular nominative form"),
            ("u7-i-place-2", "prov-t15b-u7-place-khoroshiy-decl-f-nom", "the feminine singular nominative form", "the masculine singular prepositional form"),
            ("u8-i-plural-6", "prov-t15c-u8-plural-kniga-sg-dat", "the singular dative form", "the plural nominative form"),
            ("u8-i-spelling-3", "prov-t15c-u8-spelling-khoroshiy-decl-f-nom", "the feminine singular nominative form", "the neuter singular nominative form"),
            ("u10-i-adjective-3", "prov-ex-or-u10-adjective-9", "the feminine singular genitive form", "the masculine singular genitive form"),
        ):
            self.revise_cue(identity, source, description, key_description)
        groups = {
            "novo": ("new", ["novaya", "novoe", "novye", "novogo", "novuyu", "novom"]),
            "khorosho": ("good", ["khoroshaya", "khoroshee", "khoroshie", "khoroshem"]),
            "kak": ("what kind of", ["kakaya", "kakoe"]),
        }
        for meaning, ids in groups.values():
            for suffix in ids:
                identity = f"u7-i-type-{suffix}"
                item = items[identity]
                prompt = item["prompt"].replace("the shown adjective", "the adjective with this meaning")
                if suffix == "novogo":
                    prompt = "Type the accusative form that agrees with a masculine singular animate noun (the same form as the genitive)."
                self.use_english_cue(identity, meaning, prompt)
        for identity, cue, prompt in (
            ("u8-i-type-knigi", "book", "Type the nominative plural of the Russian word with this meaning."),
            ("u10-i-type-khoroshego", "good", "Type the masculine singular genitive form of the adjective with this meaning."),
        ):
            self.use_english_cue(identity, cue, prompt)

        objective = self.objectives["obj-u7-adverb-invariance"]
        self.set(objective, "kind", "GUIDANCE")
        self.set(objective, "gating", False)
        self.set(objective, "practiceStepIds", [])
        self.set(objective, "exampleIds", [])
        for cap in list(self.pack["sourceCapabilities"]):
            if cap["id"] == "cap-u7-adverb-invariance":
                self.pack["sourceCapabilities"].remove(cap)
                self.retired.add(cap["id"])
        for identity in ("u7-i-adverb-invariance-1", "u7-i-adverb-invariance-2", "u7-i-manner-1", "u7-g-adverb-invariance-0"):
            if identity not in items:
                continue
            item = items.pop(identity)
            self.pack["items"].remove(item)
            self.retired.add(identity)
            for obj in self.objectives.values():
                if identity in obj.get("checkItemIds", []):
                    self.set(obj, "checkItemIds", [i for i in obj["checkItemIds"] if i != identity])
            for session in self.sessions.values():
                for step in list(session["steps"]):
                    if identity in step.get("itemIds", []):
                        ids = [i for i in step["itemIds"] if i != identity]
                        if ids:
                            self.set(step, "itemIds", ids)
                        else:
                            self.set(session, "steps", [st for st in session["steps"] if st != step])
                            self.retired.add(step["id"])
        quick, well = (items[f"u7-i-{n}"]["promptLetter"] for n in ("manner-2", "adverb-1"))
        rule = f"Adverbs such as {quick} and {well} keep the same form across case, gender, and number."
        for identity, title, text in (
            ("u7-st-teach-adverb-invariance-1", "Adverbs keep their form", rule),
            ("u7-st-teach-adverb-invariance-2", "How an action is done", "An adverb can describe how someone does something."),
            ("u7-st-teach-adverb-invariance-english", "Adverbs and agreement", "The gender and number of the subject do not change the adverb."),
            ("u7-st-rem-adverb-invariance", "Adverbs keep their form", rule),
            ("u7-st-teach-manner-1", "How an action is done", "An adjective describes a noun. A manner adverb describes how an action is done."),
            ("u7-st-teach-manner-3", "Compare an adjective and an adverb", f"The adjective means fast. The adverb {quick} means quickly."),
        ):
            step = steps[identity]
            obj = "obj-u7-adverb-paradigm" if "manner" in identity else objective["id"]
            self.copy(step, "body", text, obj)
            self.set(step, "title", title)
            if "invariance" in identity:
                self.set(step, "exampleIds", [])
                for marker in ("russianFacts", "russianFactSources"):
                    if marker in step:
                        del step[marker]
        self.fix_ending_rules_and_glosses()
        self.restore_matching_repairs(matching_repairs)
        self.mark_middle_unit_rules(rule)
        self.update_manner_evidence()
        for number in range(6, 11):
            self.reorder_checks(number)

    def revise_genitive_dictionary_check(self):
        item = self.items["u10-i-preposition-4"]
        objective = item["objectiveId"]
        cue = self.records["prov-ex-or-u10-preposition-19"]
        self.revise_cue(item["id"], cue["itemId"], "the feminine singular nominative form", "the masculine singular nominative form")
        distractors = []
        for source, form in (("prov-ex-or-u6-possessive-6", "neuter singular"), ("prov-ex-or-u6-possessive-7", "plural")):
            record = dict(self.records[source], itemId=f"prov-t21a-u10-possessive-{form.replace(' ', '-')}",
                          unitNumber=10, objectiveId=objective)
            self.add_record(record)
            text = record["shippedText"]
            distractors.append((record["itemId"], text, f"{text} is the {form} nominative form."))
        options = [item["answer"], *(text for _, text, _ in distractors)]
        reasons = ["", *(reason for _, _, reason in distractors)]
        a = item["assessment"]
        self.set(item, "options", options)
        self.copy(item, "distractorRationales", reasons, objective)
        self.set(item, "assessment", dict(a, contrastMembers=options, distractorDifference=reasons,
                                          distractorSourceIds=["", *(id for id, _, _ in distractors)],
                                          relationParticipantIds=[cue["itemId"], *a["answerSourceIds"],
                                                                  *(id for id, _, _ in distractors)]))
        self.patch_claim_markers(item, objective, ())
        facts = dict(item["russianFactSources"])
        for identity, _, reason in distractors:
            facts[reason] = [identity]
        self.set(item, "russianFacts", list(facts))
        self.set(item, "russianFactSources", facts)

    def fix_ending_rules_and_glosses(self):
        steps = self.steps
        for step_id, objective, title, rule in (
            ("u7-st-teach-demonstrative-2", "obj-u7-demonstrative", "Demonstratives and agreement",
             "A demonstrative agrees with the noun in gender, number, and case."),
            ("u7-st-teach-place-2", "obj-u7-place", "Masculine and neuter prepositional endings",
             "In the prepositional singular, masculine and neuter adjectives usually end in -ом. Soft adjectives and adjectives with the five-letter spelling pattern can take -ем."),
            ("u7-st-teach-objectadj-2", "obj-u7-objectadj", "Accusative adjective endings",
             "A feminine singular adjective takes -ую or -юю in the accusative. With a masculine singular animate noun, the adjective takes the same form as in the genitive."),
            ("u8-st-teach-plural-2", "obj-u8-plural", "Nominative plural noun endings",
             "Many masculine and feminine nouns take -ы or -и in the nominative plural. Many neuter nouns and some masculine nouns take -а."),
            ("u10-st-teach-preposition-2", "obj-u10-preposition", "Genitive singular noun endings",
             "Many masculine and neuter nouns end in -а in the genitive singular. Feminine nouns ending in -а usually take -ы, with -и after a consonant covered by the spelling rule."),
            ("u10-st-teach-adjective-2", "obj-u10-adjective", "Genitive adjective endings",
             "In the genitive singular, masculine and neuter adjectives use -ого or -его. In the genitive singular, feminine adjectives use -ой or -ей. In the genitive plural, adjectives use -ых or -их."),
        ):
            self.render_rule(step_id, objective, rule, title)

        genitive = ROOT / "catalog/sources/units-6-10/wikibooks/genitive-4567338.txt"
        adjectives = ROOT / "catalog/sources/units-6-10/wikibooks/adjectives-4292379.txt"
        accusative = ROOT / "catalog/sources/units-6-10/wikibooks/accusative-4330404.txt"
        feminine_rule = adjectives.read_text(encoding="utf-8").splitlines()[32]
        self.native_selection(7, "obj-u7-objectadj", "юю", self.records["prov-t15b-u7-a33"],
                              feminine_rule, "soft-accusative-ending")
        self.freeze_endings(8, "obj-u8-plural", "prov-t15g-u8-064", accusative, 37, ("ы", "и", "а"))
        self.freeze_endings(10, "obj-u10-preposition", "prov-t15g-u10-114", genitive, 90, ("а", "ы", "и"))
        self.freeze_endings(10, "obj-u10-adjective", "prov-t15g-u10-114", adjectives, 45, ("ого", "его"))
        self.freeze_endings(10, "obj-u10-adjective", "prov-t15g-u10-116", adjectives, 47, ("ой", "ей"))
        self.freeze_endings(10, "obj-u10-adjective", "prov-t15g-u10-117", adjectives, 49, ("ых", "их"))
        counting_rule = genitive.read_text(encoding="utf-8").splitlines()[13]
        genitive_source = next(record for record in self.records.values() if record["sourceRevision"] == "4567338")
        self.native_selection(8, "obj-u8-irregular", re.sub(r"'{2,}", "", counting_rule),
                              genitive_source, counting_rule, "count-five")

        for identity, note in (
            ("ex-or-u6-feminine-1", "book (accusative singular)"),
            ("ex-or-u6-feminine-3", "mom (accusative singular)"),
            ("ex-or-u6-feminine-5", "woman (accusative singular)"),
            ("ex-u9-pattern-0", "one hour"),
        ):
            example = self.examples[identity]
            former = example["note"]
            self.copy(example, "note", note, example["objectiveId"])
            if identity.startswith("ex-or-u6"):
                for target in self.steps.values():
                    if target["id"].startswith(("u6-st-teach-feminine", "u6-st-rem-feminine")):
                        self.copy(target, "body", target["body"].replace(f"{example['display']} — {former}", f"{example['display']} — {note}"),
                                  example["objectiveId"])
        notes = {"столы́": "tables", "стола́": "table (genitive singular)", "столо́в": "tables (genitive plural)",
                 "же́нщин": "women (genitive or accusative plural)", "же́нщины": "women (nominative plural)",
                 "бра́тья": "brothers", "бра́тьев": "brothers (genitive or accusative plural)"}
        for example in self.examples.values():
            unit = self.objectives[example["objectiveId"]]["unitNumber"]
            if unit not in (8, 9, 10) or example["display"] not in notes:
                continue
            display, former, objective = example["display"], example["note"], example["objectiveId"]
            note = notes[display]
            self.copy(example, "note", note, objective)
            replacement = ((f"{display} — {former}.", f"{display} — {note}."),)
            for step in self.steps.values():
                if example["id"] in step.get("exampleIds", []):
                    self.patch(step, objective, replacement, ("body",))
                    self.patch_claim_markers(step, objective, replacement)


        self.render_rule("u8-st-teach-irregular-2", "obj-u8-irregular",
                         "The phrase uses the genitive plural after the number five. Unit 9 explains the counting pattern.",
                         "Preview the form after five")
        self.regroup_examples("u8-st-teach-irregular-", "obj-u8-irregular",
                              [(3, ("ex-or-u8-irregular-1", "ex-or-u8-irregular-2"), "Brother and brothers"),
                               (4, ("ex-or-u8-irregular-3", "ex-or-u8-irregular-4"), "Friend and friends"),
                               (5, ("ex-or-u8-irregular-5", "ex-or-u8-irregular-6"), "Person and people"),
                               (6, ("ex-or-u8-irregular-7", "ex-or-u8-irregular-8"), "Son and sons")])
        counting_example = self.examples["ex-u8-irregular-0"]
        self.copy(counting_example, "note", "Table, five tables (genitive plural after five, explained in Unit 9)", "obj-u8-irregular")
        table_preview = steps["u8-st-teach-irregular-1"]
        self.copy(table_preview, "body", "Here is a preview of how a noun changes after five.", "obj-u8-irregular")
        self.set(table_preview, "exampleIds", ["ex-u8-irregular-0"])
        self.set(table_preview, "title", "Counting preview")

        earlier = steps["u9-st-teach-quantity-3"]
        later = steps["u9-st-teach-quantity-1"]
        pair_id = "ex-u9-quantity-3"
        if pair_id in earlier["exampleIds"]:
            example = self.examples[pair_id]
            line = f"{example['display']} — {example['note']}."
            self.copy(earlier, "body", earlier["body"].replace(f" {line}", ""), "obj-u9-quantity")
            self.copy(later, "body", f"{later['body'].strip()} {line}", "obj-u9-quantity")
            self.set(earlier, "exampleIds", [x for x in earlier["exampleIds"] if x != pair_id])
            self.set(later, "exampleIds", [*later["exampleIds"], pair_id])
        quantity_teaching = [step for step in self.sessions["u9-s-quantity"]["steps"] if step["kind"] == "TEACH"]
        teaching_examples = dict.fromkeys(identity for step in quantity_teaching for identity in step.get("exampleIds", []))
        self.set(steps["u9-st-rem-quantity"], "exampleIds", list(teaching_examples))

        women = [re.sub(r"'{2,}", "", line.split(" - ", 1)[1]).split(" - ", 1)[0].rstrip(".")
                 for line in accusative.read_text(encoding="utf-8").splitlines()
                 if line.lstrip(":*").startswith(("These women like me.", "I like these women."))]
        evidence = next(r for r in self.records.values() if r["objectiveId"] == "obj-u10-animate" and
                        r["sourceRevision"] == "4330404")
        for index, (sentence, gloss) in enumerate(zip(women, ("These women like me.", "I like these women.")), 28):
            span = accusative.read_text(encoding="utf-8").splitlines()[index-1]
            self.native_selection(10, "obj-u10-animate", sentence, evidence, span, f"women-{index}")
            self.render_rule("u10-st-teach-animate-1", "obj-u10-animate", f"{sentence} — {gloss}", "Subjects and direct objects")
        for identity, replacement in (
            ("u7-st-teach-adverb-2", "Adverbs in sentences"),
            ("u7-st-teach-adverb-pairs-2", "Adjective and adverb pairs"),
            ("u10-st-teach-pronoun-2", "A genitive pronoun after a preposition"),
        ):
            self.set(steps[identity], "title", replacement)
        self.regroup_examples("u10-st-teach-preposition-", "obj-u10-preposition",
                              [(7, ("ex-or-u10-preposition-10",), "Possession and location"),
                               (8, ("ex-or-u10-preposition-11", "ex-or-u10-preposition-12"), "Milk in two cases"),
                               (9, ("ex-or-u10-preposition-13", "ex-or-u10-preposition-14"), "Window in two cases"),
                               (10, ("ex-or-u10-preposition-15", "ex-or-u10-preposition-16"), "Friend in two cases")])

        self.regroup_examples("u7-st-teach-place-", "obj-u7-place", [
            (3, ("ex-u7-place-2",), "A prepositional phrase for location"),
            (4, ("ex-or-u7-place-3", "ex-or-u7-place-4"), "The adjective for new in two cases"),
            (5, ("ex-or-u7-place-6", "ex-or-u7-place-7"), "The adjective for good in two cases"),
        ])
        self.regroup_examples("u10-st-teach-pronoun-", "obj-u10-pronoun", [
            (3, ("ex-u10-pronoun-5", "ex-u10-pronoun-2"), "First-person singular pronouns"),
            (4, ("ex-u10-pronoun-6", "ex-u10-pronoun-7"), "First-person plural pronouns"),
            (5, ("ex-u10-pronoun-8", "ex-u10-pronoun-10"), "Second-person singular pronouns"),
            (6, ("ex-u10-pronoun-9", "ex-u10-pronoun-11"), "Second-person plural pronouns"),
            (7, ("ex-u10-pronoun-3", "ex-or-u10-pronoun-13", "ex-or-u10-pronoun-14"), "Third-person singular genitives"),
            (8, ("ex-u10-pronoun-12", "ex-u10-pronoun-4"), "Third-person plural pronouns"),
            (9, ("ex-or-u10-pronoun-15",), "The form for their"),
        ])
        self.regroup_examples("u10-st-teach-adjective-", "obj-u10-adjective", [
            (3, ("ex-u10-adjective-2",), "Genitive adjectives in a sentence"),
            (4, ("ex-or-u10-adjective-3", "ex-or-u10-adjective-4", "ex-or-u10-adjective-5", "ex-or-u10-adjective-6"), "The genitive forms for new"),
            (5, ("ex-or-u10-adjective-7", "ex-or-u10-adjective-8"), "The masculine genitive form for good"),
            (6, ("ex-or-u10-adjective-9",), "The feminine genitive form for good"),
        ])
        self.regroup_examples("u10-st-teach-animate-", "obj-u10-animate", [
            (3, ("ex-or-u10-animate-3", "ex-or-u10-animate-2"), "Women as subject and object"),
            (4, ("ex-or-u10-animate-4", "ex-or-u10-animate-5"), "Brothers as subject and object"),
            (5, ("ex-or-u10-animate-6",), "The object form for friends"),
        ])
        self.set(steps["u10-st-teach-animate-2"], "title", "The animate plural direct object")
        self.set(steps["u7-st-teach-manner-2"], "title", "Adverbs keep their form")
        self.set(steps["u6-st-teach-feminine-2"], "title", "Singular direct objects ending in a or ya")
        self.set(steps["u6-st-teach-pronoun-2"], "title", "The first-person singular object pronoun")
        self.set(steps["u6-st-teach-direction-2"], "title", "Direction takes the accusative")

        replacements = (
            ("the supplied ", "the "), ("The supplied ", "The "), ("these supplied ", "these "), ("this supplied ", "this "),
            ("In the selected table sense, the plural refers to tables. ", ""),
            (" within the taught scope", ""), (" Use this taught pair for the item.", ""),
            ("The quantity examples here are not a statement of a present-day amount.", ""),
            ("11 through19", "11 through 19"), ("11-through14", "11 through 14"),
            ("kopeks", "kopecks"), ("Kopeks", "Kopecks"),
        )
        for number in range(6, 11):
            unit = self.units[number]
            links = {id: obj["id"] for obj in unit["objectives"]
                     for id in obj.get("instructionStepIds", []) + obj.get("remediationStepIds", [])}
            for session in unit["sessions"]:
                for step in session["steps"]:
                    obj = links.get(step["id"], unit["objectives"][0]["id"])
                    self.patch(step, obj, replacements, ("title", "body", "bookDirection", "companionDirection"))
                    self.patch_claim_markers(step, obj, replacements)
        for item in self.items.values():
            objective = item["objectiveId"]
            if self.objectives[objective]["unitNumber"] not in range(6, 11):
                continue
            changes = replacements
            if item["id"] == "u7-i-objectadj-1":
                changes = (*changes, ("is the masculine singular genitive form", "is used in the accusative with a masculine singular animate noun (the form is the same as the genitive)"))
            self.patch(item, objective, changes, ("prompt", "feedback", "distractorRationales"))
            self.patch_claim_markers(item, objective, changes)
        for example in self.examples.values():
            objective = example["objectiveId"]
            if self.objectives[objective]["unitNumber"] in range(6, 11):
                self.patch(example, objective, replacements, ("note",))

    def mark_middle_unit_rules(self, invariance_rule):
        def ending(unit, text):
            return next(record["itemId"] for record in self.records.values()
                        if record["unitNumber"] == unit and record["shippedText"] == text
                        and record["sourceId"] != "src-content-audit-research")

        by_step = {
            "u7-st-rem-adverb-invariance": {
                invariance_rule: ["prov-u7-adverb-invariance-rem", "prov-ex-u7-adverb-0-ru", "prov-ex-u7-adverb-1-ru"],
            },
            "u7-st-rem-objectadj": {
                "A feminine singular adjective takes -ую or -юю in the accusative.":
                    ["prov-t15b-u7-a33", "prov-t21a-u7-soft-accusative-ending"],
                "With a masculine singular animate noun, the adjective takes the same form as in the genitive.": ["prov-t15b-u7-a31"],
            },
            "u8-st-rem-irregular": {
                "The phrase uses the genitive plural after the number five.": ["prov-ex-u8-irregular-0-ru", "prov-t21a-u8-count-five"],
            },
            "u8-st-rem-plural": {
                "Many masculine and feminine nouns take -ы or -и in the nominative plural.": [ending(8, "ы"), ending(8, "и")],
                "Many neuter nouns and some masculine nouns take -а.": [ending(8, "а"), "prov-ex-or-u8-plural-1"],
            },
            "u10-st-rem-preposition": {
                "Many masculine and neuter nouns end in -а in the genitive singular.": [ending(10, "а")],
                "Feminine nouns ending in -а usually take -ы, with -и after a consonant covered by the spelling rule.":
                    [ending(10, text) for text in ("а", "ы", "и")],
            },
            "u10-st-rem-adjective": {
                "In the genitive singular, masculine and neuter adjectives use -ого or -его.": [ending(10, "ого"), ending(10, "его")],
                "In the genitive singular, feminine adjectives use -ой or -ей.": [ending(10, "ой"), ending(10, "ей")],
                "In the genitive plural, adjectives use -ых or -их.": [ending(10, "ых"), ending(10, "их")],
            },
        }
        for number, gloss in ((28, "These women like me."), (29, "I like these women.")):
            record = self.records[f"prov-t21a-u10-women-{number}"]
            by_step.setdefault("u10-st-rem-animate", {})[f"{record['shippedText']} — {gloss}"] = [record["itemId"]]
        for identity, sources in by_step.items():
            step = self.steps[identity]
            objective = next(obj["id"] for obj in self.objectives.values() if identity in obj.get("remediationStepIds", []))
            unit = self.objectives[objective]["unitNumber"]
            facts = dict(step.get("russianFactSources", {}))
            for sentence, citations in sources.items():
                if sentence not in step["body"]:
                    continue
                for citation in citations:
                    if citation not in self.records:
                        raise ValueError(f"Missing frozen evidence for {identity}: {citation}")
                facts[sentence] = citations
                self.reworded[unit][sentence] = (None, objective)
            self.set(step, "russianFacts", list(facts))
            self.set(step, "russianFactSources", facts)

    def freeze_endings(self, unit, objective, template_id, path, preferred_line, endings):
        lines = path.read_text(encoding="utf-8").splitlines()
        preferred = lines[preferred_line - 1]
        for ending in endings:
            if any(r["unitNumber"] == unit and r["shippedText"] == ending and r["sourceId"] != "src-content-audit-research"
                   for r in self.records.values()):
                continue
            pattern = re.compile(r"(?<![\w])" + ending + r"(?![\w])")
            span = preferred if pattern.search(preferred) else next(line for line in lines if pattern.search(line))
            suffix = "ending-" + digest(ending)[:8]
            revision = path.stem.rsplit("-", 1)[1]
            info = json.loads(path.with_suffix(".revision.json").read_text(encoding="utf-8"))
            url = info.get("url") or info.get("source_url") or info.get("revision_url")
            template = dict(self.records[template_id], sourceRevision=revision)
            if url:
                template["sourceUrl"] = url
            else:
                source_name = {"genitive": "Genitive_case", "accusative": "Accusative_case", "adjectives": "Adjectives"}[path.stem.rsplit("-", 1)[0]]
                template["sourceUrl"] = f"https://en.wikibooks.org/wiki/Russian/Grammar/{source_name}?oldid={revision}"
            self.native_selection(unit, objective, ending, template, span, suffix)

    def regroup_examples(self, prefix, objective, groups):
        for index, identities, title in groups:
            rows = [self.examples[identity] for identity in identities]
            step = self.steps[f"{prefix}{index}"]
            text = " ".join(f"{row['display']} — {row['note'].rstrip('.')}." for row in rows)
            self.copy(step, "body", text, objective)
            self.set(step, "title", title)
            self.set(step, "exampleIds", list(identities))

    def update_manner_evidence(self):
        identity = "cap-u7-bounded-manner-adverb"
        cap = next(cap for cap in self.pack["sourceCapabilities"] if cap["id"] == identity)
        if cap["sourceRecordId"].endswith("-t21a"):
            return
        objective = self.objectives[cap["objectiveId"]]
        applications = []
        steps = [self.steps[id]["body"] for id in objective["instructionStepIds"] + objective["remediationStepIds"]]
        records = {}
        for identity in objective["checkItemIds"]:
            item = self.items[identity]
            ids = item["assessment"]["relationParticipantIds"]
            participants = [self.records[id] for id in ids]
            records.update((record["itemId"], record) for record in participants)
            applications.append({"cue": item["promptLetter"], "answer": item["answer"],
                                 "distractors": [option for option in item["options"] if option != item["answer"]]})
        note = f"{NOTE}. Adjective and adverb functions in the retained frozen lexical examples."
        span = "\n".join([cap["exactSpan"].splitlines()[0], note, *steps,
                          *(record["shippedText"] for record in records.values())])
        ids = {}
        old_hash = cap["sourceHash"]
        for i, (identity, old) in enumerate(records.items()):
            new_id = f"prov-ca-t21a-u7-manner-claim-{i}"
            ids[identity] = new_id
            record = deepcopy(old)
            record.update(itemId=new_id, sourceRecordId=cap["sourceRecordId"] + "-t21a",
                          originalSourceText=span, sourceHash=digest(span))
            record["synthesis"]["applications"] = applications
            self.add_record(record)
        for identity in objective["checkItemIds"]:
            item = self.items[identity]
            assessment = deepcopy(item["assessment"])
            for field_name in ("relationParticipantIds", "answerSourceIds", "distractorSourceIds"):
                assessment[field_name] = [ids.get(value, value) for value in assessment[field_name]]
            self.set(item, "assessment", assessment)
        cap["exactSpan"] = span
        cap["sourceRecordId"] += "-t21a"
        cap["sourceHash"] = digest(span)
        self.updated.add(cap["id"])
        print(f"{NOTE}: {cap['id']} {old_hash} -> {cap['sourceHash']}")

    def patch_claim_markers(self, row, objective, replacements):
        def revise(text):
            for old, new in replacements:
                text = text.replace(old, new)
            return text
        assessment = row.get("assessment")
        if assessment:
            updated = dict(assessment)
            for name in ("whyAnswerDemonstratesObjective", "distractorDifference"):
                if name in assessment:
                    before = assessment[name]
                    after = [revise(text) for text in before] if isinstance(before, list) else revise(before)
                    updated[name] = after
                    for old, new in zip(before if isinstance(before, list) else [before],
                                        after if isinstance(after, list) else [after]):
                        if old != new and new:
                            unit = self.objectives[objective]["unitNumber"]
                            self.reworded[unit][new] = (old, objective)
            self.set(row, "assessment", updated)
        if not row.get("russianFacts"):
            return
        context = "\n".join([row.get("body", ""), row.get("feedback", ""), *row.get("distractorRationales", [])])
        revised = {revise(fact): row.get("russianFactSources", {}).get(fact, []) for fact in row["russianFacts"]}
        present = {fact: source for fact, source in revised.items() if fact and fact in context and source}
        unit = self.objectives[objective]["unitNumber"]
        for previous in row["russianFacts"]:
            fact = revise(previous)
            if fact != previous and fact in present:
                self.reworded[unit][fact] = (previous, objective)
        self.set(row, "russianFacts", list(present))
        self.set(row, "russianFactSources", present)


    def fix_units_11_15(self):
        matching_repairs = self.original_teaching_repairs(11, 15)
        items, steps = self.items, self.steps
        infinitives = {
            "u11-i-type-chital": "чита́ть", "u11-i-type-chitala": "чита́ть",
            "u11-i-type-chitalo": "чита́ть", "u11-i-type-chitali": "чита́ть",
            "u11-i-type-byl": "быть", "u11-i-type-byla": "быть",
            "u11-i-type-prochital": "прочита́ть", "u11-i-type-prochitala": "прочита́ть",
            "u11-i-type-prochitalo": "прочита́ть", "u11-i-type-ulybalas": "улыба́ться",
            "u11-i-type-uchilsya": "учи́ться", "u11-i-type-uchilas": "учи́ться",
        }
        for identity, cue in infinitives.items():
            item = items[identity]
            sources = [r for r in self.records.values()
                       if r["shippedText"] == cue and r["sourceId"] != "src-content-audit-research"]
            if not sources:
                path = ROOT / "catalog/sources/units-11-15/wikibooks/past-tense-4567337.txt"
                span = next(line for line in path.read_text(encoding="utf-8").splitlines() if f"'''{cue}'''" in line)
                template = next(r for r in self.records.values() if r["sourceRevision"] == "4567337" and
                                r["sourceId"] == "src-wikibooks-russian-cc-by-sa")
                sources = [self.native_selection(11, item["objectiveId"], cue, template,
                                                 span, f"dictionary-{digest(cue)[:10]}")]
            if not any(r["unitNumber"] == 11 for r in sources):
                template = next((r for r in sources if r["sourceId"] == "src-openrussian-50e210c4"), sources[0])
                record = dict(template, itemId=f"prov-t21a-u11-dictionary-{digest(cue)[:10]}",
                              unitNumber=11, objectiveId=item["objectiveId"])
                record.pop("audioAssetId", None)
                self.add_record(record)
            if identity in {"u11-i-type-byl", "u11-i-type-byla"}:
                # Present the dictionary form in the instruction so the existing audio targets stay intact.
                prompt = item["prompt"].replace("the shown verb", cue)
                self.copy(item, "prompt", prompt, item["objectiveId"])
                self.set(item, "promptLetter", None)
            else:
                self.copy(item, "promptLetter", cue, item["objectiveId"])

        # Name the target meaning in English where showing the other infinitive would give away a later key.
        for unit in (13, 15):
            for suffix, aspect, meaning in (
                ("govorit", "imperfective", "speak"), ("skazat", "perfective", "say or tell"),
                ("delat", "imperfective", "do or make"), ("sdelat", "perfective", "do or make"),
            ):
                self.use_english_cue(f"u{unit}-i-type-{suffix}", meaning,
                                     f"Type the {aspect} infinitive for the meaning shown.")
        for suffix, number in (("skazhi", "singular"), ("skazhite", "plural or polite")):
            self.use_english_cue(f"u15-i-type-{suffix}", "say or tell",
                                 f"Type the {number} imperative of the verb with this meaning.")
        for suffix, person in (("skazhu", "first-person singular"), ("skazhesh", "second-person singular")):
            self.use_english_cue(f"u12-i-type-{suffix}", "say or tell",
                                 f"Type the {person} future of the perfective verb with this meaning.")

        # This item also occurs in later cumulative review after an earlier present-tense cue for its old key.
        aspect_item = items["u12-i-aspect-1"]
        if aspect_item["answer"] != "сказа́ть":
            answer = aspect_item["promptLetter"]
            former_key = aspect_item["answer"]
            self.set(aspect_item, "prompt", "Which verb is the perfective partner of this verb for speaking?")
            self.set(aspect_item, "answer", answer)
            self.set(aspect_item, "options", [answer, aspect_item["options"][1]])
            self.set(aspect_item, "feedback", f"{former_key} is imperfective, and {answer} is its perfective partner when the meaning is to say or tell.")
            self.reworded[12][aspect_item["feedback"]] = (None, aspect_item["objectiveId"])
            self.set(aspect_item, "assessment", dict(aspect_item["assessment"], testedFeature="PERFECTIVE_PARTNER"))
            distractor = f"{aspect_item['options'][1]} means to do or make."
            self.english_application(aspect_item["id"], former_key, distractor_reason=distractor)
            self.add_frozen_facts(aspect_item, aspect_item["objectiveId"], {
                aspect_item["feedback"]: ["prov-ex-u12-aspect-0-ru", "prov-ex-u12-aspect-1-ru", "prov-t16b-u12-b26"],
                distractor: ["prov-ex-u12-aspect-3-ru", "prov-ex-u12-aspect-3-en"],
            })
        for identity, cue in (
            ("u12-g-future-perf-0", "We will say"),
            ("u12-i-future-perf-2", "I will say"),
            ("u14-i-future-aspect-2", "I will be speaking"),
            ("u13-i-tense-keep-1", "сказа́ть"),
        ):
            self.english_application(identity, cue)
        self.set(items["u13-i-tense-keep-1"], "prompt", "Which sentence contains the reported evening statement?")
        guided = items["u13-g-tense-keep-0"]
        objective = guided["objectiveId"]
        self.set(guided, "prompt", "Which English description explains why the Russian report uses the same tense as the original statement?")
        feedback = "The original nationality statement is in the present, and the report uses the same tense. The reporting verb itself is past."
        rationale = "The other answer describes a change in tense. The nationality statement stays in the present."
        reasons = ["", rationale]
        self.copy(guided, "feedback", feedback, objective)
        self.copy(guided, "distractorRationales", reasons, objective)
        self.set(guided, "assessment", dict(guided["assessment"], whyAnswerDemonstratesObjective=feedback, distractorDifference=reasons))
        self.patch_claim_markers(guided, objective, ())
        self.add_frozen_facts(guided, objective, {
            "The original nationality statement is in the present, and the report uses the same tense.": ["prov-t16c-u13-f22"],
            "The reporting verb itself is past.": ["prov-ex-u13-tense-keep-0-ru"],
            "The other answer describes a change in tense.": ["prov-t16c-u13-f22"],
            "The nationality statement stays in the present.": ["prov-t16c-u13-f22"],
        })

        nationality = items["u13-g-reported-0"]["promptLetter"]
        evening = items["u13-i-report-frame-time"]["promptLetter"]
        for identity, title, text in (
            ("u13-st-teach-tense-keep-1", "The tense of the original words",
             "In Russian reported speech, the verb keeps the tense of the original words."),
            ("u13-st-teach-tense-keep-2", "Reporting a present statement",
             f"‘I am English’ becomes {nationality}, literally ‘He said that he is English’."),
            ("u13-st-teach-tense-keep-3", "Reporting a future statement",
             f"‘I will tell him in the evening’ becomes {evening}, literally ‘She said that she will tell him in the evening’."),
        ):
            obj = "obj-u13-tense-keep"
            self.copy(steps[identity], "body", text, obj)
            self.set(steps[identity], "title", title)

        dative_rule = ROOT / "catalog/sources/units-11-15/wikibooks/dative-case-4289617.txt"
        dative_template = next(r for r in self.records.values() if r["sourceRevision"] == "4289617")
        dative_lines = dative_rule.read_text(encoding="utf-8").splitlines()
        for objective, ending, line, template in (
            ("obj-u12-dative", "у", dative_lines[71], dative_template),
            ("obj-u12-spelling", "ш", dative_lines[93], dative_template),
            ("obj-u15-imperative", "й", None, self.records["prov-t16e-u15-rg1169"]),
            ("obj-u15-imperative", "и", None, self.records["prov-t16e-u15-rg1169"]),
            ("obj-u15-imperative", "те", None, self.records["prov-t16e-u15-pn58"]),
        ):
            unit = self.objectives[objective]["unitNumber"]
            self.native_selection(unit, objective, ending, template, line or template["originalSourceText"],
                                  f"rule-ending-{digest(ending)[:8]}")

        self.render_rule("u12-st-teach-dative-2", "obj-u12-dative",
                         "In the dative singular, many nouns in -а take -е, while many masculine and neuter nouns take -у.",
                         "Dative singular endings")
        self.render_rule("u15-st-teach-imperative-1", "obj-u15-imperative",
                         "In these examples, use -й after a vowel stem and -и after a consonant stem in the singular imperative, and add -те to address several people or one person politely.",
                         "Singular and plural imperative endings")
        for identity, body, title in (
            ("u15-st-teach-imperative-contrast",
             "Use the singular form with one person you address informally. Use the plural form with several people or to address one person politely.",
             "One person, several people, and polite address"),
            ("u15-st-teach-imperative-2", steps["u15-st-teach-imperative-2"]["body"], "A request to buy fruit"),
        ):
            self.copy(steps[identity], "body", body, "obj-u15-imperative")
            self.set(steps[identity], "title", title)

        replacements = (
            ("feminine past form (singular) form", "feminine past form for a singular subject"),
            ("plural past form form", "plural past form"),
            ("the consonant transliterated sh", "the consonant ш"),
            ("Read the explanation and compare the examples. Read the worked examples, then practise before answering independently. A wrong answer returns to this contrast. Practise first, then answer without the explanation in view.", ""),
            ("the supplied ", "the "), ("The supplied ", "The "),
            ("Learn this supplied pair", "Learn this pair"),
            ("She said that she would speak to him", "She said that she would tell him"),
            ("Я бу́ду говори́ть — I will speak.", "Я бу́ду говори́ть — I will be speaking."),
            ("Я скажу́ — I will speak", "Я скажу́ — I will say"),
            ("Мы ска́жем — We will speak", "Мы ска́жем — We will say"),
            ("Ты ска́жешь — You will speak", "Ты ска́жешь — You will say"),
            ("Вы ска́жете — You will speak", "Вы ска́жете — You will say"),
            ("Он ска́жет — He will speak", "Он ска́жет — He will say"),
            ("Они ска́жут — They will speak", "Они ска́жут — They will say"),
        )
        for number in range(11, 16):
            unit = self.units[number]
            links = {identity: obj["id"] for obj in unit["objectives"]
                     for identity in obj.get("instructionStepIds", []) + obj.get("remediationStepIds", [])}
            for session in unit["sessions"]:
                for step in session["steps"]:
                    obj = links.get(step["id"], unit["objectives"][0]["id"])
                    self.patch(step, obj, replacements, ("title", "body", "bookDirection", "companionDirection"))
                    self.patch_claim_markers(step, obj, replacements)
            binder = unit.get("binderTask")
            if binder:
                changes = replacements
                if number == 12:
                    changes = (*changes, ("I will speak", "I will say"), ("We will speak", "We will say"))
                self.patch(binder, binder["objectiveIds"][0], changes, ("prompt", "modelAnswer"))
        for item in items.values():
            objective = item["objectiveId"]
            if self.objectives[objective]["unitNumber"] in range(11, 16):
                self.patch(item, objective, replacements, ("prompt", "feedback", "distractorRationales"))
                self.patch_claim_markers(item, objective, replacements)
        glosses = {"бы́л": "was", "чита́ла": "(she) read", "скажи́": "say! (to one person)", "де́лай": "make! (to one person)",
                   "скажу́": "I will say", "ска́жем": "we will say", "ска́жешь": "you will say"}
        for example in self.examples.values():
            objective = example["objectiveId"]
            if self.objectives[objective]["unitNumber"] not in range(11, 16):
                continue
            if example["display"] in glosses:
                self.copy(example, "note", glosses[example["display"]], objective)
            self.patch(example, objective, replacements, ("note",))
        for suffix, number in (("sdelai", "singular"), ("sdelaite", "plural or polite")):
            self.use_english_cue(f"u15-i-type-{suffix}", "do or make",
                                 f"Type the {number} imperative of the perfective verb for this meaning.")
        imperative = self.objectives["obj-u15-imperative"]
        checks = imperative["checkItemIds"]
        first, second = "u15-i-imperative-1", "u15-i-imperative-2"
        if checks.index(first) < checks.index(second):
            corrected = list(checks)
            corrected[checks.index(first)], corrected[checks.index(second)] = second, first
            self.set(imperative, "checkItemIds", corrected)
        self.restore_matching_repairs(matching_repairs)
        self.mark_upper_unit_rules(nationality, evening)
        for number in range(11, 16):
            self.reorder_checks(number)

    def add_frozen_facts(self, row, objective, additions):
        facts = dict(row.get("russianFactSources", {}))
        facts.update(additions)
        self.set(row, "russianFacts", list(facts))
        self.set(row, "russianFactSources", facts)
        unit = self.objectives[objective]["unitNumber"]
        for sentence in additions:
            self.reworded[unit][sentence] = (None, objective)

    def mark_upper_unit_rules(self, nationality, evening):
        dative_evidence = f"prov-t21a-u12-rule-ending-{digest('у')[:8]}"
        self.add_frozen_facts(self.steps["u12-st-rem-dative"], "obj-u12-dative", {
            "In the dative singular, many nouns in -а take -е, while many masculine and neuter nouns take -у.": [dative_evidence],
        })
        self.add_frozen_facts(self.steps["u13-st-rem-tense-keep"], "obj-u13-tense-keep", {
            "In Russian reported speech, the verb keeps the tense of the original words.":
                ["prov-t16c-u13-f22", "prov-t16c-u13-f29", "prov-t16c-u13-f30"],
            f"‘I am English’ becomes {nationality}, literally ‘He said that he is English’.":
                ["prov-ex-u13-tense-keep-0-ru", "prov-ex-u13-tense-keep-0-en"],
            f"‘I will tell him in the evening’ becomes {evening}, literally ‘She said that she will tell him in the evening’.":
                ["prov-ex-u13-tense-keep-1-ru", "prov-ex-u13-tense-keep-2-ru"],
        })
        self.add_frozen_facts(self.steps["u15-st-rem-imperative"], "obj-u15-imperative", {
            "In these examples, use -й after a vowel stem and -и after a consonant stem in the singular imperative, and add -те to address several people or one person politely.":
                ["prov-t16e-u15-rg1169", "prov-t16e-u15-pn58"],
            "Use the singular form with one person you address informally.": ["prov-t16e-u15-rg1169"],
            "Use the plural form with several people or to address one person politely.": ["prov-t16e-u15-rg1169", "prov-t16e-u15-pn58"],
        })


    def retire_superseded_english(self):
        """D78a removes coverage for wording the revision no longer shows."""
        retired_ids = """
            prov-ca-3-346
            prov-ca-repair-7-10636
            prov-ca-repair-7-10638
            prov-ca-repair-7-10639
            prov-ca-repair-7-10640
            prov-ca-repair-7-10641
            prov-ca-repair-7-10642
            prov-ca-repair-7-10645
            prov-ca-repair-7-10646
            prov-ca-repair-7-10648
            prov-ca-repair-7-10649
            prov-ca-repair-7-10650
            prov-ca-repair-7-10651
            prov-ca-repair-7-10652
            prov-ca-repair-7-10655
            prov-ca-repair-7-10657
            prov-ca-repair-7-10658
            prov-ca-repair-7-10659
            prov-ca-repair-7-10660
            prov-ca-repair-7-10661
            prov-ca-repair-7-10662
            prov-ca-repair-7-10663
            prov-ca-repair-7-11043
            prov-ca-repair-7-11045
            prov-ca-repair-7-11047
            prov-ca-repair-7-11048
            prov-ca-repair-7-11049
            prov-ca-repair-7-11052
            prov-ca-repair-7-11054
            prov-ca-repair-7-11055
            prov-ca-repair-7-11056
            prov-ca-repair-7-11057
            prov-ca-repair-7-11058
            prov-ca-repair-7-11060
            prov-ca-repair-7-11061
            prov-ca-repair-7-11062
            prov-ca-repair-7-11063
            prov-ca-repair-7-11074
            prov-ca-repair-7-11075
            prov-ca-repair-7-11076
            prov-ca-repair-7-11077
            prov-ca-repair-7-11078
            prov-ca-repair-7-11079
            prov-ca-declension-u7-i-default-1-1
            prov-ca-declension-u7-i-default-4-1
            prov-ca-declension-u7-i-demonstrative-3-1
            prov-ca-declension-u7-i-place-2-1
            prov-ca-declension-u7-i-objectadj-1-1
            prov-ca-declension-u8-i-plural-6-1
            prov-ca-declension-u8-i-spelling-3-1
            prov-ca-declension-u10-i-preposition-4-1
            prov-ca-declension-u10-i-adjective-3-1
            prov-ca-u6-worked-teach-4-body
            prov-ca-u12-worked-u12-i-aspect-1-prompt
            prov-ca-u12-worked-u12-i-aspect-1-feedback
            prov-ca-u12-worked-u12-i-aspect-1-distractor
            prov-ca-u5-behavior-teach-4-body
            prov-ca-u9-rule-u9-g-quantity-0-feedback
            prov-ca-u9-rule-u9-i-quantity-1-feedback
            prov-ca-u9-rule-u9-i-quantity-2-feedback
            prov-ca-u9-rule-u9-i-quantity-3-feedback
            prov-ca-u9-rule-u9-i-quantity-4-feedback
            prov-ca-u9-rule-u9-i-quantity-5-feedback
            prov-ca-u9-rule-u9-i-quantity-6-feedback
            prov-ca-u9-rule-u9-i-quantity-7-feedback
            prov-ca-u9-rule-u9-i-quantity-8-feedback
            prov-ca-u9-rule-u9-i-quantity-9-feedback
            prov-ca-u9-rule-u9-g-pattern-0-feedback
            prov-ca-u9-rule-u9-i-pattern-1-feedback
            prov-ca-u9-rule-u9-i-pattern-2-feedback
            prov-ca-u9-rule-u9-i-pattern-3-feedback
            prov-ca-u9-rule-u9-st-teach-quantity-5-body
            prov-ca-u9-rule-u9-st-teach-quantity-6-body
            prov-ca-u9-rule-u9-st-teach-quantity-8-title
            prov-ca-u9-rule-u9-st-teach-quantity-10-body
            prov-ca-u9-rule-u9-st-teach-pattern-2-body
            prov-ca-u12-feedback-u12-i-prep-plural-1-distractor-1
            prov-ca-u12-feedback-u12-i-prep-plural-2-distractor-1
            prov-ca-u13-feedback-u13-g-tense-keep-0
            prov-ca-u13-feedback-u13-g-tense-keep-0-distractor-1
            prov-ca-u14-feedback-u14-g-future-aspect-0-distractor-1
            prov-ca-u14-feedback-u14-i-future-aspect-1-distractor-1
            prov-ca-u15-feedback-u15-g-aspect-consolidate-0-distractor-1
            prov-ca-u15-feedback-u15-i-aspect-consolidate-1-distractor-1
            prov-ca-u8-agreement-transfer-teach-1-title
            prov-ca-u9-agreement-transfer-item-rationale
            prov-ca-u9-agreement-transfer-teach-2-body
            prov-ca-u9-agreement-transfer-teach-5-body
            prov-ca-u9-agreement-transfer-guided-body
            prov-ca-u9-agreement-transfer-check-body
            prov-ca-u8-plural-instruction-1-title
            prov-ca-u8-plural-instruction-7-title
            prov-ca-u8-plural-instruction-u8-st-guided-plural-1-body
            prov-ca-u8-plural-instruction-u8-st-check-plural-body
            prov-ca-u6-animacy-transfer-item-prompt
            prov-ca-u6-animacy-transfer-item-rationale
            prov-ca-u6-animacy-transfer-guided-body
            prov-ca-u6-animacy-transfer-check-body
            prov-ca-u4-role-u4-i-nom-role-train-prompt
            prov-ca-u5-behavior-rem-body-t14n2-voice-v1
            prov-ca-u3-gender-u3-st-rem-gender-t14b-a226-v1-t14n2-voice-v1
            prov-ca-t15b-u7-st-teach-endings-1-1
            prov-ca-t15b-u7-st-teach-adverb-invariance-1-1
            prov-ca-t15b-u7-g-adverb-invariance-0-1
            prov-ca-t15b-u7-g-adverb-invariance-0-2
            prov-ca-t15b-u7-i-adverb-invariance-1-1
            prov-ca-t15b-u7-i-adverb-invariance-2-1
            prov-ca-t15b-u7-st-rem-endings-4
            prov-ca-t15b-u7-st-rem-adverb-invariance-2
            prov-ca-t15b-u7-st-rem-adverb-invariance-3
            prov-ca-t15c-u8-st-teach-plural-1-1
            prov-ca-t15c-u8-st-teach-plural-4-1
            prov-ca-t15c-u8-st-teach-plural-5-1
            prov-ca-t15c-u8-st-teach-plural-6-1
            prov-ca-t15c-u8-st-teach-irregular-1-1
            prov-ca-t15c-u8-st-rem-plural-3
            prov-ca-t15c-u8-st-rem-plural-10
            prov-ca-t15c-u8-st-rem-plural-14
            prov-ca-t15c-u8-st-rem-plural-17
            prov-ca-t15c-u8-st-rem-irregular-2
            prov-ca-t15d-u9-st-teach-quantity-8-1
            prov-ca-t15d-u9-i-odindva-4-1
            prov-ca-t15d-u9-st-rem-odindva-7
            prov-ca-t15d-u9-st-rem-odindva-14
            prov-ca-t15d-u9-st-rem-quantity-21
            prov-ca-t15d-u9-st-rem-quantity-27
            prov-ca-t15d-u9-st-rem-quantity-37
            prov-ca-t15d-u9-st-rem-quantity-38
            prov-ca-t15d-u9-st-rem-pattern-4
            prov-ca-t15d-u9-i-odindva-4-2
            prov-ca-t15d-u9-g-quantity-0-1
            prov-ca-t15d-u9-i-quantity-1-1
            prov-ca-t15d-u9-i-quantity-2-1
            prov-ca-t15d-u9-i-quantity-3-1
            prov-ca-t15d-u9-i-quantity-4-1
            prov-ca-t15d-u9-i-quantity-5-1
            prov-ca-t15d-u9-i-quantity-6-1
            prov-ca-t15d-u9-i-quantity-7-1
            prov-ca-t15d-u9-i-quantity-8-1
            prov-ca-t15d-u9-i-quantity-9-1
            prov-ca-t15d-u9-i-pattern-1-1
            prov-ca-t15e-u10-st-rem-preposition-1
            prov-ca-t15e-u10-st-rem-adjective-1
            prov-ca-t15e-u10-st-teach-animate-1-1
            prov-ca-t15e-u10-st-rem-preposition-19
            prov-ca-t15e-u10-st-rem-animate-4
            prov-ca-t15e-u10-st-rem-animate-6
            prov-ca-t15e-u10-st-rem-animate-7
            prov-ca-t15e-u10-st-rem-animate-9
            prov-ca-t15f-u10-st-teach-animate-2-body
            prov-ca-t15f-u6-st-rem-animacy-body-fact0
            prov-ca-t15f-u6-st-teach-animacy-1-body
            prov-ca-t15f-u7-st-rem-objectadj-body
            prov-ca-t15f-u7-st-teach-endings-1-body
            prov-ca-t15f-u9-st-teach-quantity-9-body
            prov-ca-t15g-u10-st-rem-animate-body
            prov-ca-t15g-u10-st-rem-pronoun-body
            prov-ca-t15g-u10-st-teach-animate-4-body
            prov-ca-t15g-u10-st-teach-pronoun-3-body
            prov-ca-t15g-u10-st-teach-pronoun-4-body
            prov-ca-t15g-u10-st-teach-pronoun-5-body
            prov-ca-t15g-u10-st-teach-pronoun-8-body
            prov-ca-t15g-u10-st-teach-pronoun-9-body
            prov-ca-t15g-u6-i-animacy-3-feedback
            prov-ca-t15g-u6-st-rem-possessive-body
            prov-ca-t15g-u6-st-teach-animacy-2-body
            prov-ca-t15g-u6-st-teach-animacy-4-body
            prov-ca-t15g-u6-st-teach-animacy-5-body
            prov-ca-t15g-u6-st-teach-animacy-6-body
            prov-ca-t15g-u7-i-manner-1-difference2
            prov-ca-t15g-u7-st-rem-adverb-invariance-body
            prov-ca-t15g-u7-st-teach-adverb-invariance-english-body
            prov-ca-t15g-u8-st-rem-irregular-body
            prov-ca-t15g-u8-st-teach-irregular-3-body
            prov-ca-t15g-u8-st-teach-irregular-4-body
            prov-ca-t15g-u8-st-teach-irregular-5-body
            prov-ca-t15g-u8-st-teach-irregular-6-body
            prov-ca-t15g-u9-st-rem-pattern-body
            prov-ca-t15g-u9-st-rem-quantity-body
            prov-ca-t15g-u9-st-teach-quantity-3-body
            prov-ca-t15i-u10-st-rem-preposition-body
            prov-ca-t15i-u7-st-teach-place-3-body
            prov-ca-t15i-u7-st-teach-place-4-body
            prov-ca-t15i-u7-st-teach-place-5-body
            prov-ca-t16b-binder-u12-future-modelAnswer
            prov-ca-t16b-u12-g-spelling-0-feedback
            prov-ca-t16b-u12-g-spelling-0-feedback-fact1
            prov-ca-t16b-u12-i-prep-plural-1-feedback-fact1
            prov-ca-t16n2-u2-st-orient-body
            prov-ca-t16n2-u4-st-rem-present-body
            prov-ca-t16n2-u6-st-teach-animacy-3-body
            prov-ca-t16n2-u6-st-rem-animacy-body
            prov-ca-t16n2-u7-st-rem-endings-body
            prov-ca-t16n2-u8-st-rem-plural-body
            prov-ca-t16n2-u9-st-rem-odindva-body
            prov-ca-t16n2-u8-i-agreement-3-rationale-1
            prov-ca-t16n2-u10-i-preposition-4-rationale-1
            prov-ca-t16n2-u10-i-preposition-4-rationale-2
            prov-ca-t16n2-u12-i-prep-plural-1-feedback
            prov-ca-t16n2-u4-i-nom-role-train-feedback
            prov-ca-t16c-u13-g-tense-keep-0-prompt
            prov-ca-t16c-u13-i-tense-keep-1-feedback
            prov-ca-t16c-u13-i-tense-keep-1-prompt
            prov-ca-t16c-u13-i-type-delat-prompt
            prov-ca-t16c-u13-i-type-sdelat-prompt
            prov-ca-t16c-u13-st-rem-infinitive-body
            prov-ca-t16c-u13-st-rem-past-aspect-body
            prov-ca-t16c-u13-st-rem-reported-body
            prov-ca-t16c-u13-st-rem-tense-keep-body
            prov-ca-t16c-u13-st-teach-infinitive-1-body
            prov-ca-t16c-u13-st-teach-infinitive-3-body
            prov-ca-t16c-u13-st-teach-past-aspect-1-body
            prov-ca-t16c-u13-st-teach-past-aspect-3-body
            prov-ca-t16c-u13-st-teach-past-aspect-4-body
            prov-ca-t16c-u13-st-teach-reported-1-body
            prov-ca-t16c-u13-st-teach-reported-2-body
            prov-ca-t16c-u13-st-teach-tense-keep-1-body
            prov-ca-t16c-u13-st-teach-tense-keep-2-body
            prov-ca-t16c-u13-st-teach-tense-keep-3-body
            prov-ca-t16c-u13-g-tense-keep-0-feedback-fact0
            prov-ca-t16c-u13-g-tense-keep-0-feedback-fact1
            prov-ca-t16c-u13-g-tense-keep-0-feedback-fact2
            prov-ca-t16c-u13-g-tense-keep-0-feedback-fact3
            prov-ca-t16c-u13-st-rem-infinitive-body-fact0
            prov-ca-t16c-u13-st-rem-infinitive-body-fact2
            prov-ca-t16c-u13-st-rem-past-aspect-body-fact0
            prov-ca-t16c-u13-st-rem-past-aspect-body-fact7
            prov-ca-t16c-u13-st-rem-past-aspect-body-fact9
            prov-ca-t16c-u13-st-rem-reported-body-fact2
            prov-ca-t16c-u13-st-rem-reported-body-fact6
            prov-ca-t16c-u13-st-rem-tense-keep-body-fact0
            prov-ca-t16c-u13-st-rem-tense-keep-body-fact1
            prov-ca-t16c-u13-st-rem-tense-keep-body-fact2
            prov-ca-t16c-u13-st-rem-tense-keep-body-fact3
            prov-ca-t16c-u13-st-rem-tense-keep-body-fact4
            prov-ca-t16c-u13-st-rem-tense-keep-body-fact5
            prov-ca-t16c-u13-st-rem-tense-keep-body-fact6
            prov-ca-t16c-u13-st-rem-tense-keep-body-fact7
            prov-ca-t16c-u13-st-rem-tense-keep-body-fact8
            prov-ca-t16c-u13-st-rem-tense-keep-body-fact9
            prov-ca-t16d-u14-i-future-aspect-1-feedback
            prov-ca-t16d-u14-i-future-aspect-2-feedback
            prov-ca-t16d-u14-i-impersonal-2-difference1
            prov-ca-t16d-u14-i-impersonal-2-feedback
            prov-ca-t16d-u14-st-rem-future-aspect-body
            prov-ca-t16d-u14-st-rem-impersonal-body
            prov-ca-t16d-u14-st-teach-future-aspect-1-body
            prov-ca-t16d-u14-st-teach-future-person-3-body
            prov-ca-t16d-u14-st-teach-future-person-4-body
            prov-ca-t16d-u14-st-teach-impersonal-1-body
            prov-ca-t16d-u14-i-future-aspect-1-feedback-fact1
            prov-ca-t16d-u14-i-future-aspect-2-feedback-fact2
            prov-ca-t16d-u14-i-impersonal-2-feedback-fact1
            prov-ca-t16d-u14-st-rem-future-aspect-body-fact0
            prov-ca-t16d-u14-st-rem-future-person-body-fact9
            prov-ca-t16d-u14-st-rem-future-person-body-fact10
            prov-ca-t16d-u14-st-rem-future-person-body-fact11
            prov-ca-t16d-u14-st-rem-future-person-body-fact12
            prov-ca-t16d-u14-st-rem-future-person-body-fact13
            prov-ca-t16d-u14-st-rem-future-person-body-fact14
            prov-ca-t16e-u15-i-aspect-consolidate-2-feedback
            prov-ca-t16e-u15-i-type-delat-prompt
            prov-ca-t16e-u15-i-type-sdelat-prompt
            prov-ca-t16e-u15-st-rem-aspect-consolidate-body
            prov-ca-t16e-u15-st-rem-imperative-body
            prov-ca-t16e-u15-st-teach-aspect-consolidate-1-body
            prov-ca-t16e-u15-st-teach-aspect-consolidate-2-body
            prov-ca-t16e-u15-st-teach-imperative-1-body
            prov-ca-t16e-u15-st-teach-imperative-contrast-body
            prov-ca-t16e-u15-st-teach-say-request-1-body
            prov-ca-t16e-u15-i-aspect-consolidate-2-feedback-fact2
            prov-ca-t16e-u15-st-rem-aspect-consolidate-body-fact0
            prov-ca-t16e-u15-st-rem-aspect-consolidate-body-fact1
            prov-ca-t16e-u15-st-rem-imperative-body-fact7
            prov-ca-t16e-u15-st-rem-imperative-body-fact8
            prov-ca-t16e-u15-st-rem-imperative-body-fact9
            prov-ca-t16f-u12-st-rem-dative-body
            prov-ca-t16f-u12-st-rem-future-perf-body
            prov-ca-t16f-u12-st-rem-future-perf-body-fact0
            prov-ca-t16f-u12-st-rem-future-perf-body-fact1
            prov-ca-t16f-u12-st-teach-future-perf-1-body
            prov-ca-t16f-u14-st-rem-future-person-body
            prov-ca-t16f-u14-st-teach-future-person-3-body
            prov-ca-t16f-u14-st-teach-future-person-4-body
            prov-ca-t16f-u15-st-rem-say-request-body
            prov-ca-t16f-u15-st-teach-say-request-1-body
            prov-ca-af2-u3-7e4fe2597955069e0dde39
            prov-ca-af2-u3-75b3cb4555c5f41f3a33db
            prov-ca-af2-u3-50dd5772139df86a9bc434
            prov-ca-af2-u3-6a1923c67d68aa409827d6
            prov-ca-af2-u5-72618f2ba951f267cbb2f1
        """.split()
        for identity in retired_ids:
            self.retire_record(identity)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.parse_args()
    old = ASSET.read_text(encoding="utf-8")
    packet = Packet(loads(old))
    packet.fix_literacy()
    packet.fix_case_role()
    packet.fix_prepositional()
    packet.fix_english_1_5()
    packet.fix_units_6_10()
    packet.fix_units_11_15()
    packet.cover_wording()
    packet.retire_superseded_english()
    new = dumps(packet.pack)
    if new == old:
        print("No changes.")
        return
    ASSET.write_text(new, encoding="utf-8", newline="\n")  # DELTA-17: LF on every platform
    for identity in sorted(packet.updated):
        print(f"Updated {identity}")
    for identity in sorted(packet.retired):
        print(f"OWNER_ACCEPTED retirement {identity}")


if __name__ == "__main__":
    main()
