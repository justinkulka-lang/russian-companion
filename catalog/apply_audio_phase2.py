#!/usr/bin/env python3
"""Apply T-AUDIO-2 phase 2 dictations (D110a AUTO-PASS subset) to the offline curriculum.

Runs after apply_delta_fix.py. Deterministic: no clock, random source, or set ordering.
Writes UTF-8 with LF line endings. No Russian is composed: every answer and key citation
is a shipped form already present in a frozen provenance record for that unit.
"""
import argparse
import json
from copy import deepcopy
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parent))
from apply_t21_fix_a import ASSET, digest, key_digest  # noqa: E402
from apply_t21_fix_b import CHECKS, PacketB, learner_strings, refresh_capability_spans, write_typed_citations  # noqa: E402
from curriculum_storage import dumps, loads  # noqa: E402

apply_t21_fix_a = sys.modules["apply_t21_fix_a"]
apply_t21_fix_a.NOTE = "T-AUDIO-2 phase 2 (D110a), 2026-12-06"

# Pinned bundled clip identities from the D107 AUTO-PASS conversion (fixed ffmpeg parameters).
DICTATIONS = (
    # unit, objective, answer, template provenance, clip id, clip sha256, english gloss for prompt only
    # SHA-256 values are the bundled digests; load_clip_digests() re-reads them from evidence at apply time.
    (13, "obj-u13-infinitive", "сде́лать", "prov-t16c-u13-v-c3925fb3-accented",
     "rus-5dde2110", "4e76f5e3e72afa3cc58ddb57ca0eee681e2d26d043d27fce33ed4727fbb6e885",
     "to do / to make (perfective)"),
    (18, "obj-u18-comparison", "ме́нее", "prov-t17c-u18-g303-6310b2a1",
     "rus-43001559", "166de93979462382a79950d059fd677b852e67a91477cfdd15c0e88d4c1b3aa7",
     "less"),
    (21, "obj-u21-object-reference", "себя́", "prov-t18a2-u21-g509-be74c7b2",
     "rus-4c0194b7", "f050f4c398bb382d63f60022ea29ea0a83b72337a04adb956807d0f3fd9ab6e6",
     "oneself"),
    (25, "obj-u25-courtesy", "извини́", "prov-t18e-u25-v308-courtesy-13",
     "rus-9d1b134c", "8589bbaf691d4c275acedbab3874165db05fc4054ff6196182636f63193fb6a6",
     "excuse me (familiar)"),
)


def load_clip_digests():
    """Read the real bundled digests written by the phase-2 bundler evidence file."""
    evidence = Path(__file__).resolve().parents[1] / "audit/listen-check/d107-auto-pass-evidence.json"
    rows = {row["clipId"]: row["bundledSha256"] for row in json.loads(evidence.read_text(encoding="utf-8"))["clips"]}
    return rows


