#!/usr/bin/env python3
"""Apply the T21-FIX-B findings (Units 16-30) to the offline curriculum.

The transform is deterministic: it reads only the checked-in pack, uses no clock, random source or set ordering, and
every collection it builds is sorted or follows pack order.
"""
import argparse
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parent))
import json
import re
from copy import deepcopy  # noqa: E402

from apply_t21_fix_a import ASSET, Packet, digest, key_digest, normalized  # noqa: E402
from curriculum_storage import dumps, loads  # noqa: E402

FIRST, LAST = 16, 30
CHECKS = ASSET.parents[5] / "catalog" / "content-checks.json"
CITATIONS = ASSET.parents[5] / "app" / "src" / "test" / "resources" / "typed-key-citations.tsv"
TYPED_ITEM_KINDS = {"TYPED_FORM", "TYPED_TRANSFORMATION", "TYPED_TRANSLATION", "TYPED_DICTATION"}
CYRILLIC = re.compile("[\u0400-\u04ff]")
# T21-25 (a): the English prompts of typed checks whose Russian cue repeated another check's key and is dropped.
CUELESS_PROMPTS = {
    "u20-g-type-nosit": "Practice: type the multidirectional verb of motion that means to carry.",
    "u20-g-type-vodit": "Practice: type the multidirectional verb of motion that means to lead.",
    "u20-i-type-nesti": "Type the unidirectional verb of motion that means to carry.",
    "u20-i-type-vesti": "Type the unidirectional verb of motion that means to lead.",
    "u20-i-type-shel": "Type the masculine past form of the unidirectional verb that means to go on foot.",
    "u20-i-type-idem": "Type the we form of the unidirectional verb that means to go on foot.",
    "u21-i-type-svoy": "Type the masculine singular form of the reflexive possessive.",
    "u21-i-type-svoya": "Type the feminine singular form of the reflexive possessive.",
    "u21-i-type-svoyo": "Type the neuter singular form of the reflexive possessive.",
    "u21-i-type-esli": "Type the conjunction that means if.",
    "u21-i-type-chtoby": "Type the conjunction that means so that.",
    "u21-i-type-potomu-chto": "Type the conjunction that means because.",
    "u21-i-type-khotya": "Type the conjunction that means although.",
}
GENITIVE_SINGULAR = ("кни́ги here is genitive singular, used for the indefinite \u2018not a single book\u2019 reading;"
                     " кни́гу (accusative) refers to a specific book.")


def learner_strings(pack):
    """Every string the pack holds outside its provenance records, in pack order."""
    out = []

    def walk(value):
        if isinstance(value, str):
            out.append(value)
        elif isinstance(value, list):
            for entry in value:
                walk(entry)
        elif isinstance(value, dict):
            for key, entry in value.items():
                walk(key)
                walk(entry)

    for name, value in pack.items():
        if name != "provenanceRecords":
            walk(value)
    return "\n".join(out)


