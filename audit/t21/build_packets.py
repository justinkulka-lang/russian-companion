#!/usr/bin/env python3
"""Build T21 packets at dd0ead9bd5a68990fe31f35cbee1b0706c538c74.

Run with Python 3.10+, JDK 21, and the Android Gradle environment:
  python3 audit/t21/build_packets.py --source /path/to/pinned/checkout
A clean source checkout at the pin (or an identical tree) is required. The
generator compiles Kotlin classes only and never runs a test task. It writes
the reports beside this script unless --output is supplied.
"""

import argparse
from bisect import bisect_right
from collections import defaultdict
from functools import lru_cache
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
from tempfile import TemporaryDirectory
from urllib.parse import urlsplit

PIN = "dd0ead9bd5a68990fe31f35cbee1b0706c538c74"
PACK = Path("app/src/main/assets/content/v2-curriculum.json")
RUSSIAN = r"[\u0400-\u052f\u2de0-\u2dff\ua640-\ua69f][\u0300-\u036f]*"
WORD = rf"(?:{RUSSIAN})+"
RUSSIAN_SPAN = re.compile(rf"{WORD}(?:[ \u00a0\u202f\-–—,'’]+{WORD})*")
DIGEST = re.compile(r"[a-f0-9]{64}")

# The JVM bridge uses the exact pack validator, digest, assessment, review
# policy, plan, and text-normalization implementations.
BRIDGE = r"""
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import dev.russiancompanion.v2.curriculum.*;

class PacketMetadata {
    public static void main(String[] args) throws Exception {
        var root = new File(args[0]);
        var input = new File(root, "app/src/main/assets/content/v2-curriculum.json");
        var pack = V2PackLoader.INSTANCE.parse(Files.readString(input.toPath()));
        var validation = V2Validator.INSTANCE.validate(pack, root);
        System.out.println("VALID\t" + validation.getOk());
        for (var error : validation.getErrors()) {
            System.out.println("ERROR\t" + Base64.getEncoder().encodeToString(
                error.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        }
        for (var unit : pack.getUnits()) {
            int n = unit.getNumber();
            var test = V2UnitTestKt.unitTestPlan(pack, unit);
            System.out.println("UNIT\t" + n + "\t" + V2Validator.INSTANCE.unitContentReviewDigest$app(pack, n));
            if (test != null) for (var id : test.getItemIds()) System.out.println("TEST\t" + n + "\t" + id);
            var review = V2CumulativeReviewKt.cumulativeReviewDeclaredPolicy(pack, n);
            if (review != null) {
                System.out.println("POLICY\t" + n + "\t" + review.getId());
                for (int i = 0; i < review.getPool().size(); i++) {
                    var row = review.getPool().get(i);
                    for (var id : row.getCandidateItemIds()) {
                        System.out.println(String.join("\t", "REVIEW", String.valueOf(n),
                            i < review.getAnchorCount() ? "Anchor" : "Supplement", row.getObjectiveId(),
                            row.getSkill().name(), row.getRemediationStepId() == null ? "" : row.getRemediationStepId(), id));
                    }
                }
            }
        }
        for (var line : Files.readAllLines(Path.of(args[1]))) {
            var value = new String(Base64.getDecoder().decode(line), java.nio.charset.StandardCharsets.UTF_8);
            var nfc = java.text.Normalizer.normalize(value, java.text.Normalizer.Form.NFC);
            var normalized = V2TypedResponseKt.normalizeTypedResponse(nfc, false).trim().replaceAll("\\s+", " ");
            System.out.println("NORMALIZED\t" + Base64.getEncoder().encodeToString(
                normalized.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        }
    }
}
"""


def run(*command, cwd, **options):
    return subprocess.check_output(command, cwd=cwd, **options)


def load(path):
    return json.loads(path.read_text(encoding="utf-8"))


def records_by_id(rows):
    return {row["id"]: row for row in rows}


def unique(values):
    return list(dict.fromkeys(values))


def item_keys(item):
    return item.get("typedAnswerKey", {}).get("acceptedAnswers", [item["answer"]])


def authored_step_fields(step, examples, references):
    yield "Title", step["title"]
    yield "Body", step["body"]
    for example_id in step.get("exampleIds", []):
        example = examples[example_id]
        yield f"Example `{example_id}`", example["display"]
        yield f"Example note `{example_id}`", example["note"]
    for field, label in (("unavailableReason", "Unavailable reason"),
                         ("bookDirection", "Book work"), ("companionDirection", "Companion")):
        if step.get(field) is not None:
            yield label, step[field]
    for reference_id in step.get("referenceIds", []):
        yield f"Reference link `{reference_id}`", references[reference_id]["title"]
    yield "Dominant action", step.get("dominantAction", "Continue")


