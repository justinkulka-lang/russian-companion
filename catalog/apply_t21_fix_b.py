#!/usr/bin/env python3
"""Apply the T21-FIX-B findings (Units 16-30) to the offline curriculum.

The transform is deterministic: it reads only the checked-in pack, uses no clock, random source or set ordering, and
every collection it builds is sorted or follows pack order.
"""
import argparse
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parent))
from apply_t21_fix_a import ASSET, Packet, normalized  # noqa: E402
from curriculum_storage import dumps, loads  # noqa: E402

FIRST, LAST = 16, 30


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

    def fix_duplicated_guided_items(self):
        sixties, nineties = "В шестидесятых годах", "В девяностых годах"
        self.rule_cue_guided(
            "u23-g-ranges-0", "in the 1960s", "Which Russian expression gives the decade in the shown meaning?",
            [sixties, nineties], f"{sixties} is the Russian expression for in the 1960s.",
            [f"{nineties} is the Russian expression for in the 1990s, not in the 1960s."], "RUSSIAN_PHRASE",
            ["prov-t18c2-u23-ranges-evidence"])

    def fix_stress_cycle(self):
        identity = "u27-i-stress-first"
        item = self.items[identity]
        self.set(item, "prompt", "Which choice has stress on the first syllable?")
        self.set(item, "assessment", dict(item["assessment"], cueLanguage="rule"))
        self.english_application(identity, "stress on the first syllable")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.parse_args()
    old = ASSET.read_text(encoding="utf-8")
    packet = PacketB(loads(old))
    packet.fix_duplicated_guided_items()
    packet.fix_stress_cycle()
    for unit in range(FIRST, LAST + 1):
        packet.drop_decorative_typed_cues(unit)
        try:
            packet.reorder_checks(unit)
        except ValueError as error:
            print(f'Unit {unit}: {str(error)[:300]}')
        packet.order_single_step(unit)
    packet.cover_wording()
    new = dumps(packet.pack)
    if new == old:
        print("No changes.")
        return
    ASSET.write_text(new, encoding="utf-8")
    for identity in sorted(packet.updated):
        print(f"Updated {identity}")
    for identity in sorted(packet.retired):
        print(f"OWNER_ACCEPTED retirement {identity}")


if __name__ == "__main__":
    main()