class PacketB(Packet):
    def unit_item_ids(self, unit_number):
        seen = []
        for session in self.units[unit_number]["sessions"]:
            for step in session["steps"]:
                for identity in step.get("itemIds", []):
                    if identity not in seen:
                        seen.append(identity)
        return seen

    def item_keys(self, identity):
        item = self.items[identity]
        key = item.get("typedAnswerKey")
        texts = key["acceptedAnswers"] if key else [item["answer"]]
        return {normalized(text) for text in texts if text}

    def drop_decorative_typed_cues(self, unit_number):
        """T21-25 (a): a typed item's Russian cue that is another item's accepted answer is decorative; drop it."""
        ids = self.unit_item_ids(unit_number)
        keys = {identity: self.item_keys(identity) for identity in ids}
        for identity in ids:
            item = self.items[identity]
            cue = item.get("promptLetter")
            if not item.get("typedAnswerKey") or not cue or item.get("promptLetterRole", "CUE") != "CUE":
                continue
            if any(normalized(cue) in keys[other] for other in ids if other != identity):
                item.pop("promptLetter")
                self.updated.add(identity)
                prompt = CUELESS_PROMPTS.get(identity)
                if prompt is None and not CYRILLIC.search(cue):
                    prompt = item["prompt"].replace("for this meaning.", f"for {cue}.").replace(
                        "Type the Russian form described.", f"Type the Russian for {cue}.")
                if prompt is not None and prompt != item["prompt"]:
                    self.copy(item, "prompt", prompt, item["objectiveId"])
                if re.search(r"\bshown\b|this meaning|described", item["prompt"]):
                    raise SystemExit(f"{identity}: the prompt still points at the dropped cue")


    def displays(self, identity):
        item = self.items[identity]
        cue = item.get("promptLetter") if item.get("promptLetterRole", "CUE") == "CUE" else None
        prompts = {normalized(text) for text in (item["prompt"], cue) if text}
        feedback = {normalized(text) for text in item["options"] + [item["feedback"]] + item.get("distractorRationales", []) if text}
        return prompts, feedback

    def sequence_discloses(self, ids):
        """True when an item's key was displayed earlier in the sequence (the T21 rule (1), as the diagnostic reads it)."""
        prompts_seen, feedback_seen = set(), set()
        for identity in ids:
            keys = self.item_keys(identity)
            if keys & prompts_seen or (self.items[identity].get("typedAnswerKey") and keys & feedback_seen):
                return True
            prompts, feedback = self.displays(identity)
            prompts_seen |= prompts
            feedback_seen |= feedback
        return False

    def reorder_check_steps(self, unit_number):
        """Order whole check steps so no key is shown before its own check; a step is split only when that fails."""
        for session in self.units[unit_number]["sessions"]:
            checks = [step for step in session["steps"] if step["kind"] == "CHECK"]
            if len(checks) < 2:
                continue
            ids = [identity for step in checks for identity in step["itemIds"]]
            if not self.sequence_discloses(ids):
                continue
            for step in checks:
                inner = self.topological(step["itemIds"])
                if inner is not None and inner != step["itemIds"]:
                    self.set(step, "itemIds", inner)
            remaining, ordered = list(checks), []
            while remaining:  # a step goes next only when no step still waiting must come before it
                placed = next((step for step in remaining
                               if not self.sequence_discloses([i for s in ordered + [step] for i in s["itemIds"]])
                               and not any(other is not step and self.sequence_discloses(step["itemIds"] + other["itemIds"])
                                           and not self.sequence_discloses(other["itemIds"] + step["itemIds"])
                                           for other in remaining)), None)
                if placed is None:
                    break
                ordered.append(placed)
                remaining.remove(placed)
            if remaining or self.sequence_discloses([i for s in ordered for i in s["itemIds"]]):
                self.reorder_checks(unit_number)
                return
            slots = iter(ordered)
            self.set(session, "steps", [next(slots) if step["kind"] == "CHECK" else step for step in session["steps"]])

    def topological(self, ids):
        """A stable order of ids in which no key is displayed before its own item, or None when there is a cycle."""
        keys = {identity: self.item_keys(identity) for identity in ids}
        shown = {identity: self.displays(identity) for identity in ids}
        blocked = {identity: set() for identity in ids}
        for following in ids:
            for earlier, (prompts, feedback) in shown.items():
                if following != earlier:
                    visible = prompts | feedback if self.items[following].get("typedAnswerKey") else prompts
                    if keys[following] & visible:
                        blocked[earlier].add(following)
        ordered = []
        while blocked:
            ready = [identity for identity in ids if identity in blocked and not blocked[identity]]
            if not ready:
                return None
            ordered.append(ready[0])
            del blocked[ready[0]]
            for needs in blocked.values():
                needs.discard(ordered[-1])
        return ordered

    def separate_unit30_typed_checks(self):
        """T21-46: the typed items belong only to u30-st-check-typed, which runs first."""
        letters = self.steps["u30-st-check-letter-names"]
        typed = self.steps["u30-st-check-typed"]
        self.set(letters, "itemIds", [identity for identity in letters["itemIds"] if identity not in typed["itemIds"]])
        session = next(s for s in self.units[30]["sessions"] if typed in s["steps"])
        checks = [step for step in session["steps"] if step["kind"] == "CHECK"]
        ordered = iter([typed] + [step for step in checks if step is not typed])
        self.set(session, "steps", [next(ordered) if step["kind"] == "CHECK" else step for step in session["steps"]])

    def order_single_step(self, unit_number):
        """Order the items inside a session whose checks sit in one step so no key is shown before its own check."""
        for session in self.units[unit_number]["sessions"]:
            checks = [step for step in session["steps"] if step["kind"] == "CHECK"]
            if len(checks) != 1:
                continue
            ids = list(checks[0]["itemIds"])
            keys = {identity: self.item_keys(identity) for identity in ids}
            shown = {}
            for identity in ids:
                item = self.items[identity]
                cue = item.get("promptLetter") if item.get("promptLetterRole", "CUE") == "CUE" else None
                prompts = {normalized(text) for text in (item["prompt"], cue) if text}
                feedback = {normalized(text) for text in item["options"] + [item["feedback"]] + item.get("distractorRationales", []) if text}
                shown[identity] = (prompts, feedback)
            blocked = {identity: set() for identity in ids}
            for following in ids:
                for earlier, (prompts, feedback) in shown.items():
                    if following != earlier:
                        visible = prompts | feedback if self.items[following].get("typedAnswerKey") else prompts
                        if keys[following] & visible:
                            blocked[earlier].add(following)
            ordered = []
            while blocked:
                ready = [identity for identity in ids if identity in blocked and not blocked[identity]]
                if not ready:
                    raise ValueError(f"Disclosure cycle in {session['id']}: {blocked}")
                ordered.append(ready[0])
                del blocked[ready[0]]
                for needs in blocked.values():
                    needs.discard(ordered[-1])
            if ordered != ids:
                self.set(checks[0], "itemIds", ordered)
                for objective in self.units[unit_number]["objectives"]:
                    if objective["checkItemIds"] == ids:
                        self.set(objective, "checkItemIds", list(ordered))
                for check in self.pack["contentChecks"]:  # D56f: the content-check pin follows the reordered checks
                    for pin in check["objectives"]:
                        if pin.get("checkItemIds") == ids:
                            self.set(pin, "checkItemIds", list(ordered))


    def rule_cue_guided(self, identity, cue, prompt, options, feedback, rationales, response_kind, sources, feature=None):
        """T21-33: practise the taught pair in the other direction; the English cue is a rule label and the options are Russian."""
        item = self.items[identity]
        objective = item["objectiveId"]
        unit = self.objectives[objective]["unitNumber"]
        answer = options[0]
        old_facts = list(item.get("russianFacts", []))
        self.set(item, "prompt", prompt)
        self.set(item, "options", list(options))
        self.set(item, "answer", answer)
        self.set(item, "feedback", feedback)
        self.set(item, "distractorRationales", [""] + list(rationales))
        a = item["assessment"]
        self.set(item, "assessment", dict(a, cueLanguage="rule", responseKind=response_kind, contrastMembers=list(options),
                                          distractorDifference=[""] + list(rationales), whyAnswerDemonstratesObjective=feedback,
                                          **({"testedFeature": feature} if feature else {})))
        self.english_application(identity, cue)
        sentences = [feedback, *rationales]
        item["russianFacts"] = sentences
        item["russianFactSources"] = {sentence: list(sources) for sentence in sentences}
        for sentence in sentences:
            self.reworded[unit][sentence] = (old_facts[0] if old_facts else None, objective)

    def existing_sources(self, identity):
        item = self.items[identity]
        return list(next(iter(item["russianFactSources"].values())))

    def swap_english(self, identity, mapping):
        """Rewrite English wording in one item, never a key; Russian text is never touched."""
        item = self.items[identity]

        def walk(value):
            if isinstance(value, str):
                for old, new in mapping.items():
                    value = value.replace(old, new)
                return value
            if isinstance(value, list):
                return [walk(entry) for entry in value]
            if isinstance(value, dict):
                return {walk(key): walk(entry) for key, entry in value.items()}
            return value

        for name in ("prompt", "options", "answer", "feedback", "distractorRationales", "assessment", "russianFacts", "russianFactSources"):
            if name in item:
                self.set(item, name, walk(item[name]))
        unit = self.objectives[item["objectiveId"]]["unitNumber"]
        for sentence in item.get("russianFacts", []):
            self.reworded[unit][sentence] = (None, item["objectiveId"])
        cue = item["promptLetter"]
        item["promptLetter"] = None
        self.english_application(identity, cue)

    def fix_duplicated_guided_items(self):
        sixties, nineties = "В шестидесятых годах", "В девяностых годах"
        self.rule_cue_guided(
            "u23-g-ranges-0", "in the 1960s", "Which Russian expression gives the decade in the shown meaning?",
            [sixties, nineties], f"{sixties} is the Russian expression for in the 1960s.",
            [f"{nineties} is the Russian expression for in the 1990s, not in the 1960s."], "RUSSIAN_PHRASE",
            self.existing_sources("u23-g-ranges-0"))
        # The two taught sentences differ in response shape (a clause and a phrase), so the guided item contrasts the frozen
        # phrase во время войны with the trip sentence; both are phrase-shaped and both are shipped verbatim.
        war, trip = "во время войны", "Во время поездки я познакомился с новыми друзьями."
        self.rule_cue_guided(
            "u23-g-during-event-0", "during the war", "Which Russian option gives the shown meaning?",
            [war, trip], f"{war} is the Russian expression for during the war.",
            [f"{trip} — During the trip I met new friends."],
            "RUSSIAN_PHRASE", self.existing_sources("u23-g-during-event-0"))
        lesson, day = "В течение урока ученики работали над проектом", "В течение дня погода менялась несколько раз"
        self.rule_cue_guided(
            "u23-g-duration-0", "Throughout the lesson, the students worked on the project.",
            "Which Russian sentence gives the shown meaning?", [f"{lesson}.", f"{day}."],
            f"{lesson}. — Throughout the lesson, the students worked on the project.",
            [f"{day}. — During the course of the day, the weather changed several times."],
            "RUSSIAN_PHRASE", self.existing_sources("u23-g-duration-0"))
        # T21-34 (D96b): кни́ги is genitive singular, the indefinite reading; кни́гу names a specific book.
        mapping = {"I don't see any books": "I don't see a book (any book)", "I don't see the book": "I don't see the book (a specific book)"}
        self.swap_english("u24-i-alternation-genitive", mapping)
        self.alternation_accusative_check()
        self.rule_cue_guided(
            "u24-g-alternation-0", "I don't see a book (any book)", "Which Russian sentence gives the shown meaning?",
            ["Я не ви́жу кни́ги", "Я не ви́жу кни́гу"], "Я не ви́жу кни́ги is the Russian sentence for I don't see a book (any book).",
            ["Я не ви́жу кни́гу is the Russian sentence for I don't see the book (a specific book), not for the indefinite reading."],
            "RUSSIAN_CLAUSE", self.existing_sources("u24-g-alternation-0"))
        concord = self.items["u24-g-concord-0"]
        self.set(concord, "assessment", dict(concord["assessment"], cueLanguage="rule"))
        concord["promptLetter"] = None
        self.english_application("u24-g-concord-0", "the negative pronoun")
        old = "This is the separate negative particle in the predicate."
        new = "With the negative pronoun, the predicate takes this separate negative particle."
        self.set(concord, "feedback", concord["feedback"].replace(old, new))
        self.patch_claim_markers(concord, "obj-u24-concord", [(old, new)])
        self.set(concord, "assessment", dict(concord["assessment"], whyAnswerDemonstratesObjective=concord["feedback"]))
        for step_id in ("u24-st-teach-alternation-1", "u24-st-teach-alternation-2"):
            step = self.steps[step_id]
            body = step["body"]
            for old, new in mapping.items():
                body = body.replace(old, new)
            body = body.replace("The ending in кни́ги is not unambiguous genitive plural. The specified singular object uses the form кни́гу.",
                                GENITIVE_SINGULAR)
            self.copy(step, "body", body, "obj-u24-alternation")
        teaching = [self.steps[x] for x in ("u24-st-teach-alternation-1", "u24-st-teach-alternation-2")]
        repair = self.steps["u24-st-rem-alternation"]
        old_sources = repair["russianFactSources"]["The ending in кни́ги is not unambiguous genitive plural."]
        self.copy(repair, "body", "\n\n".join(step["body"] for step in teaching), "obj-u24-alternation")
        self.patch_claim_markers(repair, "obj-u24-alternation", list(mapping.items()))
        self.add_frozen_facts(repair, "obj-u24-alternation", {GENITIVE_SINGULAR: list(old_sources)})

    def alternation_accusative_check(self):
        """The accusative check keeps the frozen source pair, which binds obj-u24-alternation to its span.

        The source glosses кни́ги as "I don't see a book" or "I don't see any books"; the distractor is its first gloss, selected
        verbatim from the same frozen span (T21-34: the genitive singular reading, not a plural).
        """
        item = self.items["u24-i-alternation-1"]
        template = self.records["prov-ex-u24-alternation-0-en"]
        text = "I don't see a book"
        if text not in template["originalSourceText"]:
            raise ValueError("The frozen negation span no longer glosses the genitive as I don't see a book")
        record = deepcopy(template)
        record.update(itemId="prov-t21b-u24-alternation-a-book", shippedText=text, contentHash=digest(text))
        self.add_record(record)
        rationale = "I don't see a book \u2014 the indefinite reading, which uses the genitive singular кни́ги."
        feedback = "Я не ви́жу кни́гу \u2014 I don't see the book. This is the singular accusative reading: a specific book."
        self.set(item, "options", [item["answer"], text])
        self.set(item, "feedback", feedback)
        self.set(item, "distractorRationales", ["", rationale])
        a = item["assessment"]
        self.set(item, "assessment", dict(a, distractorSourceIds=["", record["itemId"]], distractorDifference=["", rationale],
                                          whyAnswerDemonstratesObjective=feedback, contrastMembers=[item["answer"], text],
                                          relationParticipantIds=[*a["relationParticipantIds"][:2], record["itemId"]]))
        sources = list(item["russianFactSources"][item["russianFacts"][0]])
        facts = {"Я не ви́жу кни́гу \u2014 I don't see the book.": sources,
                 "This is the singular accusative reading: a specific book.": sources, rationale: sources}
        self.set(item, "russianFacts", list(facts))
        self.set(item, "russianFactSources", facts)
        for sentence in facts:
            self.reworded[24][sentence] = (None, item["objectiveId"])

    def fix_stress_cycle(self):
        identity = "u27-i-stress-first"
        item = self.items[identity]
        self.set(item, "prompt", "Which choice has stress on the first syllable?")
        self.set(item, "assessment", dict(item["assessment"], cueLanguage="rule"))
        self.english_application(identity, "stress on the first syllable")


    def retire_unshown_coverage(self, baseline):
        """D78a: coverage for wording this packet stopped showing leaves the pack (an OWNER_ACCEPTED row each)."""
        shown = learner_strings(self.pack)
        for record in list(self.pack["provenanceRecords"]):
            identity = record["itemId"]
            if not identity.startswith("prov-ca-") or record["shippedText"] not in baseline or record["shippedText"] in shown:
                continue
            if identity in shown:
                continue
            self.retire_record(identity)

    # ---- Group 2: Units 16-20 (T21-26 to T21-31, T21-15 and T21-04) ------------------------------------------------
    def step_objective(self, unit_number, step_id):
        for objective in self.units[unit_number]["objectives"]:
            if step_id in objective["instructionStepIds"] or step_id in (objective.get("practiceStepIds") or []):
                return objective["id"]
        for session in self.units[unit_number]["sessions"]:
            if any(step["id"] == step_id for step in session["steps"]):
                return session["objectiveIds"][0]
        raise SystemExit(f"{step_id}: no objective")

    def unit_rows(self, unit_number):
        """Learner rows of a unit: its steps and the items of its objectives."""
        objectives = {objective["id"] for objective in self.units[unit_number]["objectives"]}
        steps = [(step, self.step_objective(unit_number, step["id"]))
                 for session in self.units[unit_number]["sessions"] for step in session["steps"]]
        items = [(item, item["objectiveId"]) for item in self.pack["items"] if item["objectiveId"] in objectives]
        return steps + items

    def revise_facts(self, row, objective, old, new):
        facts = row.get("russianFactSources")
        if not facts or not any(old in fact for fact in facts):
            return
        revised = {}
        for fact, sources in facts.items():
            if old in fact:
                fact = " ".join(fact.replace(old, new).split())
                if not re.search(r"\w", fact):
                    continue
                self.reworded[self.objectives[objective]["unitNumber"]][fact] = (None, objective)
            revised[fact] = sources
        self.set(row, "russianFacts", list(revised))
        self.set(row, "russianFactSources", revised)

    def drop_vanished_facts(self, row, removed):
        """A fact marker taken out with removed wording no longer marks the row."""
        facts = row.get("russianFactSources")
        if not facts:
            return
        text = " ".join(str(row.get(name) or "") for name in ("body", "feedback", "prompt"))
        kept = {fact: sources for fact, sources in facts.items() if fact in text or fact.strip() not in removed}
        if kept != facts:
            self.set(row, "russianFacts", list(kept))
            self.set(row, "russianFactSources", kept)

    def rewrite_unit(self, unit_number, old, new, required=True):
        """Replace learner wording in every step and item of a unit, with the facts and assessment that repeat it."""
        hits = 0
        for row, objective in self.unit_rows(unit_number):
            for name in ("body", "prompt", "promptLetter", "feedback", "note"):
                if isinstance(row.get(name), str) and old in row[name]:
                    self.copy(row, name, row[name].replace(old, new), objective)
                    hits += 1
            if row.get("distractorRationales") and any(old in text for text in row["distractorRationales"]):
                self.copy(row, "distractorRationales", [text.replace(old, new) for text in row["distractorRationales"]], objective)
                hits += 1
            if row.get("assessment"):
                self.patch_claim_markers(row, objective, [(old, new)])
            self.revise_facts(row, objective, old, new)
            self.drop_vanished_facts(row, old)
        if required and not hits:
            raise SystemExit(f"Unit {unit_number}: {old!r} not found")

    def delete_sentence(self, unit_number, sentence):
        for old in (" " + sentence, sentence + " ", "\n\n" + sentence, sentence):
            if any(old in (row.get(name) or "") for row, _ in self.unit_rows(unit_number) for name in ("body", "feedback")):
                self.rewrite_unit(unit_number, old, "")
                return
        raise SystemExit(f"Unit {unit_number}: sentence not found: {sentence!r}")

    def referenced(self, identity):
        text = json.dumps([row for row in self.pack["items"]] + [unit for unit in self.pack["units"]]
                          + [record for record in self.pack["provenanceRecords"] if record["itemId"] != identity]
                          + self.pack["contentChecks"] + self.pack["examples"], ensure_ascii=False)
        return f'"{identity}"' in text

    def retire_item(self, identity, unpin=False):
        """Remove a check or guided item, its placements and the provenance that existed only for it (D78a)."""
        item = self.items.pop(identity)
        self.pack["items"].remove(item)
        self.retired.add(identity)
        for unit in self.units.values():
            for objective in unit["objectives"]:
                if identity in objective["checkItemIds"]:
                    self.set(objective, "checkItemIds", [i for i in objective["checkItemIds"] if i != identity])
            for session in unit["sessions"]:
                for step in session["steps"]:
                    if identity in (step.get("itemIds") or []):
                        self.set(step, "itemIds", [i for i in step["itemIds"] if i != identity])
        for check in self.pack["contentChecks"]:
            if any(pin["id"] == identity for pin in check["items"]):
                if not unpin:
                    raise SystemExit(f"{identity} has a content-check pin")
                self.set(check, "items", [pin for pin in check["items"] if pin["id"] != identity])
        for record in list(self.records):
            if (f"-{identity}-" in record or record.endswith(f"-{identity}")) and not self.referenced(record):
                self.retire_record(record)

    def fix_units_16_20(self):
        # T21-26 (D89b): the assembled date leaves the pack; 28 августа 2017 г. stays.
        self.retire_item("u17-i-calendar-date-2")
        self.delete_sentence(17, "15 мая 1996 г. means 15 May 1996.")
        # T21-27: teaching no longer scripts the answer of a later check ("for X select Y").
        scripted = re.compile(r"\b[Ff]or\b[^.]*\b(?:select|choose)\b")
        for unit_number in (16, 17):
            sentences = []
            for session in self.units[unit_number]["sessions"]:
                for step in session["steps"]:
                    if step["kind"] in ("TEACH", "REMEDIATE"):
                        sentences += [s for s in re.split(r"(?<=[.!?])\s+|\n+", step["body"]) if scripted.search(s)]
            for sentence in dict.fromkeys(sentences):
                self.delete_sentence(unit_number, sentence)
        # T21-28: each quarter-hour example sits on the step that discusses it.
        attach = {2: [0, 4], 3: [1, 5], 4: [2, 6], 5: [3, 7], 1: []}
        for number, examples in attach.items():
            step = self.steps[f"u17-st-teach-quarter-hour-{number}"]
            self.set(step, "exampleIds", [f"ex-u17-quarter-hour-{n}" for n in examples] or None)
            if step["exampleIds"] is None:
                step.pop("exampleIds")
        # The remediation repeats the teaching, so its examples follow the new teaching order.
        teach_order = [e for n in (1, 2, 3, 4, 5) for e in self.steps[f"u17-st-teach-quarter-hour-{n}"].get("exampleIds") or []]
        self.set(self.steps["u17-st-rem-quarter-hour"], "exampleIds", list(dict.fromkeys(teach_order)))
        # T21-30: the three unplaced clock-question items are unreachable and uncounted.
        for identity in ("u17-g-clock-0", "u17-i-clock-1", "u17-i-clock-2"):
            self.retire_item(identity)
        # T21-31 (D97b): the feedback no longer splices the raw cue onto a lower-case "corresponds to <key>." The marked
        # sentence is re-worded as a plain sentence that keeps its frozen sources ("The matching expression is <key>."); the cue
        # sentence and the reviewed instruction stay, so no new fact is added. The unchanged cues keep their capability chains.
        distinguish = "Distinguish elapsed minutes in the current hour, minutes remaining and reading the dial numbers."
        for identity in ("u17-g-clock-productive-0", "u17-i-clock-productive-1", "u17-i-clock-productive-2"):
            item = self.items[identity]
            old = item["feedback"]
            cue, key = item["promptLetter"], item["answer"]
            spliced, plain = f"corresponds to {key}.", f"The matching expression is {key}."
            if old != f"{cue} {spliced} {distinguish}" or spliced not in item["russianFactSources"] or cue not in item["russianFacts"]:
                raise SystemExit(f"{identity}: feedback or markers changed")
            feedback = f"{cue} {plain} {distinguish}"
            facts = {(plain if fact == spliced else fact): sources for fact, sources in item["russianFactSources"].items()}
            self.copy(item, "feedback", feedback, item["objectiveId"])
            self.patch_claim_markers(item, item["objectiveId"], [(old, feedback)])
            self.set(item, "assessment", dict(item["assessment"], whyAnswerDemonstratesObjective=feedback))
            self.set(item, "russianFacts", list(facts))
            self.set(item, "russianFactSources", facts)
            self.reworded[17][plain] = (spliced, item["objectiveId"])  # the re-worded marker gets its wording coverage
        date = self.items["u17-i-calendar-date-1"]
        self.copy(date, "prompt", "Which English description fits the shown date: month as a word, or figures only?", date["objectiveId"])
        # T21-15 (extended): glosses give the meaning, not a label.
        glosses = {
            "ex-u17-ordinals-0": "first (ordinal number)", "ex-u17-ordinals-1": "second (ordinal number)",
            "ex-u17-ordinals-2": "third (ordinal number)",
            "ex-u19-conditional-0": "I would sleep (a male speaker)", "ex-u19-conditional-1": "I would sleep (a female speaker)",
            "ex-u19-conditional-3": "I would like to sleep (a female speaker)",
            "ex-u20-motion-4": "He set off for a friend's place (the beginning of a movement)",
        }
        for identity, note in glosses.items():
            example = self.examples[identity]
            self.copy(example, "note", note, example["objectiveId"])
        # T21-04 (extended): reviewer voice leaves the learner text.
        self.delete_sentence(16, "Review the verb meanings above before retrying.")
        self.delete_sentence(16, "The second form means remain.")
        self.delete_sentence(20, "There is no additional relative clause in this displayed sentence.")
        self.delete_sentence(20, "The displayed sentence supplies no additional relative clause.")
        self.rewrite_unit(20, "; do not substitute a translation of a different example.", ".")
        self.restructure_unit20()

    def restructure_unit20(self):
        """T21-29: two teaching sessions, then the book session, then the checks; the forms step is a list."""
        forms = self.steps["u20-st-teach-forms"]
        old_facts = self.steps["u20-st-rem-motion"]["russianFactSources"]
        lines = {
            "Partners, unidirectional and multidirectional: идти́ and ходи́ть, е́хать and е́здить, нести́ and носи́ть,"
            " вести́ and води́ть, везти́ and вози́ть.":
                ["Each unidirectional verb has a multidirectional partner: идти́ and ходи́ть, е́хать and е́здить,"
                 " нести́ and носи́ть, вести́ and води́ть, везти́ and вози́ть."],
            "Masculine past forms: шёл from идти́, пошёл from пойти́, отошёл from отойти́, ездил from е́здить.":
                ["Past forms agree with the subject: шёл is the masculine past form of идти́, пошёл of пойти́, and отошёл of"
                 " отойти́.", "ездил is the masculine past form of е́здить."],
            "Present forms: идём is the we form of идти́, ходит the he or she form of ходи́ть.":
                ["Present forms agree with the subject's person and number: идём is the we form of идти́, and ходит is the"
                 " he or she form of ходи́ть."],
            "They forms of flying: летят is unidirectional, летают multidirectional.":
                ["For flying, летят is the unidirectional they form and летают the multidirectional they form."],
        }
        examples = "Мы идём в библиотеку. Птицы летят на юг. Ребёнок ходит шесть месяцев. В прошлом году я ездил в Россию."
        if examples not in forms["body"]:
            raise SystemExit("u20-st-teach-forms changed")
        body = "\n".join(lines) + "\n" + examples
        objective = "obj-u20-motion"
        additions = {}
        for line, sources in lines.items():
            additions[line] = list(dict.fromkeys(s for fact in sources for s in old_facts[fact]))
        self.copy(forms, "body", body, objective)
        rem = self.steps["u20-st-rem-motion"]
        session = self.sessions["u20-s-motion"]
        teaching = [step for step in session["steps"] if step["kind"] == "TEACH"]
        self.copy(rem, "body", "\n\n".join(step["body"] for step in teaching), objective)
        facts = {fact: sources for fact, sources in old_facts.items()
                 if fact not in {s for group in lines.values() for s in group}}
        self.set(rem, "russianFacts", list(facts))
        self.set(rem, "russianFactSources", facts)
        self.add_frozen_facts(rem, objective, additions)
        unit = self.units[20]
        first = [step for step in session["steps"] if step["id"] != "u20-st-teach-forms" and step["kind"] == "TEACH"]
        rest = [forms] + [step for step in session["steps"] if step["kind"] != "TEACH"]
        self.set(session, "steps", first)
        self.set(session, "title", "Motion meanings and directionality")
        second = {"id": "u20-s-forms", "title": "Motion verb partners and forms", "estimatedMinutes": 8,
                  "objectiveIds": [objective], "steps": rest}
        sessions = [s for s in unit["sessions"] if s["id"] != "u20-s-book"]
        index = next(i for i, s in enumerate(sessions) if s["id"] == "u20-s-motion")
        sessions.insert(index + 1, second)
        checks = next(i for i, s in enumerate(sessions) if s["id"] == "u20-s-checks")
        sessions.insert(checks, self.sessions["u20-s-book"])
        self.set(unit, "sessions", sessions)
        self.sessions["u20-s-forms"] = second

    # ---- Group 3: Units 21-30 ----------------------------------------------------------------------------------------
    def set_check_ids(self, objective, ids):
        """An objective's check list and the content-check pin that repeats it (D56f)."""
        old = objective["checkItemIds"]
        self.set(objective, "checkItemIds", list(ids))
        for check in self.pack["contentChecks"]:
            for pin in check["objectives"]:
                if pin["id"] == objective["id"] and pin.get("checkItemIds") == old:
                    self.set(pin, "checkItemIds", list(ids))

    def rebuild_remediation(self, session_id):
        session = self.sessions[session_id]
        teaching = [step for step in session["steps"] if step["kind"] == "TEACH"]
        for rem in [step for step in session["steps"] if step["kind"] == "REMEDIATE"]:
            objective = session["objectiveIds"][0]
            self.copy(rem, "body", "\n\n".join(step["body"] for step in teaching), objective)
            examples = list(dict.fromkeys(e for step in teaching for e in step.get("exampleIds") or []))
            self.set(rem, "exampleIds", examples)
            facts = rem.get("russianFactSources")
            if facts:
                kept = {fact: sources for fact, sources in facts.items() if fact in rem["body"]}
                self.set(rem, "russianFacts", list(kept))
                self.set(rem, "russianFactSources", kept)

    def remove_step(self, step_id):
        for unit in self.units.values():
            for session in unit["sessions"]:
                if any(step["id"] == step_id for step in session["steps"]):
                    self.set(session, "steps", [step for step in session["steps"] if step["id"] != step_id])
            for objective in unit["objectives"]:
                for name in ("instructionStepIds", "practiceStepIds"):
                    if step_id in (objective.get(name) or []):
                        self.set(objective, name, [s for s in objective[name] if s != step_id])
        self.steps.pop(step_id)
        self.retired.add(step_id)

    def unit29_typed_forms(self):
        """T21-39: Unit 29's typed checks recall Unit 29's own shipped forms, cued by an English description."""
        forms = [
            ("chitayushchaya", "obj-u29-active", "Type the present active participle of reading, feminine singular.", "чита́ющая",
             "reading (present active, feminine singular)"),
            ("chitavshaya", "obj-u29-active", "Type the past active participle of reading, feminine singular.", "чита́вшая",
             "who was reading (past active, feminine singular)"),
            ("zhivushchie", "obj-u29-active", "Type the present active participle of living, plural.", "живу́щие",
             "living (present active, plural)"),
            ("novyi", "obj-u29-bookish-note", "Type the long form of new, masculine singular.", "но́вый",
             "new (long form, masculine singular)"),
            ("nov", "obj-u29-bookish-note", "Type the short form of new, masculine singular.", "нов",
             "new (short form, masculine singular)"),
            ("nova", "obj-u29-bookish-note", "Type the short form of new, feminine singular.", "нова́",
             "new (short form, feminine singular)"),
            ("novo", "obj-u29-bookish-note", "Type the short form of new, neuter singular.", "но́во",
             "new (short form, neuter singular)"),
            ("novy", "obj-u29-bookish-note", "Type the short form of new, plural.", "новы́", "new (short form, plural)"),
            ("bezh", "obj-u29-bookish-note", "Type the invariant adjective that means beige.", "беж", "beige (invariant)"),
        ]
        template = self.items["u29-i-type-0"]
        created = []
        for slug, objective, prompt, key, _ in forms:
            citation = next(r for r in self.records.values() if r["shippedText"] == key and r["unitNumber"] == 29
                            and r["objectiveId"] in (objective, "obj-u29-short-adjective") and r["sourceId"] != "src-content-audit-research"
                            and r["itemId"].startswith("prov-ex-") or r["shippedText"] == key and r["unitNumber"] == 29
                            and r["itemId"].startswith("prov-u29-adjective-native-"))
            identity = f"u29-i-type-{slug}"
            if citation["objectiveId"] != objective:
                # D78a: the same frozen selection, recorded for the objective that hosts the typed recall.
                citation = dict(citation, itemId=f"prov-t21b-{identity}", objectiveId=objective)
                self.pack["provenanceRecords"].append(citation)
                self.records[citation["itemId"]] = citation
            item = deepcopy(template)
            item.update(id=identity, prompt=prompt, answer=key, objectiveId=objective, sourceId=citation["sourceId"],
                        keyCitation=citation["itemId"])
            item["typedAnswerKey"] = dict(template["typedAnswerKey"], id=f"key-{identity}", version=1, acceptedAnswers=[key])
            item["typedAnswerKey"]["review"] = dict(template["typedAnswerKey"]["review"])
            item["typedAnswerKey"]["review"]["reviewedDigest"] = key_digest(item["typedAnswerKey"])
            self.add_item(item)
            created.append(item)
            self.reworded[29][prompt] = (None, objective)
        # The governed short-adjective chain admits only its pinned closed checks, so the short-form typed recall sits
        # with the bookish-note objective, where the replaced typed items were.
        old = [f"u29-i-type-{n}" for n in range(9)]
        for objective_id in ("obj-u29-active", "obj-u29-bookish-note"):
            objective = self.objectives[objective_id]
            new = [item["id"] for item in created if item["objectiveId"] == objective_id]
            self.set_check_ids(objective, new + [i for i in objective["checkItemIds"] if i not in old])
        self.set(self.steps["u29-st-check-typed"], "itemIds", [item["id"] for item in created])
        for identity in old:
            self.retire_item(identity)
        self.remove_step("u29-st-teach-recall")
        self.rebuild_remediation("u29-s-bookish-note")
        binder = self.units[29]["binderTask"]
        model = "\n".join(f"{key} — {gloss}" for _, _, _, key, gloss in forms)
        self.set(binder, "modelAnswer", model)
        for line in model.split("\n"):
            self.reworded[29][line] = (None, "obj-u29-short-adjective")
        self.typed_citations = getattr(self, "typed_citations", {})
        for item in created:
            self.typed_citations[item["id"]] = item
        self.typed_retired = getattr(self, "typed_retired", set()) | set(old)

    def fix_unit12_guided_aspect(self):
        """Step A (Unit13CumulativeReviewTest): T21-FIX-A turned the check u12-i-aspect-1 into the perfective-partner question,
        so it repeated the guided item u12-g-aspect-0 word for word, and the review's guided practice repeated the reviewed
        check. The guided item takes the other direction of the taught pair, restoring the imperfective-partner wording that
        u12-i-aspect-1 shipped before T21-FIX-A (d316f07b); no Russian is new."""
        item = self.items["u12-g-aspect-0"]
        objective = item["objectiveId"]
        if (item["promptLetter"], item["answer"]) != ("говори́ть", "сказа́ть"):
            raise SystemExit("u12-g-aspect-0 changed")
        imperfective, perfective, distractor = "говори́ть", "сказа́ть", "сде́лать"
        feedback = f"{imperfective} is the imperfective partner of {perfective} in the saying/telling pair shown here."
        rationale = f"{distractor} is perfective and concerns doing/making, not this saying/telling partner."
        self.copy(item, "prompt", "For the saying/telling pair shown here, which verb is the imperfective partner?", objective)
        self.set(item, "promptLetter", perfective)
        self.set(item, "options", [imperfective, distractor])
        self.set(item, "answer", imperfective)
        self.copy(item, "feedback", feedback, objective)
        self.set(item, "distractorRationales", ["", rationale])
        self.reworded[12][rationale] = (None, objective)
        self.set(item, "assessment", dict(
            item["assessment"], testedFeature="IMPERFECTIVE_PARTNER", answerSourceIds=["prov-ex-u12-aspect-0-ru"],
            distractorSourceIds=["", "prov-ex-u12-aspect-3-ru"], distractorDifference=["", rationale],
            whyAnswerDemonstratesObjective=feedback, contrastMembers=[imperfective, distractor],
            relationParticipantIds=["prov-ex-u12-aspect-1-ru", "prov-ex-u12-aspect-0-ru", "prov-ex-u12-aspect-3-ru"]))
        self.set(item, "russianFacts", [feedback, rationale])
        self.set(item, "russianFactSources", {feedback: ["prov-ex-u12-aspect-0-ru"], rationale: ["prov-ex-u12-aspect-0-ru"]})

    def fix_units_21_30_part1(self):
        # T21-35 (D99): the duplicate placement check is reworked into the reverse direction.
        self.reverse_placement_check()
        # T21-38: capitalisation is not the construct (the typed scorer already ignores first-letter case).
        for identity, cue in (("u25-i-type-polite-apology", "excuse me in polite or plural address"),
                              ("u25-i-type-familiar-apology", "excuse me in familiar singular address")):
            item = self.items[identity]
            self.copy(item, "promptLetter", cue, item["objectiveId"])
        self.unit29_typed_forms()
        # T21-41 is BLOCKED (reported): retiring the register checks leaves obj-u29-register without the independent
        # checks that Unit 29 content-completeness requires; the validator rule is not weakened.

    def reverse_placement_check(self):
        """T21-35 as amended by D99: the duplicate placement check asks in the reverse direction, with no cue, and runs
        before u24-i-placement-1. Options are the two shipped Unit 24 sentences; explanations reuse the placement teaching."""
        identity, contrasted, plain = "u24-i-placement-2", "Не мне холодно.", "Мне не холодно."
        prompt = "Which sentence means that it is not the speaker who is cold?"
        self.rule_cue_guided(
            identity, prompt, prompt, [contrasted, plain],
            f"{contrasted} — It is not to me that it is cold. Here the experiencer is contrasted.",
            [f"{plain} — To me it is not cold. This is negation of the cold state for the experiencer."],
            self.items["u24-i-placement-1"]["assessment"]["responseKind"], self.existing_sources(identity))
        item = self.items[identity]
        item["promptLetter"] = None
        self.set(item, "assessment", dict(item["assessment"], independent=True))
        for step in self.steps.values():
            ids = step.get("itemIds") or []
            if identity in ids and "u24-i-placement-1" in ids:
                rest = [i for i in ids if i != identity]
                rest.insert(rest.index("u24-i-placement-1"), identity)
                self.set(step, "itemIds", rest)
        objective = self.objectives[item["objectiveId"]]
        ids = [i for i in objective["checkItemIds"] if i != identity]
        ids.insert(ids.index("u24-i-placement-1"), identity)
        self.set_check_ids(objective, ids)

    def retire_example(self, identity):
        example = self.examples.pop(identity)
        self.pack["examples"].remove(example)
        self.retired.add(identity)
        for host in [*self.steps.values(), *self.objectives.values()]:
            if identity in (host.get("exampleIds") or []):
                self.set(host, "exampleIds", [e for e in host["exampleIds"] if e != identity])
        for record in list(self.records):
            if record.startswith(f"prov-{identity}-") and not self.referenced(record):
                self.retire_record(record)

    def drop_option(self, identity, option):
        """Make a closed item binary by removing one untaught distractor and its evidence."""
        item = self.items[identity]
        index = item["options"].index(option)
        a = item["assessment"]
        source = a["distractorSourceIds"][index]
        objective = item["objectiveId"]
        self.copy(item, "options", [o for i, o in enumerate(item["options"]) if i != index], objective)
        self.copy(item, "distractorRationales", [r for i, r in enumerate(item["distractorRationales"]) if i != index], objective)
        updated = dict(a)
        for name in ("distractorSourceIds", "contrastMembers", "distractorDifference"):
            if isinstance(a.get(name), list) and len(a[name]) > index:
                updated[name] = [v for i, v in enumerate(a[name]) if i != index]
        if source and source in a.get("relationParticipantIds", []):
            updated["relationParticipantIds"] = [p for p in a["relationParticipantIds"] if p != source]
        self.set(item, "assessment", updated)
        for check in self.pack["contentChecks"]:
            for pin in check["items"]:
                if pin["id"] == identity and pin.get("options"):
                    self.set(pin, "options", [o for o in pin["options"] if o != option])

    def fix_units_21_30_part2(self):
        # T21-30 (extended): unplaced items of optional objectives are unreachable and uncounted.
        # BLOCKED (reported): u24-g-word-order-contrast-0 hosts an admitted English claim record; the short-adjective and
        # abbreviation-example items carry their capability chains. They stay.
        for identity in ("u29-i-punctuation-2", "u30-g-letter-names-0", "u30-i-letter-names-1", "u30-i-letter-names-2"):
            self.retire_item(identity)
        # T21-40: the copied punctuation steps and their duplicate examples leave; the checks become binary.
        for step_id in ("u29-st-teach-punctuation-3", "u29-st-teach-punctuation-4"):
            self.remove_step(step_id)
        for example in ("ex-u29-punctuation-context-pronoun", "ex-u29-punctuation-context-cause",
                        "ex-u29-punctuation-context-after", "ex-u29-punctuation-context-terminal"):
            self.retire_example(example)
        self.rebuild_remediation("u29-s-punctuation")
        self.drop_option("u29-g-punctuation-0", "кроме тех случаев")
        self.drop_option("u29-i-punctuation-1", "запятая ставится только перед причастным оборотом")
        # T21-32 (extended): the punctuation feedback no longer repeats its key.
        for identity in ("u29-g-punctuation-0", "u29-i-punctuation-1"):
            item = self.items[identity]
            tail = f" The matching phrase is {item['answer']}. {item['answer']}."
            if item["feedback"].endswith(tail):
                new = item["feedback"][:-len(tail)] + f" The matching phrase is {item['answer']}."
                old = item["feedback"]
                self.copy(item, "feedback", new, item["objectiveId"])
                self.patch_claim_markers(item, item["objectiveId"], [(old, new)])

    # ---- Group 3 (T21-32, T21-36 to T21-47 and the Unit 21-30 parts of T21-04, T21-27 and T21-30) ------------------
    def s2_row(self, finding, text):
        self.s2_rows = getattr(self, "s2_rows", []) + [(finding, text)]

    def rewrite_feedback(self, identity, new, derived=None):
        """T21-32: plain feedback. Kept markers must still occur; a reworded marker keeps the sources of the fact it rewords
        (no new fact sentence)."""
        item = self.items[identity]
        objective = item["objectiveId"]
        unit = self.objectives[objective]["unitNumber"]
        old = item["feedback"]
        if old == new:
            return
        self.copy(item, "feedback", new, objective)
        a = item["assessment"]
        if a.get("whyAnswerDemonstratesObjective") == old:
            self.set(item, "assessment", dict(a, whyAnswerDemonstratesObjective=new))
            self.reworded[unit][new] = (old, objective)
        facts = item.get("russianFactSources")
        if not facts:
            if derived:
                raise SystemExit(f"{identity}: no markers to reword")
            return
        context = "\n".join([new, *item.get("distractorRationales", [])])
        revised = {fact: sources for fact, sources in facts.items() if fact in context}
        for sentence, previous in (derived or {}).items():
            if sentence not in new or previous not in facts:
                raise SystemExit(f"{identity}: cannot reword {previous!r} as {sentence!r}")
            revised[sentence] = facts[previous]
            self.reworded[unit][sentence] = (previous, objective)
        self.set(item, "russianFacts", list(revised))
        self.set(item, "russianFactSources", revised)

    def set_choice(self, identity, options, feedback, rationales, prompt=None, response_kind=None, cue=None):
        """Replace a closed item's English options, key and explanations; the shown cue stays unless one is given."""
        item = self.items[identity]
        objective = item["objectiveId"]
        if prompt:
            self.copy(item, "prompt", prompt, objective)
        self.copy(item, "options", list(options), objective)
        self.set(item, "answer", options[0])
        self.copy(item, "feedback", feedback, objective)
        self.copy(item, "distractorRationales", ["", *rationales], objective)
        a = dict(item["assessment"], contrastMembers=list(options), distractorDifference=["", *rationales],
                 whyAnswerDemonstratesObjective=feedback)
        if response_kind:
            a["responseKind"] = response_kind
        self.set(item, "assessment", a)
        item.pop("russianFacts", None)
        item.pop("russianFactSources", None)
        shown = cue or item.get("promptLetter")
        item["promptLetter"] = None
        self.english_application(identity, shown)
        for check in self.pack["contentChecks"]:
            for pin in check["items"]:
                if pin["id"] == identity and pin.get("options"):
                    self.set(pin, "options", list(options))

    def remove_session(self, session_id):
        session = self.sessions.pop(session_id)
        for unit in self.units.values():
            if session in unit["sessions"]:
                self.set(unit, "sessions", [s for s in unit["sessions"] if s is not session])
        for step in session["steps"]:
            self.steps.pop(step["id"], None)
            self.retired.add(step["id"])
        self.retired.add(session_id)

    def fix_unit25_name_forms(self):
        """T21-36: the documented-name-form objective repeated the nickname rule; its duplicate checks leave and its unique
        teaching joins the nickname-rule session."""
        for identity in ("u25-i-name-form-1", "u25-i-name-form-2", "u25-g-name-form-1"):
            self.retire_item(identity)
        self.delete_sentence(25, "Use only the documented forms in this exercise.")  # T21-04 (extended)
        self.delete_sentence(25, "Use only the forms taught in this exercise.")
        self.delete_sentence(25, "Марюня illustrates от полной формы имени, from the full given-name form.")
        nickname, documented = self.sessions["u25-s-nickname-rule"], self.sessions["u25-s-documented-name-form"]
        moved = [self.steps["u25-st-teach-name-form-1"], self.steps["u25-st-teach-name-form-3"]]
        steps = nickname["steps"]
        guided = next(i for i, step in enumerate(steps) if step["kind"] == "GUIDED")
        self.set(nickname, "steps", steps[:guided] + moved + steps[guided:])
        self.set(documented, "steps", [step for step in documented["steps"] if step not in moved])
        self.remove_session("u25-s-documented-name-form")
        for step in moved:
            self.steps[step["id"]] = step
            self.retired.discard(step["id"])
        self.set(nickname, "objectiveIds", nickname["objectiveIds"] + ["obj-u25-documented-name-form"])
        objective = self.objectives["obj-u25-documented-name-form"]
        self.set(objective, "instructionStepIds", [step["id"] for step in moved])
        self.set(objective, "practiceStepIds", ["u25-st-guided-nickname-rule-1"])
        self.rebuild_remediation("u25-s-nickname-rule")

    def fix_unit26(self):
        # T21-42: English options for the indefinite series; the Russian labels stay as the example notes.
        self.delete_sentence(26, "The example В доме действительно кто-то был can also be used with a meaning of куда-нибудь.")
        # BLOCKED (reported): English options (T21-42), no postal cue (T21-43) and English vy-capital options fail the
        # governed response-shape, feature-validity and D75a postal-application rules; those items stay as they are.
        # T21-32: plain feedback.
        for identity, where in (("u26-g-address-notation-0", "the mark in the shown line"),
                                ("u26-i-address-notation-1", "the first mark in the shown line"),
                                ("u26-i-address-notation-2", "the shown mark")):
            key = self.items[identity]["answer"]
            self.rewrite_feedback(identity, f"The lines are marked with abbreviations; {where} is glossed {key}.")
        self.rewrite_feedback("u26-g-correspondence-0", "к настоящему письму прилагается means enclosed please find.")
        # T21-47 letter-writing distractor: BLOCKED (reported); the binary item is not feature-valid.

    def fix_unit27(self):
        # T21-44: Unit 27 stays at 20 checks; reword only.
        for identity in ("u27-i-present-passive-1", "u27-i-present-passive-2"):
            item = self.items[identity]
            self.copy(item, "prompt", "This supporting form is not a participle. Which English meaning fits it?",
                      item["objectiveId"])
        self.set_choice("u27-i-comp-2", ("the reader is not named", "Ivan read the book", "the book was written by Ivan"),
                        self.items["u27-i-comp-2"]["feedback"],
                        ["Ivan read the book names a reader, and the shown sentence names none.",
                         "the book was written by Ivan names a writer, and the shown sentence names none."])
        killed = self.items["u27-i-type-killed"]
        self.copy(killed, "prompt", "Type the Russian for killed, long form, masculine singular nominative, past passive.",
                  killed["objectiveId"])
        read = self.items["u27-i-type-read"]
        self.copy(read, "promptLetter", "read, long form, masculine singular nominative, past passive", read["objectiveId"])
        # T21-27 and T21-04 (extended).
        # The two sentences stop scripting the answer but keep naming the shown options (Unit27RemainingInstructionTest).
        self.rewrite_unit(27, "Choose we leave for the finite form and to leave for the infinitive.",
                          "We leave is the finite form and to leave is the infinitive.")
        self.rewrite_unit(27, "Choose being discussed for the checked form, not we leave or to discuss.",
                          "The checked form means being discussed, not we leave or to discuss.")
        self.rewrite_unit(27, "; do not invent an unlisted form from this small set.", ".")
        # T21-47 u27-g-comp-1 reversal: BLOCKED (reported); книга прочитана has no frozen record that the marker can cite.

    def fix_unit28(self):
        # T21-45: recall runs before the multiple-choice checks, and the endings are stated once.
        unit = self.units[28]
        sessions = unit["sessions"]
        checks, recall = self.sessions["u28-s-checks"], self.sessions["u28-s-recall-checks"]
        order = [s for s in sessions if s is not recall]
        order.insert(order.index(checks), recall)
        self.set(unit, "sessions", order)
        step = self.steps["u28-st-teach-recall"]
        pattern = ("In these examples, думая, учась and читая are imperfective verbal adverbs; сказав, научившись, устав "
                   "and войдя are perfective.")
        self.copy(step, "body", pattern + "\n\n" + step["body"], "obj-u28-readings")
        self.rebuild_remediation("u28-s-readings")

    def fix_unit29(self):
        self.rewrite_unit(29, "Proposed Unit 29 uses active lines", "Unit 29 uses active lines")  # T21-04 (extended)
        self.delete_sentence(29, "The correct glosses remain in Vocabulary Lab as word-meaning practice; they do not "
                                 "satisfy the independent adjective grammar checks.")
        self.rewrite_feedback("u29-g-active-0", "The shown form indicates an action that happened in the past.")
        self.s2_row("T21-40", "Unit 29 punctuation: the exceptions (кроме тех случаев; запятая ставится только перед "
                              "причастным оборотом) stay with the book; the app teaches and checks only the taught rule.")

    def fix_unit30(self):
        # T21-27 and T21-04 (extended).
        for sentence in ("Select that supplied grouping when asked about гороно here.",
                         "A question about the first mark therefore selects street rather than city or apartment.",
                         "Choose building for this supplied mark rather than city or street.",
                         "The optional heading question is reference literacy and cannot satisfy the language checks.",
                         "For optional reference questions only, choose father when asked for that comparison word in the А row."):
            self.delete_sentence(30, sentence)
        self.rewrite_unit(30, "Choose the imperative label for the two let examples and the supposition/possibility label "
                              "for the supplied conditional example.",
                          "The two let examples are imperative, and the supplied conditional example expresses "
                          "supposition or possibility.")
        # T21-46: the Unit 1 letter names (verbatim) give the typed review a visible source.
        self.rewrite_unit(30, "The new checks show the letter and ask for its Russian name.",
                          "Unit 1 also names Г is named гэ; Д is named дэ; Ж is named жэ; З is named зэ; К is named ка; "
                          "Л is named эль.")
        for identity, where in (("u30-g-address-marks-0", "the mark in the shown line"),
                                ("u30-i-address-marks-1", "the first mark in the shown line"),
                                ("u30-i-address-marks-2", "the shown mark")):
            key = self.items[identity]["answer"]
            self.rewrite_feedback(identity, f"The lines are marked with abbreviations; {where} is glossed {key}.")
        # T21-47 dictionary distractor and initialism reversal: BLOCKED (reported); not feature-valid / no frozen record.

    def rewrite_rationale(self, identity, index, new, derived=None):
        """T21-32 for a distractor rationale: the same rule as rewrite_feedback."""
        item = self.items[identity]
        objective = item["objectiveId"]
        unit = self.objectives[objective]["unitNumber"]
        rationales = list(item["distractorRationales"])
        rationales[index] = new
        self.copy(item, "distractorRationales", rationales, objective)
        a = item["assessment"]
        if isinstance(a.get("distractorDifference"), list) and len(a["distractorDifference"]) > index:
            difference = list(a["distractorDifference"])
            difference[index] = new
            self.set(item, "assessment", dict(a, distractorDifference=difference))
        facts = item.get("russianFactSources")
        if not facts:
            return
        context = "\n".join([item["feedback"], *rationales])
        revised = {fact: sources for fact, sources in facts.items() if fact in context}
        for sentence, previous in (derived or {}).items():
            revised[sentence] = facts[previous]
            self.reworded[unit][sentence] = (previous, objective)
        self.set(item, "russianFacts", list(revised))
        self.set(item, "russianFactSources", revised)

    def fix_units_21_24_feedback(self):
        """T21-32: the garbled template feedback of Units 21-24 becomes plain sentences; keys never change."""
        def second_line(identity):
            return self.items[identity]["feedback"].split("\n")[-1]
        # u21-*-object-reference-0/1 keep their self/wife citation lines (V2Validator reflexiveRelationshipErrors).
        item = self.items["u21-i-object-reference-2"]
        old = next(f for f in item["russianFacts"] if "subject:the" in f)
        self.rewrite_feedback("u21-i-object-reference-2", item["feedback"].replace("subject:the", "subject: the"),
                              {old.replace("subject:the", "subject: the"): old})
        for identity in ("u22-g-declension-0", "u22-i-declension-1", "u22-i-declension-2", "u22-g-both-forms-0",
                         "u22-i-both-forms-1", "u22-i-both-forms-2", "u22-i-both-forms-3"):
            line = second_line(identity)
            match = re.fullmatch(r"(.+) matches (\S+): (\w+), represented by .+\.", line)
            shown, case, gloss = match.groups()
            self.rewrite_feedback(identity, f"{shown} shows the {case} case ({gloss}).", {f"{shown} shows the {case} case ({gloss}).": line})
        # u22 half-forms: BLOCKED (reported); the "means" rewording has no admitted English claim record.
        for identity in ("u22-g-collective-0", "u22-i-collective-1", "u22-i-collective-2"):
            line = second_line(identity)
            match = re.fullmatch(r"(\S+) matches (\S+): (.+)", line)
            shown, collective, gloss = match.groups()
            new = f"{collective} is the collective form for {shown}: {gloss}"
            self.rewrite_feedback(identity, new, {new: line})
        for identity in ("u23-g-elapsed-0", "u23-i-elapsed-1", "u23-i-elapsed-2"):
            item = self.items[identity]
            first, key = item["feedback"].split("\n")
            cue = item["promptLetter"]
            label = first[len(cue):].strip()
            if not label.startswith("matches "):
                raise SystemExit(f"{identity}: unexpected feedback")
            sentence = f"The time phrase means {label[len('matches '):]}"
            self.rewrite_feedback(identity, f"{cue} {key} {sentence}", {sentence: label})
        for identity in ("u23-i-during-event-1", "u23-i-during-event-2", "u23-i-duration-1", "u23-i-duration-2"):
            item = self.items[identity]
            cue, key = item["promptLetter"], item["answer"]
            old = item["feedback"]
            prefix = f"{cue} matches {key}: "
            if not old.startswith(prefix):
                raise SystemExit(f"{identity}: unexpected feedback")
            detail = old[len(prefix):]
            sentence = f"This describes {detail}"
            facts = item.get("russianFactSources") or {}
            previous = next((f for f in facts if f.startswith(":") and f[1:].strip() == detail), None)
            self.rewrite_feedback(identity, f"{cue} {key} {sentence}", {sentence: previous} if previous else None)
        for identity in ("u23-g-elapsed-0", "u23-i-elapsed-1", "u23-i-elapsed-2", "u23-i-during-event-1",
                         "u23-i-during-event-2", "u23-i-duration-1", "u23-i-duration-2"):
            item = self.items[identity]
            facts = item.get("russianFactSources") or {}
            for index, old in enumerate(item["distractorRationales"]):
                if "\n" in old:  # "label: detail.\nSentence."
                    label, sentence = old.split("\n")
                    new = f"{sentence} The time phrase means {label}"
                    self.rewrite_rationale(identity, index, new,
                                           {f"The time phrase means {label}": label} if label in facts else None)
                elif ".: " in old:  # "Sentence.: detail."
                    sentence, detail = old.split(".: ", 1)
                    new = f"{sentence}. This describes {detail}"
                    previous = next((f for f in facts if f.startswith(":") and f[1:].strip() == detail), None)
                    self.rewrite_rationale(identity, index, new, {f"This describes {detail}": previous} if previous else None)
        self.rewrite_feedback("u24-g-placement-0", "Мне не холодно. — To me it is not cold. This is negation of the cold "
                              "state for the experiencer.", {"— To me it is not cold.": "— To me it is not cold.."})
        self.rewrite_feedback("u24-i-placement-1", "Не мне холодно. — It is not to me that it is cold. Here the experiencer "
                              "is contrasted.", {"— It is not to me that it is cold.": "— It is not to me that it is cold..",
                                                 "Here the experiencer is contrasted.": "This is the experiencer is contrasted."})
        self.rewrite_feedback("u24-g-context-subject-focus", "В магазин пошёл я. — It was me who went to the shop. Here the "
                              "speaker is the person in focus.",
                              {"— It was me who went to the shop.": "— It was me who went to the shop..",
                               "Here the speaker is the person in focus.": "This is the speaker is the person in focus."})
        # T21-04 (extended), Unit 22 reviewer voice.
        for sentence in ("Find another counting phrase in the two-through-four group, rather than translating the cue.",
                         "Here, че́тверо is a collective but has the wrong quantity for three."):
            # The half-forms sentence naming one and a half hours / an hour and a half stays: it teaches a shown option
            # (Unit22NumberInstructionTest).
            self.delete_sentence(22, sentence)

    def fix_units_21_30_part3(self):
        self.fix_units_21_24_feedback()
        # T21-36 is BLOCKED (reported): removing u25-i-name-form-1/2 leaves cap-u25-documented-name-form without its
        # independent application check and remediation, which Unit 25 content-completeness requires.
        self.s2_row("T21-37", "Unit 25 short names: Алёша and Дима do not occur in the frozen sources (D97e), so the "
                              "transliterated items u25-g-diminutives-0 and u25-i-diminutives-1/2 stay.")
        self.fix_unit26()
        self.fix_unit27()
        self.fix_unit28()
        self.fix_unit29()
        self.fix_unit30()