def load_metadata(source, fields):
    import base64

    gradle_home = Path(os.environ.get("GRADLE_USER_HOME", Path.home() / ".gradle"))
    jdk = os.environ.get("JAVA_HOME")
    java = str(Path(jdk) / "bin/java") if jdk else "java"
    sdk = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    if not sdk:
        raise SystemExit("Set ANDROID_HOME or ANDROID_SDK_ROOT to the Android SDK.")
    platforms = sorted(Path(sdk).glob("platforms/*/android.jar"))
    if not platforms:
        raise SystemExit("No Android platform JAR is installed.")
    cache = gradle_home / "caches/modules-2/files-2.1"
    libs = [
        next(iter(sorted((cache / group / module / version).glob("*/*.jar"))))
        for group, module, version in (
            ("org.jetbrains.kotlin", "kotlin-stdlib", "2.3.21"),
            ("org.jetbrains.kotlinx", "kotlinx-serialization-core-jvm", "1.11.0"),
            ("org.jetbrains.kotlinx", "kotlinx-serialization-json-jvm", "1.11.0"),
        )
    ]
    classes = source / "app/build/intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes"
    classpath = os.pathsep.join(map(str, [classes, platforms[-1], *libs]))
    with TemporaryDirectory(prefix="t21-") as directory:
        work = Path(directory)
        bridge = work / "PacketMetadata.java"
        bridge.write_text(BRIDGE, encoding="utf-8")
        field_file = work / "fields.base64"
        field_file.write_bytes(b"".join(base64.b64encode(value.encode()) + b"\n" for value in fields))
        raw = run(java, "-Xmx1600m", "-cp", classpath, str(bridge), str(source), str(field_file), cwd=source, text=True)
        report_path = work / "design.json"
        run(java, "-Xmx1600m", "-cp", classpath, "dev.russiancompanion.v2.curriculum.CurriculumDesignCliKt",
            "--input", str(source / PACK), "--output", str(report_path), cwd=source)
        report = load(report_path)
        assert report["rawInputSha256"] == hashlib.sha256((source / PACK).read_bytes()).hexdigest()
    metadata = defaultdict(lambda: {"tests": [], "review": []})
    normalized, errors = [], []
    valid = False
    for line in raw.splitlines():
        kind, number, *values = line.split("\t")
        if kind == "VALID":
            valid = number == "true"
        elif kind == "NORMALIZED":
            normalized.append(base64.b64decode(number).decode())
        elif kind == "ERROR":
            errors.append(base64.b64decode(number).decode())
        else:
            unit = metadata[int(number)]
            if kind == "UNIT":
                unit["digest"] = values[0]
            elif kind == "TEST":
                unit["tests"].extend(values)
            elif kind == "POLICY":
                unit["policy"] = values[0]
            elif kind == "REVIEW":
                unit["review"].append(values)
            else:
                raise ValueError(kind)
    assert len(normalized) == len(fields)
    assert valid == (not errors)
    return metadata, report["report"], errors, dict(zip(fields, normalized))


def manifest_records(node):
    if isinstance(node, dict):
        if ("path" in node or "file" in node) and "sha256" in node:
            yield node
        for value in node.values():
            yield from manifest_records(value)
    elif isinstance(node, list):
        for value in node:
            yield from manifest_records(value)


