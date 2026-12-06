#!/usr/bin/env python3
"""Apply the DELTA-FIX corrections (owner decision D103) to the offline curriculum.

Runs after apply_t21_fix_a.py and apply_t21_fix_b.py. The transform is deterministic: it reads only the checked-in pack,
uses no clock, random source or set ordering, and writes UTF-8 with LF line endings on every platform (DELTA-17).
No Russian is composed: Russian changes only by blanking a shipped slot with ___, by restoring a cue shipped at
a38719c3, or by removing it. Every other change is English (D87b).
"""
import argparse
import json
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parent))
import apply_t21_fix_a  # noqa: E402
from copy import deepcopy  # noqa: E402
from apply_t21_fix_a import ASSET, digest  # noqa: E402
from apply_t21_fix_b import CHECKS, PacketB, learner_strings, refresh_capability_spans, write_typed_citations  # noqa: E402
from curriculum_storage import dumps, loads  # noqa: E402

# Coverage records written for this packet's English wording name this packet.
apply_t21_fix_a.NOTE = "DELTA-FIX (D103), 2026-12-06"

# DELTA-04 (D103h, D78a): provenance kept for the retired u17-i-calendar-date-2 (T21-26) or for the teaching text it
# replaced. No live record references them. prov-ex-u17-calendar-date-1-ru stays.
STALE_U17_DATE_RECORDS = (
    "prov-ca-17-526", "prov-ca-17-527", "prov-ca-17-530", "prov-ca-17-531", "prov-ca-17-532", "prov-ca-17-533",
    "prov-ca-17-534", "prov-ca-repair-17-10767", "prov-ca-repair-17-10768", "prov-ca-repair-17-10769",
    "prov-ca-repair-17-10770", "prov-ca-repair-17-10771", "prov-ca-u17-calendar-calendar-date-teach-1-body",
    "prov-ca-u17-calendar-calendar-date-rem-body", "prov-ca-t17b-u17-st-rem-calendar-date-body",
)

# DELTA-03 (D103d): the u10-i-adjective-3 cue as shipped at a38719c3 (git show a38719c3:app/src/main/assets/content/
# v2-curriculum.json), restored verbatim.
U10_SHIPPED_CUE = "хоро́ший"
# That cue is the key of u10-i-adjective-1, so it breaks rule (1). D103d's fallback: another shipped form of the same
# adjective that is neither option, from the same OpenRussian row (shipped in Unit 7 as prov-ex-or-u7-default-5).
U10_FALLBACK = ("хоро́шая", "хоро'шая", "adjectives.csv:хороший#decl_f_nom")
GRAMMAR_SOURCE = ASSET.parents[5] / "catalog/sources/units-26-30/wikipedia/russian-grammar-1369617627.txt"

# DELTA-02 (D103c): each mutually revealing Unit 21 pair shows its shipped frame with both slots blanked, and each
# prompt names the slot it asks for and keeps its English meaning.
U21_BLANKED = {
    "u21-i-type-svoyu": ("Type the missing possessive (the first blank) for: I love my wife", "Я люблю́ (___) ___"),
    "u21-i-type-zhenu": ("Type the missing noun (the second blank) for: I love my wife", "Я люблю́ (___) ___"),
    "u21-i-type-svoi": ("Type the missing reflexive possessive (the second blank) for: Borya put on his own jeans.",
                        "Бо́ря ___ ___ джи́нсы."),
    "u21-i-type-nadela": ("Type the missing past verb (the first blank) for: Anna put on her own jeans.",
                          "А́нна ___ ___ джи́нсы."),
    "u21-i-type-svoem": ("Type the missing reflexive possessive (the second blank) for: Borya told about his favorite "
                         "movie.", "Бо́ря ___ о ___ люби́мом фи́льме."),
    "u21-i-type-rasskazala": ("Type the missing past verb (the first blank) for: Anna told about her favorite movie.",
                              "А́нна ___ о ___ люби́мом фи́льме."),
}


def frame(cue):
    """The shipped sentence with every slot blanked, for checking that a blanked cue only removes words."""
    return " ".join(word if "___" not in word else "___" for word in cue.split())