def refresh_capability_spans(packet, baseline_bodies):
    """Corrected-intake spans repeat the learner teaching bodies; they follow the revised bodies (as in T17e and T17g)."""
    changed = sorted(((old, packet.steps[sid]["body"]) for sid, old in baseline_bodies.items()
                      if sid in packet.steps and packet.steps[sid]["body"] != old), key=lambda pair: -len(pair[0]))
    for cap in packet.pack["sourceCapabilities"]:
        span = cap["exactSpan"]
        if not cap["sourceRecordId"].startswith("ca-corrected-capability:"):
            continue
        for old, new in changed:
            span = span.replace(old, new)
        if span != cap["exactSpan"]:
            before = cap["sourceHash"]
            for record in packet.records.values():  # the frozen host records carry the same span
                if record["sourceRecordId"] == cap["sourceRecordId"] and record["sourceHash"] == before:
                    record["originalSourceText"], record["sourceHash"] = span, digest(span)
                    revised = dict(changed).get(record["shippedText"])
                    if revised is not None:
                        record["shippedText"], record["contentHash"] = revised, digest(revised)
            cap["exactSpan"], cap["sourceHash"] = span, digest(span)
            print(f"CAPABILITY {cap['id']} {before} -> {cap['sourceHash']}")


def write_typed_citations(pack):
    """D56f: the pinned (item, prompt, key, citation) tuples follow the typed items."""
    records = {record["itemId"]: record for record in pack["provenanceRecords"]}
    clean = lambda text: text.replace("\t", " ").replace("\n", "\\n")
    rows = ["item\tprompt\tkey\tcitation\tsourceId\tsourceRecordId"]
    for item in pack["items"]:
        if item["kind"] not in TYPED_ITEM_KINDS:
            continue
        for text, citation in [(item["answer"], item["keyCitation"])] + list((item.get("acceptedAnswerCitations") or {}).items()):
            record = records[citation]
            rows.append("\t".join(clean(v) for v in (item["id"], item["prompt"], text, record["itemId"], record["sourceId"],
                                                       record["sourceRecordId"])))
    CITATIONS.write_text("\n".join(rows) + "\n", encoding="utf-8")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.parse_args()
    old = ASSET.read_text(encoding="utf-8")
    packet = PacketB(loads(old))
    baseline = learner_strings(packet.pack)
    baseline_bodies = {identity: step["body"] for identity, step in packet.steps.items()}
    packet.fix_duplicated_guided_items()
    packet.fix_stress_cycle()
    packet.fix_units_16_20()
    packet.fix_unit12_guided_aspect()
    packet.fix_units_21_30_part1()
    packet.fix_units_21_30_part2()
    packet.fix_units_21_30_part3()
    packet.separate_unit30_typed_checks()
    for unit in range(FIRST, LAST + 1):
        packet.drop_decorative_typed_cues(unit)
        packet.reorder_check_steps(unit)
        packet.order_single_step(unit)
    refresh_capability_spans(packet, baseline_bodies)
    packet.cover_wording()
    packet.retire_unshown_coverage(baseline)
    new = dumps(packet.pack)
    if new == old:
        print("No changes.")
        return
    ASSET.write_text(new, encoding="utf-8")
    import json  # D56f: the catalog copy of the content checks is regenerated from the pack
    CHECKS.write_text(json.dumps(packet.pack["contentChecks"], ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    write_typed_citations(packet.pack)
    for identity in sorted(packet.updated):
        print(f"Updated {identity}")
    for identity in sorted(packet.retired):
        print(f"OWNER_ACCEPTED retirement {identity}")
    for finding, text in getattr(packet, "s2_rows", []):
        print(f"OWNER_ACCEPTED S2 {finding}: {text}")


if __name__ == "__main__":
    main()
