#!/usr/bin/env python3
"""Apply the T21-FIX-B findings (Units 16-30) to the offline curriculum.

The transform is deterministic: it reads only the checked-in pack, uses no clock, random source or set ordering, and
every collection it builds is sorted or follows pack order.
"""
import argparse
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parent))
import re
from copy import deepcopy  # noqa: E402

from apply_t21_fix_a import ASSET, Packet, digest, normalized  # noqa: E402
from curriculum_storage import dumps, loads  # noqa: E402

FIRST, LAST = 16, 30
CHECKS = ASSET.parents[5] / "catalog" / "content-checks.json"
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
            [f"{trip} matches During the trip I met new friends."],
            "RUSSIAN_PHRASE", self.existing_sources("u23-g-during-event-0"))
        lesson, day = "В течение урока ученики работали над проектом", "В течение дня погода менялась несколько раз"
        self.rule_cue_guided(
            "u23-g-duration-0", "Throughout the lesson, the students worked on the project.",
            "Which Russian sentence gives the shown meaning?", [f"{lesson}.", f"{day}."],
            f"{lesson}. matches Throughout the lesson, the students worked on the project.",
            [f"{day}. matches During the course of the day, the weather changed several times."],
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


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.parse_args()
    old = ASSET.read_text(encoding="utf-8")
    packet = PacketB(loads(old))
    baseline = learner_strings(packet.pack)
    packet.fix_duplicated_guided_items()
    packet.fix_stress_cycle()
    packet.separate_unit30_typed_checks()
    for unit in range(FIRST, LAST + 1):
        packet.drop_decorative_typed_cues(unit)
        packet.reorder_check_steps(unit)
        packet.order_single_step(unit)
    packet.cover_wording()
    packet.retire_unshown_coverage(baseline)
    new = dumps(packet.pack)
    if new == old:
        print("No changes.")
        return
    ASSET.write_text(new, encoding="utf-8")
    import json  # D56f: the catalog copy of the content checks is regenerated from the pack
    CHECKS.write_text(json.dumps(packet.pack["contentChecks"], ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    for identity in sorted(packet.updated):
        print(f"Updated {identity}")
    for identity in sorted(packet.retired):
        print(f"OWNER_ACCEPTED retirement {identity}")


if __name__ == "__main__":
    main()