class FrozenSources:
    def __init__(self, root, records, pool):
        self.root = root
        self.pool = pool
        self.records = {row["itemId"]: row for row in records}
        self.by_objective = defaultdict(list)
        self.by_url = defaultdict(set)
        self.by_revision = defaultdict(set)
        self.by_hash = defaultdict(set)
        base = root / "catalog/sources"
        for row in records:
            self.by_objective[row["objectiveId"]].append(row)
        for path in sorted(base.rglob("*")):
            if path.suffix in {".csv", ".html", ".txt"}:
                self.by_hash[hashlib.sha256(path.read_bytes()).hexdigest()].add(path)
                revision = re.search(r"-(\d+)\.txt$", path.name)
                if revision:
                    self.by_revision[revision[1]].add(path)
        for manifest in sorted(base.rglob("FREEZE.json")):
            for row in manifest_records(load(manifest)):
                path = (manifest.parent / row.get("path", row.get("file"))).resolve()
                if path not in self.by_hash.get(row["sha256"], ()):
                    continue
                if row.get("url"):
                    self.by_url[row["url"]].add(path)
        self.starts = {}

    @lru_cache(maxsize=None)
    def content(self, path):
        data = path.read_bytes().decode("utf-8")
        self.starts[path] = [0] + [m.end() for m in re.finditer("\n", data)]
        return data

    def files(self, record):
        url = record["sourceUrl"]
        revision = record["sourceRevision"]
        # A CSV citation identifies both an immutable dictionary commit and its file URL.
        if record["sourceId"].startswith("src-openrussian-"):
            return sorted(self.by_url.get(url, ())) if f"/{revision}/" in url else []
        if revision.isdecimal() and urlsplit(url).scheme == "https":
            return sorted(self.by_revision.get(revision, ()))
        return sorted(self.by_url.get(url, set()) & self.by_hash.get(revision, set()) or
                      self.by_hash.get(revision, ()))

    @lru_cache(maxsize=None)
    def tsv_rows(self, path):
        raw = self.content(path)
        columns = raw.split("\n", 1)[0].rstrip("\r").split("\t")
        rows = defaultdict(list)
        for start in self.starts[path][1:]:
            line_end = raw.find("\n", start)
            line = raw[start:None if line_end == -1 else line_end].rstrip("\r")
            cells = line.split("\t")
            position = start
            spans = {}
            for column, cell in zip(columns, cells):
                spans[column] = position, position + len(cell)
                position += len(cell) + 1
            for word in unique(cells[:2]):
                rows[word].append((start, start + len(line), spans))
        return rows

    @lru_cache(maxsize=None)
    def matches(self, record_id, shipped):
        record = self.records[record_id]
        pattern = re.compile(rf"(?<![\w\u0300-\u036f]){re.escape(shipped)}(?![\w\u0300-\u036f])")
        original = record.get("originalSourceText") or self.pool.get(record.get("originalSourceTextRef"), "")
        for path in self.files(record):
            raw = self.content(path)
            locator = record["sourceRecordId"]
            scopes = []
            if path.suffix == ".csv" and locator.startswith(path.name + ":"):
                headword, _, column = locator.split(":", 1)[1].partition("#")
                for start, end, cells in self.tsv_rows(path).get(headword, ()):
                    if not column:
                        scopes.append((start, end))
                    elif column in cells:
                        scopes.append(cells[column])
            elif line := re.search(r":line-(\d+)$", locator):
                index = int(line[1]) - 1
                starts = self.starts[path]
                if 0 <= index < len(starts):
                    scopes = [(starts[index], starts[index + 1] if index + 1 < len(starts) else len(raw))]
            elif original and original in raw:
                scopes = [(m.start(), m.end()) for m in re.finditer(re.escape(original), raw)]
            else:
                scopes = [(0, len(raw))]
            for start, end in scopes:
                match = pattern.search(raw, start)
                if match and match.end() <= end:
                    first = bisect_right(self.starts[path], match.start())
                    last = bisect_right(self.starts[path], match.end() - 1)
                    lines = str(first) if first == last else f"{first}–{last}"
                    return f"{path.relative_to(self.root)}:{lines}", match[0][:200]
        return None

    def item_records(self, item):
        assessment = item.get("assessment") or {}
        ids = unique([item.get("keyCitation"), *item.get("acceptedAnswerCitations", {}).values(),
                      *assessment.get("answerSourceIds", []), *assessment.get("distractorSourceIds", []),
                      *assessment.get("relationParticipantIds", []),
                      *(ref for refs in item.get("russianFactSources", {}).values() for ref in refs)])
        direct = [self.records[key] for key in ids if key in self.records]
        if item["id"] in self.records:
            direct.insert(0, self.records[item["id"]])
        return direct

    def cite(self, item, text, direct):
        # An explicit typed citation is authoritative for that exact form.
        explicit = item.get("acceptedAnswerCitations", {}).get(text)
        if text == item["answer"]:
            explicit = item.get("keyCitation") or explicit
        if explicit:
            candidates = [self.records[explicit]]
        else:
            # Older items sometimes have no per-option pointers. Require an exact
            # shipped span in a provenance record for the same source and objective.
            shared = [row for row in self.by_objective[item["objectiveId"]]
                      if row["sourceId"] == item["sourceId"] and row["shippedText"] == text]
            candidates = [row for row in direct if text in row["shippedText"]] + shared
        for row in candidates:
            result = self.matches(row["itemId"], text)
            if result:
                location, quote = result
                return row["itemId"], location, quote
        return (explicit or (candidates[0]["itemId"] if candidates else None), None, None)