class PacketDelta(PacketB):
    def unit_of(self, objective):
        return self.objectives[objective]["unitNumber"]

    def rewrite_feedback(self, identity, new, derived=None):
        """As in T21-FIX-B, also for an item that has no assessment block: kept markers must still occur."""
        item = self.items[identity]
        if "assessment" in item:
            return super().rewrite_feedback(identity, new, derived)
        if derived:
            raise SystemExit(f"{identity}: no assessment to reword")
        self.copy(item, "feedback", new, item["objectiveId"])
        facts = item.get("russianFactSources")
        if facts:
            context = "\n".join([new, *item.get("distractorRationales", [])])
            revised = {fact: sources for fact, sources in facts.items() if fact in context}
            self.set(item, "russianFacts", list(revised))
            self.set(item, "russianFactSources", revised)

    def set_prompt(self, identity, prompt=None, cue=None):
        item = self.items[identity]
        if prompt is not None:
            self.copy(item, "prompt", prompt, item["objectiveId"])
        if cue is not None:
            self.set(item, "promptLetter", cue)

    def select(self, template_id, identity, text, objective=None):
        """A whole-word selection from the frozen span a shipped record already cites (no Russian is composed)."""
        record = deepcopy(self.records[template_id])
        if text not in record["originalSourceText"]:
            raise SystemExit(f"{identity}: {text!r} is not in the frozen span of {template_id}")
        record.update(itemId=identity, shippedText=text, contentHash=digest(text))
        if objective:
            record["objectiveId"] = objective
        self.add_record(record)

    def fix_unit21_pairs(self):
        for identity, (prompt, cue) in U21_BLANKED.items():
            old = self.items[identity]["promptLetter"]
            # Blanking only: the old cue, with its other slot also blanked, is the new cue.
            others = [word for word in old.split() if "___" not in word]
            kept = [word for word in cue.split() if "___" not in word]
            if not set(kept) <= set(others) and not set(kept) <= {w.strip("()") for w in others}:
                raise SystemExit(f"{identity}: {cue!r} is not a blanking of {old!r}")
            self.set_prompt(identity, prompt, cue)
        # The blanked frames show Бо́ря and о on their own; both are words of the frozen lines the keys already cite.
        for text in ("Бо́ря", "о"):
            template = self.records["prov-t18a2-u21-p206-bc2eb6dc"]
            self.select(template["itemId"], f"prov-t18a2-u21-p206-{digest(text + template['objectiveId'])[:8]}", text)

    def fix_unit2_dictation(self):
        # D103c supersedes the D92a feedback; the prompt, clip and key are unchanged.
        self.rewrite_feedback("u2-i-dictation",
                              "кот means cat. A final т and д can sound the same, so the meaning tells you which letter "
                              "to write.")

    def fix_unit10_adjective(self, baseline_cue):
        # D103d: the cue shipped at a38719c3 differs from both options.
        item = self.items["u10-i-adjective-3"]
        if baseline_cue in item["options"]:
            raise SystemExit("u10-i-adjective-3: the a38719c3 cue is an option")
        keys_of_unit = {other["answer"] for other in self.items.values() if other["objectiveId"].startswith("obj-u10-")}
        cue = baseline_cue
        if baseline_cue in keys_of_unit:
            cue, raw, source_record = U10_FALLBACK
            if cue in item["options"] or cue in keys_of_unit:
                raise SystemExit("u10-i-adjective-3: the fallback cue is an option or a Unit 10 key")
            record = deepcopy(self.records["prov-ex-or-u10-adjective-9"])
            record.update(itemId="prov-delta-u10-adjective-3-cue", sourceRecordId=source_record, originalSourceText=raw,
                          shippedText=cue, sourceHash=digest(raw), contentHash=digest(cue))
            self.add_record(record)
            # As T21-FIX-A did for this item: the cue record is the contrast participant and the feedback names both forms.
            self.revise_cue("u10-i-adjective-3", record["itemId"], "the feminine singular nominative form",
                            "the masculine singular genitive form")
            item = self.items["u10-i-adjective-3"]
            # The feedback keeps only the marked answer sentence: an English nominative claim about the cue would be a new
            # unmarked fact sentence (Unit10FactProvenanceTest), so the cue's form is not described.
            answer_sentence = f"{item['answer']} is the masculine singular genitive form of the same word."
            self.copy(item, "feedback", answer_sentence, item["objectiveId"])
            self.set(item, "assessment", dict(item["assessment"], whyAnswerDemonstratesObjective=answer_sentence))
            context = "\n".join([item["feedback"], *item.get("distractorRationales", [])])
            sources = {fact: ids for fact, ids in item["russianFactSources"].items() if fact in context}
            # The nominative sentence is covered as wording (cover_wording) and its Russian by the cue record; it is not a
            # russian-fact marker, so no new linguistic fact sentence is added (D97b).
            for fact in sorted(sources):
                if fact not in context:
                    raise SystemExit(f"u10-i-adjective-3: fact not shown: {fact!r}")
            self.set(item, "russianFacts", [fact for fact in item["russianFacts"] if fact in sources] +
                     [fact for fact in sources if fact not in item["russianFacts"]])
            self.set(item, "russianFactSources", sources)
            return
        self.set_prompt("u10-i-adjective-3", cue=cue)

    def retire_stale_u17_date_records(self):
        for identity in STALE_U17_DATE_RECORDS:
            if identity not in self.records:
                raise SystemExit(f"{identity} is missing")
            if self.referenced(identity):
                raise SystemExit(f"{identity} is still referenced")
            self.retire_record(identity)

    def fix_unit28_recall(self):
        # DELTA-16 and DELTA-07 (D103e): each verbal adverb on its own with its English gloss; the shipped endings stated.
        old = ("In these examples, думая, учась and читая are imperfective verbal adverbs; сказав, научившись, устав "
               "and войдя are perfective.")
        # The endings are those the frozen grammar source states (-а/-я, -в, -вши, -сь), so the perfective reflexive
        # ending is written as -вши followed by -сь.
        new = ("The imperfective verbal adverbs here end in -я or -а, and a reflexive verb adds -сь:\nдумая (thinking)\n"
               "учась (studying)\nчитая (reading)\n\nThe perfective verbal adverbs here end in -в, or in -вши followed by "
               "-сь for a reflexive verb:\nсказав (having said)\nнаучившись (having learned how)\nустав (having grown "
               "tired)\n\nвойдя (having entered) is a perfective verbal adverb that ends in -я.")
        self.rewrite_unit(28, old, new)
        line = next(text for text in GRAMMAR_SOURCE.read_text(encoding="utf-8").split("\n")
                    if text.startswith("Present adverbial participles are formed by adding the suffix -а/-я"))
        span = line.split("<ref>")[0]
        template = self.records["prov-ex-u28-imperfective-adverb-0-ru"]
        for text in ("а", "я", "в", "вши", "сь"):
            record = deepcopy(template)
            record.update(itemId=f"prov-delta-u28-ending-{digest(text)[:8]}", objectiveId="obj-u28-readings",
                          recordType="lexical record", sourceRecordId="grammar:" + span[:80], originalSourceText=span,
                          shippedText=text, sourceHash=digest(span), contentHash=digest(text))
            record.pop("originalSourceTextRef", None)
            self.add_record(record)

    def fix_english(self):
        # DELTA-05 (T21-19): the future-perfective examples and the reported-speech gloss follow the teaching and binder.
        for identity, note in (("ex-u12-future-perf-0", "I will say"), ("ex-u12-future-perf-1", "We will say")):
            example = self.examples[identity]
            former = example["note"]
            self.copy(example, "note", note, example["objectiveId"])
            for step in self.steps.values():
                if identity in step.get("exampleIds", []):
                    self.patch(step, example["objectiveId"], ((f"{example['display']} — {former}",
                                                              f"{example['display']} — {note}"),), ("body",))
        reference = next(r for r in self.pack["references"] if r["id"] == "ref-u13-reported")
        detail = reference["detail"].replace("She said that she would speak to him in the evening.",
                                             "She said that she would tell him in the evening.")
        if detail == reference["detail"]:
            raise SystemExit("ref-u13-reported: gloss not found")
        self.set(reference, "detail", detail)
        # DELTA-06 (T21-27): no scripted response to the request; the examples and explanation stay.
        self.delete_sentence(16, "Given an instrumental plural request, choose кни́гами.")
        self.delete_sentence(27, "The listed meaning here is being discussed.")
        self.rewrite_unit(27, "The checked form means being discussed, not we leave or to discuss.",
                          "The passive form is distinct from we leave and from to discuss.")
        # DELTA-08 (T21-16, T21-23): spacing in ranges; the spelling note names the letter in the cited example.
        self.rewrite_unit(9, "For 15 through19 the final digit already leads to genitive plural;11 through14 override",
                          "For 15 through 19 the final digit already leads to genitive plural; 11 through 14 override")
        self.rewrite_unit(12, "after the stem-final consonant transliterated sh.", "after the stem-final consonant ш.")
        # DELTA-09 (T21-04/-31/-32, FS15, FS27, T21-12).
        self.rewrite_unit(5, "This means: Where do you live?.", "This means: Where do you live?")
        # The availability cue binds the item to the productive clock-time capability, so it stays; the prompt now names
        # the time of the frozen example (ex-u17-clock-productive-2, at twelve hours ten minutes).
        self.set_prompt("u17-i-clock-productive-2", "For 12:10, which expression reads the numbers off the dial?")
        self.rewrite_feedback("u29-g-punctuation-0",
                              "When the participial phrase follows the word it describes, the rule is выделяется "
                              "запятыми с двух сторон: commas set it off on both sides, as in Программа, написанная в "
                              "спешке, выполнила недопустимую операцию.")
        self.rewrite_unit(30, "When the shown initialism is a noun referring to the historical Soviet state, interpret USSR "
                              "and use the supplied masculine agreement treatment. For the United States reference, "
                              "interpret USA and use the supplied plural treatment. Do not replace agreement with an "
                              "English table heading or add case endings to these indeclinable examples. Abbreviations is "
                              "a reference heading, not the English gloss of either country example.",
                          "The initialism for the historical Soviet state means USSR and takes masculine agreement. The "
                          "initialism for the United States means USA and takes plural agreement. Both are indeclinable: "
                          "they take no case endings.")
        self.rewrite_unit(7, "Check each lexical pair rather than applying an unrestricted generator.",
                          "Learn each adjective and adverb pair as it is taught.")
        # DELTA-10 (T21-46): the Unit 1 reference entries, verbatim, one sentence each.
        self.rewrite_unit(30, "Unit 1 also names Г is named гэ; Д is named дэ; Ж is named жэ; З is named зэ; К is named ка; "
                              "Л is named эль.",
                          "From the Unit 1 letter names: Г is named гэ. Д is named дэ. Ж is named жэ. З is named зэ. "
                          "К is named ка. Л is named эль.")
        # DELTA-18 (T21-15): the plural friends form names its number and case.
        example = self.examples["ex-or-u10-animate-6"]
        self.copy(example, "note", "friends (animate accusative plural)", example["objectiveId"])
        self.rewrite_unit(10, "друзе́й — friend.", "друзе́й — friends (animate accusative plural).")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.parse_args()
    old = ASSET.read_text(encoding="utf-8")
    packet = PacketDelta(loads(old))
    shown = learner_strings(packet.pack)
    baseline_bodies = {identity: step["body"] for identity, step in packet.steps.items()}
    packet.fix_unit21_pairs()
    packet.fix_unit2_dictation()
    packet.fix_unit10_adjective(U10_SHIPPED_CUE)
    packet.fix_unit28_recall()
    packet.fix_english()
    refresh_capability_spans(packet, baseline_bodies)
    packet.cover_wording()
    packet.retire_unshown_coverage(shown)
    packet.retire_stale_u17_date_records()
    new = dumps(packet.pack)
    if new == old:
        print("No changes.")
        return
    ASSET.write_text(new, encoding="utf-8", newline="\n")
    CHECKS.write_text(json.dumps(packet.pack["contentChecks"], ensure_ascii=False, indent=2) + "\n", encoding="utf-8",
                      newline="\n")
    write_typed_citations(packet.pack)
    for identity in sorted(packet.updated):
        print(f"Updated {identity}")
    for identity in sorted(packet.retired):
        print(f"OWNER_ACCEPTED retirement {identity}")


if __name__ == "__main__":
    main()