AUDIO_SOURCES = (
    {
        "id": "src-lingua-libre-cc-by-sa-4.0",
        "title": "Lingua Libre / Wikimedia Commons (CC BY-SA 4.0)",
        "license": "CC BY-SA 4.0",
        "attribution": (
            "Lingua Libre / Wikimedia Commons contributors. Per-clip title, creator, source URL, license and "
            "license URL are recorded in audit/listen-check/d107-auto-pass-evidence.json. Legal code packaged as "
            "cc-by-sa-4.0.txt."
        ),
        "modification": "UNMODIFIED",
    },
    {
        "id": "src-lingua-libre-cc-by-sa-3.0",
        "title": "Lingua Libre / Wikimedia Commons (CC BY-SA 3.0)",
        "license": "CC BY-SA 3.0",
        "attribution": (
            "Lingua Libre / Wikimedia Commons contributors. Per-clip title, creator, source URL, license and "
            "license URL are recorded in audit/listen-check/d107-auto-pass-evidence.json. Legal code packaged as "
            "cc-by-sa-3.0.txt."
        ),
        "modification": "UNMODIFIED",
    },
    {
        "id": "src-wikimedia-commons-cc-by-4.0",
        "title": "Wikimedia Commons (CC BY 4.0)",
        "license": "CC BY 4.0",
        "attribution": (
            "Wikimedia Commons contributors. Per-clip title, creator, source URL, license and license URL are "
            "recorded in audit/listen-check/d107-auto-pass-evidence.json. Legal code packaged as cc-by-4.0.txt."
        ),
        "modification": "UNMODIFIED",
    },
    {
        "id": "src-wikimedia-commons-cc0-1.0",
        "title": "Wikimedia Commons (CC0 1.0)",
        "license": "CC0 1.0",
        "attribution": (
            "Wikimedia Commons contributors. Per-clip title, creator, source URL, license and license URL are "
            "recorded in audit/listen-check/d107-auto-pass-evidence.json. Legal code packaged as cc0-1.0.txt."
        ),
        "modification": "UNMODIFIED",
    },
    {
        "id": "src-shtooka-audio-t-audio-2",
        "title": "Shtooka Project word audio (T-AUDIO-2)",
        "license": "CC BY 2.0 FR; CC BY 3.0 US",
        "attribution": (
            "Streit Goula, Streit Eric, Nicolas Vion, Sergueï Sakhno, and the Shtooka Project. Per-clip title, "
            "creator, source URL, license and license URL are recorded in audit/listen-check/d107-auto-pass-evidence.json. "
            "Packaged README notices: shtooka-readme-streit.txt and shtooka-readme-sakhno.txt."
        ),
        "modification": "UNMODIFIED",
    },
)