def code(text):
    # Preserve authored whitespace and Markdown characters in literal blocks.
    fence = "`" * max(3, 1 + max((len(match[0]) for match in re.finditer(r"`+", text)), default=0))
    return f"{fence}text\n{text}\n{fence}"


def inline(text):
    fence = "`" * (1 + max((len(match[0]) for match in re.finditer(r"`+", text)), default=0))
    return f"{fence}{text}{fence}"


def ids(values):
    return ", ".join(inline(value) for value in values) or "None"


def step_links(values):
    return ", ".join(f"[{inline(value)}](#step-{value})" for value in values) or "None"


def put_field(out, label, text):
    if text is None or text == "":
        out.append(f"- {label} — None")
    else:
        out.extend([f"**{label}**", "", code(text), ""])


def placements(unit, items, normalized, examples, references):
    declared = {key for objective in unit["objectives"] for key in objective["checkItemIds"]}
    teaching = []
    patterns = {}
    rows = []
    for session in unit["sessions"]:
        preceding = teaching
        teaching = [
            (index, step["id"], [normalized[value] for _, value in authored_step_fields(step, examples, references)])
            for index, step in enumerate(session["steps"]) if step["kind"] == "TEACH"
        ]
        for index, step in enumerate(session["steps"]):
            for item_id in step.get("itemIds", []):
                if step["kind"] != "CHECK" and item_id not in declared:
                    continue
                if item_id not in patterns:
                    keys = unique(normalized[key] for key in item_keys(items[item_id]))
                    patterns[item_id] = [re.compile(rf"(?<![^\W_]){re.escape(key)}(?![^\W_])", re.I)
                                         for key in keys if key]

                def matches(steps):
                    return [(position, step_id) for position, step_id, fields in steps
                            if any(pattern.search(value) for pattern in patterns[item_id] for value in fields)]

                same = matches(teaching)
                rows.append((item_id, session["id"], step["id"],
                             [identity for position, identity in same if position < index],
                             [identity for position, identity in same if position > index],
                             [identity for _, identity in matches(preceding)]))
    return rows


def write_packet(path, unit, mapping, counts, meta, signals, errors, items, examples, references, sources, normalized):
    number = unit["number"]
    out = [f"# Unit {number:02d} — {unit['title']}", "", f"Source commit (D87c) — `{PIN}`", "",
           f"- Penguin Lesson {mapping['proposedLessonNumber']}, printed pages {mapping['printedPageStart']}–{mapping['printedPageEnd']}. "
           f"Mapping `{mapping['id']}` · `{mapping['status']}`.",
           f"- A2-23 — {counts['checkedItems']} checked, {counts['typedRequiredChecks']} of "
           f"{counts['requiredChecks']} required checks typed ({typed_percent(counts)}).",
           f"- Verified clips — {counts['verifiedAudioClips']}. Bound dictation — {counts['boundDictationItems']}.",
           f"- Unit content digest — `{meta['digest']}`.", "", "### Objectives", ""]
    for objective in unit["objectives"]:
        out.append(f"- `{objective['id']}` — {objective['title']}")
    out.append("")
    put_field(out, "Unit mapping note", unit["mappingNote"])
    out.extend(["", "## 2. Sessions", ""])
    encountered = defaultdict(list)
    references_used = []
    for session in unit["sessions"]:
        out.extend([f"### {session['title']}", "", f"Session `{session['id']}`", ""])
        for position, step in enumerate(session["steps"]):
            out.extend([f'<a id="step-{step["id"]}"></a>', "", f"#### {step['title']}", "",
                        f"`{step['id']}` · `{step['kind']}`", ""])
            for label, value in authored_step_fields(step, examples, references):
                if label == "Title":
                    continue
                prefix = {"Book work": "Book work: ", "Companion": "Companion: ", "Unavailable reason": "Unavailable: "}.get(label, "")
                if label == "Dominant action" and position == len(session["steps"]) - 1:
                    put_field(out, "Final action on the normal route", "Finish session")
                else:
                    put_field(out, label, prefix + value if value else value)
            step_items = step.get("itemIds", [])
            out.extend([f"- Item IDs — {ids(step_items)}", ""])
            for item_id in step_items:
                encountered[item_id].append((session["id"], step))
            references_used.extend(step.get("referenceIds", []))
    if references_used:
        out.extend(["### Linked reference entries", ""])
        for ref_id in unique(references_used):
            reference = references[ref_id]
            out.extend([f"#### {reference['title']}", "", f"`{ref_id}`", ""])
            put_field(out, "Summary", reference["summary"])
            put_field(out, "Detail", reference["detail"])

    out.extend(["## 3. Items in lesson order", "",
                "Items appear at their first authored step. Every encounter is listed. Choices use authored order, and the app can permute them.", ""])
    unplaced = []
    for objective in unit["objectives"]:
        for item_id in objective["checkItemIds"]:
            if item_id not in encountered:
                encountered[item_id] = []
                unplaced.append(item_id)
    objective_ids = {objective["id"] for objective in unit["objectives"]}
    for item_id, item in items.items():
        if item["objectiveId"] in objective_ids and item_id not in encountered:
            encountered[item_id] = []
    missing_sources = 0
    for item_id, encounters in encountered.items():
        item = items[item_id]
        out.extend([f"### {item_id}", "", f"- Kind — `{item['kind']}`. Objective — `{item['objectiveId']}`.",
                    f"- Encounters — {step_links([step['id'] for _, step in encounters]) if encounters else 'Retained in the pack without an authored session placement'}.", ""])
        put_field(out, "Prompt", item["prompt"])
        role = item.get("promptLetterRole", "CUE")
        put_field(out, "Cue" if role == "CUE" else f"{role} (provenance field)", item.get("promptLetter"))
        texts = [item["prompt"], item.get("promptLetter") or ""]
        if item["options"]:
            for position, option in enumerate(item["options"], 1):
                put_field(out, f"Option {position}", option)
                rationales = item.get("distractorRationales", [])
                rationale = rationales[position - 1] if position <= len(rationales) else None
                put_field(out, f"Rationale {position}", rationale)
                texts.extend([option, rationale or ""])
        else:
            out.append("- Options — None")
        put_field(out, "Key", item["answer"])
        keys = item_keys(item)
        variants = [key for key in keys if key != item["answer"]]
        if variants:
            for index, variant in enumerate(variants, 1):
                put_field(out, f"Accepted variant {index}", variant)
        else:
            out.append("- Accepted variants — None listed")
        put_field(out, "Feedback", item["feedback"])
        if item.get("dictationAudioAssetId"):
            out.append(f"- Dictation clip — `{item['dictationAudioAssetId']}`")
        links = unique(step["remediationStepId"] for _, step in encounters if step.get("remediationStepId"))
        objective_links = next(o["remediationStepIds"] for o in unit["objectives"] if o["id"] == item["objectiveId"])
        out.extend([f"- Step remediation — {step_links(links)}", f"- Objective remediation — {step_links(objective_links)}"])
        direct = sources.item_records(item)
        out.extend([f"- Explicit provenance record IDs — {ids([row['itemId'] for row in direct])}",
                    f"- Item source ID — `{item['sourceId']}`", "", "#### Russian source spans", ""])
        spans = unique(span for text in texts + keys + [item["feedback"]] for span in russian_spans(text))
        for span in spans:
            record_id, location, quote = sources.cite(item, span, direct)
            if location:
                out.extend([f"- {inline(record_id)} · {inline(location)}", "", code(quote), ""])
                if len(span) > 200:
                    out.extend(["  Source quote capped at 200 characters.", ""])
            else:
                missing_sources += 1
                out.extend([f"- SOURCE NOT FOUND · Record {inline(record_id) if record_id else 'unlinked'}", "", code(span), ""])
        if not spans:
            out.extend(["No Cyrillic spans in the item fields.", ""])

    rows = placements(unit, items, normalized, examples, references)
    counts_review = sum(bool(previous) for _, _, _, _, _, previous in rows)
    out.extend(["## 4. A2-24 placement", "",
                "Matches use the validator’s normalized whole-key comparison against authored teaching fields. "
                "Same-session matches are split by whether the teaching precedes or follows the check. "
                "Previous-session matches require D88a review.", "",
                "| Check | Session | Step | Same session before check | Same session after check | Previous session | Review |",
                "| --- | --- | --- | --- | --- | --- | --- |"])
    for item_id, session_id, step_id, before, after, previous in rows:
        out.append(f"| `{item_id}` | `{session_id}` | {step_links([step_id])} | {step_links(before)} | "
                   f"{step_links(after)} | {step_links(previous)} | {'D88a REVIEW' if previous else '—'} |")
    placed_ids = {row[0] for row in rows}
    for item_id in unplaced:
        if item_id not in placed_ids:
            out.append(f"| `{item_id}` | Unplaced | — | — | — | — | — |")
    out.extend(["", f"D88a REVIEW rows — {counts_review}.", "", "## 5. Coursework and review", ""])
    binder = unit.get("binderTask")
    out.extend(["### Binder task", ""])
    if binder:
        out.extend([f"`{binder['id']}` · Objectives {ids(binder['objectiveIds'])}", ""])
        put_field(out, "Prompt", binder["prompt"])
        put_field(out, "Model answer", binder.get("modelAnswer"))
    else:
        out.extend(["None.", ""])
    tutor = unit.get("tutorTask")
    out.extend(["### Tutor task", ""])
    if tutor:
        out.extend([f"`{tutor['id']}`", ""])
        put_field(out, "Bring", tutor["bring"])
    else:
        out.extend(["None.", ""])
    out.extend(["### Unit-test plan", "", f"Item IDs in plan order — {ids(meta['tests'])}.", "",
                "### Due cumulative review", ""])
    if meta.get("policy"):
        out.extend([f"Policy `{meta['policy']}`. These are the declared candidate items in pool order. "
                    "The runtime assignment depends on the learner’s eligible teaching, answers, and recent review history.", "",
                    "| Role | Prior objective | Skill | Remediation | Candidate item |",
                    "| --- | --- | --- | --- | --- |"])
        for role, objective, skill, remediation, item_id in meta["review"]:
            assert item_id in items
            out.append(f"| {role} | `{objective}` | `{skill}` | {ids([remediation] if remediation else [])} | `{item_id}` |")
    else:
        out.append("No declared due cumulative-review policy.")
    out.extend(["", "## 6. Validator and design diagnostics", ""])
    if errors:
        out.extend(["Validator errors from the pinned pack (the runtime reports errors as strings).", ""])
        for error in errors:
            put_field(out, "Validator", error)
    else:
        out.extend(["Production validator passed the pinned pack.", ""])
    if not signals:
        out.append("No unit or cross-unit design-diagnostic signals.")
    for signal in signals:
        scope = "Cross-unit · " if signal.get("unit") is None else ""
        out.append(f"- {scope}{signal['kind']} · `{signal['rule']}` · {ids(signal['entityIds'])} · "
                   f"`{signal['field']}` · Teaching steps {ids(signal['relatedStepIds'])} — {signal['explanation']}")
    document = "\n".join(out) + "\n"
    path.write_bytes(document.encode())
    return counts_review, document.count("\n"), missing_sources