class PacketAudio(PacketB):
    def add_audio_sources(self):
        known = {source["id"] for source in self.pack["sources"]}
        rights_by_source = {row["sourceId"]: row for row in self.pack.get("rights", [])}
        for source in AUDIO_SOURCES:
            if source["id"] not in known:
                self.pack["sources"].append(dict(source))
                self.updated.add(source["id"])
                known.add(source["id"])
            # Every source needs a rights row (V2Validator); reuse if an earlier apply already wrote one.
            if source["id"] not in rights_by_source:
                row = {
                    "id": f"rights-{source['id'].removeprefix('src-')}",
                    "sourceId": source["id"],
                    "license": source["license"],
                    "permitsAppUse": True,
                }
                self.pack.setdefault("rights", []).append(row)
                rights_by_source[source["id"]] = row
                self.updated.add(row["id"])

    def add_dictation(self, unit, objective, answer, template_id, clip_id, clip_sha, gloss):
        identity = f"u{unit}-i-dictation"
        if identity in self.items:
            raise SystemExit(f"{identity} already exists")
        if any(item.get("kind") == "TYPED_DICTATION" and item["objectiveId"].startswith(f"obj-u{unit}-")
               for item in self.items.values()):
            raise SystemExit(f"unit {unit} already has a dictation")
        # Do not duplicate a guided item: refuse if a GUIDED step already checks this exact answer.
        for step in self.steps.values():
            if step.get("kind") != "GUIDED":
                continue
            for item_id in step.get("itemIds", []):
                other = self.items.get(item_id)
                if other and other.get("answer") == answer:
                    raise SystemExit(f"{identity}: duplicates guided item {item_id}")
        template = deepcopy(self.records[template_id])
        if template["shippedText"] != answer:
            raise SystemExit(f"{template_id}: shippedText {template['shippedText']!r} != {answer!r}")
        citation = f"prov-t-audio-2-u{unit}-dictation"
        template.update(
            itemId=citation,
            unitNumber=unit,
            objectiveId=objective,
            recordType="lexical record",
            shippedText=answer,
            contentHash=digest(answer),
        )
        self.add_record(template)
        key = {
            "id": f"key-u{unit}-i-dictation",
            "version": 1,
            "acceptedAnswers": [answer],
            "review": {
                "reviewer": "T-AUDIO-2 phase 2 D110a source and clip comparison",
                "status": "IMPLEMENTED_PENDING_FINAL_AUDIT",
                "reviewedDigest": "",
            },
        }
        key["review"]["reviewedDigest"] = key_digest(key)
        item = {
            "id": identity,
            "kind": "TYPED_DICTATION",
            "language": "en",
            "prompt": "Type the word you hear.",
            "options": [],
            "answer": answer,
            "feedback": "Compare your answer with the worked examples for this form, then try again.",
            "objectiveId": objective,
            "sourceId": template["sourceId"],
            "reviewStatus": "IMPLEMENTED_PENDING_FINAL_AUDIT",
            "typedAnswerKey": key,
            "keyCitation": citation,
            "dictationAudioAssetId": clip_id,
            "dictationClipSha256": clip_sha,
        }
        if answer in item["prompt"] or answer in item["feedback"]:
            raise SystemExit(f"{identity}: answer leaked into prompt or feedback")
        self.pack["items"].append(item)
        self.items[identity] = item
        self.updated.add(identity)
        obj = self.objectives[objective]
        before = list(obj.get("checkItemIds", []))
        checks = list(before)
        if identity not in checks:
            checks.append(identity)
            self.set(obj, "checkItemIds", checks)
        # D56f: content-check pins follow the objective's checkItemIds when they change.
        for check in self.pack.get("contentChecks", []):
            for pin in check.get("objectives", []):
                if pin.get("id") == objective and pin.get("checkItemIds") == before:
                    self.set(pin, "checkItemIds", list(checks))
                    self.updated.add(check["id"])
        step_id = f"u{unit}-st-check-dictation"
        if step_id in self.steps:
            raise SystemExit(f"{identity}: step already exists")
        rem = (obj.get("remediationStepIds") or [None])[0]
        step = {
            "id": step_id,
            "kind": "CHECK",
            "title": "Dictation",
            "body": "Listen to the recording before you answer.",
            "dominantAction": "Continue",
            "itemIds": [identity],
        }
        if rem:
            step["remediationStepId"] = rem
        unit_row = self.units[unit]
        sessions = list(unit_row["sessions"])
        # Match T14-A1 / Unit 24: put the dictation as the first step of the existing checks
        # session (first session whose first step is already CHECK). A separate dictation
        # session would duplicate single-objective TEACH sessions (Unit 25) and place CHECK
        # steps before the final checks session.
        check_at = next((i for i, row in enumerate(sessions) if row["steps"] and row["steps"][0]["kind"] == "CHECK"),
                        None)
        if check_at is None:
            raise SystemExit(f"{identity}: no checks session to host the dictation")
        host = sessions[check_at]
        if any(existing.get("id") == step_id for existing in host["steps"]):
            raise SystemExit(f"{identity}: dictation step already in {host['id']}")
        host_steps = [step] + list(host["steps"])
        self.set(host, "steps", host_steps)
        self.steps[step_id] = step
        self.updated.add(host["id"])
        # Keep the gloss available for the report only; it is not learner text.
        _ = gloss


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.parse_args()
    digests = load_clip_digests()
    old = ASSET.read_text(encoding="utf-8")
    packet = PacketAudio(loads(old))
    shown = learner_strings(packet.pack)
    baseline_bodies = {identity: step["body"] for identity, step in packet.steps.items()}
    packet.add_audio_sources()
    for unit, objective, answer, template, clip_id, _placeholder, gloss in DICTATIONS:
        sha = digests.get(clip_id)
        if not sha:
            raise SystemExit(f"missing bundled digest for {clip_id}")
        packet.add_dictation(unit, objective, answer, template, clip_id, sha, gloss)
    refresh_capability_spans(packet, baseline_bodies)
    packet.cover_wording()
    packet.retire_unshown_coverage(shown)
    new = dumps(packet.pack)
    if new == old:
        print("No changes.")
        return
    ASSET.write_text(new, encoding="utf-8", newline="\n")
    CHECKS.write_text(json.dumps(packet.pack["contentChecks"], ensure_ascii=False, indent=2) + "\n",
                      encoding="utf-8", newline="\n")
    write_typed_citations(packet.pack)
    for identity in sorted(packet.updated):
        print(f"Updated {identity}")


if __name__ == "__main__":
    main()