def russian_spans(text):
    # Keep a wholly Russian form or sentence intact, including its punctuation.
    # For mixed prose record each maximal Cyrillic span separately.
    spans = RUSSIAN_SPAN.findall(text)
    if spans and not any(character.isalpha() for character in RUSSIAN_SPAN.sub("", text)):
        return [text.strip()]
    return spans


def signals_by_unit(units, items, signals):
    owners = {}
    for unit in units:
        n = unit["number"]
        owners[unit["id"]] = n
        for objective in unit["objectives"]:
            owners[objective["id"]] = n
        for session in unit["sessions"]:
            owners[session["id"]] = n
            for step in session["steps"]:
                owners[step["id"]] = n
    for item in items.values():
        owners[item["id"]] = owners[item["objectiveId"]]
    grouped = defaultdict(list)
    for signal in signals:
        if signal.get("unit") is not None:
            numbers = [signal["unit"]]
        else:
            numbers = sorted({owners[identity] for identity in signal["entityIds"] + signal["relatedStepIds"]
                              if identity in owners})
            if not numbers:
                numbers = [unit["number"] for unit in units]
        for number in numbers:
            grouped[number].append(signal)
    return grouped


def typed_percent(counts):
    total = counts["requiredChecks"]
    return f"{100 * counts['typedRequiredChecks'] / total:.2f}%" if total else "N/A"


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source", type=Path, required=True, help="Android checkout with the pinned source tree")
    parser.add_argument("--output", type=Path, default=Path(__file__).resolve().parent)
    args = parser.parse_args()
    source = args.source.resolve()
    run("git", "cat-file", "-e", PIN + "^{commit}", cwd=source)
    if any(run(*command, cwd=source).strip() for command in (
        ("git", "diff", "--name-only", PIN),
        ("git", "ls-files", "--others", "--exclude-standard", "--", "app", "catalog", "gradle"),
    )):
        raise SystemExit(f"Source checkout must match the clean tree at {PIN}.")
    pack = load(source / PACK)
    units = pack["units"]
    assert [unit["number"] for unit in units] == list(range(1, 31))
    items = records_by_id(pack["items"])
    examples = records_by_id(pack["examples"])
    references = records_by_id(pack["references"])
    fields = unique(
        [key for item in items.values() for key in item_keys(item)] +
        [value for unit in units for session in unit["sessions"] for step in session["steps"]
         if step["kind"] == "TEACH" for _, value in authored_step_fields(step, examples, references)]
    )
    with TemporaryDirectory(prefix="t21-gradle-") as directory:
        log = Path(directory) / "compile.log"
        with log.open("wb") as output:
            result = subprocess.run([str(source / "gradlew"), ":app:compileDebugKotlin", "--quiet"],
                                    cwd=source, stdout=output, stderr=subprocess.STDOUT)
        if result.returncode:
            import sys
            sys.stderr.write("\n".join(log.read_text(errors="replace").splitlines()[-18:]) + "\n")
            raise SystemExit(result.returncode)
    metadata, design, errors, normalized = load_metadata(source, fields)
    by_number = {row["unit"]: row for row in design["unitAssessments"]}
    mappings = {row["unitNumber"]: row for row in pack["ownedEditionMappings"]}
    assert set(metadata) == set(by_number) == set(mappings) == set(range(1, 31))
    sources = FrozenSources(source, pack["provenanceRecords"], pack.get("sourceTextPool", {}))
    unit_signals = signals_by_unit(units, items, design["signals"])
    args.output.mkdir(parents=True, exist_ok=True)
    index = ["# T21 curriculum review packets", "", f"Source commit (D87c) — `{PIN}`", "",
             "A2-23 typed percentages use the required-check denominator. D88a counts check placements with at least one "
             "matching teaching step in the preceding session. Source matches are literal in the recorded frozen files; "
             "apostrophe stress, changed ё, and interrupted markup can produce SOURCE NOT FOUND. "
             "The packets capture authored content fields and linked references. The app supplies shared controls and status messages at runtime.", "",
             "## Six review blocks", ""]
    for block in range(1, 7):
        first, last = 5 * block - 4, 5 * block
        index.append(f"- Block {block} · Units {first:02d}–{last:02d} — " +
                     " · ".join(f"[{n:02d}](unit-{n:02d}.md)" for n in range(first, last + 1)))
    index.extend(["", "## Unit inventory", "",
                  "| Unit | Checked | Required | Typed required | Typed % | D88a REVIEW | SOURCE NOT FOUND | Packet lines |",
                  "| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |"])
    total_review = total_missing = 0
    for unit in units:
        n = unit["number"]
        packet = f"unit-{n:02d}.md"
        counts = by_number[n]
        meta = metadata[n]
        assert DIGEST.fullmatch(meta["digest"]) and set(meta["tests"]) <= items.keys()
        flagged, lines, missing = write_packet(args.output / packet, unit, mappings[n], counts, meta,
                                               unit_signals[n], errors, items, examples, references, sources, normalized)
        total_review += flagged
        total_missing += missing
        index.append(f"| [{n:02d}]({packet}) | {counts['checkedItems']} | {counts['requiredChecks']} | "
                     f"{counts['typedRequiredChecks']} | {typed_percent(counts)} | {flagged} | {missing} | {lines} |")
    structural = sum(signal["kind"] == "STRUCTURAL_ERROR" for signal in design["signals"])
    index.extend(["", f"Production validator errors — {len(errors)}. "
                  f"Design diagnostics — {structural} structural errors and {len(design['signals']) - structural} review signals."])
    (args.output / "INDEX.md").write_bytes(("\n".join(index) + "\n").encode())
    print(f"30 packets. Validator errors: {len(errors)}. Design signals: {len(design['signals'])}. "
          f"D88a rows: {total_review}. Unlocated Russian spans: {total_missing}.")


if __name__ == "__main__":
    main()
