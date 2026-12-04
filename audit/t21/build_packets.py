#!/usr/bin/env python3
"""Build T21 packets at dd0ead9bd5a68990fe31f35cbee1b0706c538c74.

Run with Python 3.10+, JDK 21, and the Android Gradle environment:
  python3 audit/t21/build_packets.py --source /path/to/pinned/checkout
A clean source checkout at the pin (or an identical tree) is required. The
generator compiles main and test-scope Kotlin classes only and never runs a test task. It writes
the reports beside this script unless --output is supplied.
"""

import argparse
import base64
from bisect import bisect_right
from collections import defaultdict
from functools import lru_cache
import hashlib
import html
import json
import os
from pathlib import Path
import re
import subprocess
from difflib import SequenceMatcher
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
import java.util.LinkedHashMap;
import java.util.Arrays;
import java.util.stream.Collectors;
import java.text.Normalizer;
import java.lang.reflect.Method;
import dev.russiancompanion.v2.curriculum.*;

class PacketMetadata {
    static final V2Validator validator = V2Validator.INSTANCE;
    static final BatchARemainingSources retained = BatchARemainingSources.INSTANCE;
    static final Method openRussian = method(V2Validator.class, "openRussianStress", String.class);
    static final Method fold = method(V2Validator.class, "foldGoverned", String.class);
    static final Method wikiEmphasis = method(V2Validator.class, "formatWikibooksEmphasis", String.class);
    static final Method keyExactly = method(V2Validator.class, "keyDisplayedExactly",
        V2ProvenanceRecord.class, V2CheckItem.class, String.class);

    static Method method(Class<?> type, String name, Class<?>... args) {
        try {
            var result = type.getDeclaredMethod(name, args);
            result.setAccessible(true);
            return result;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    static String decode(String text) {
        return new String(Base64.getDecoder().decode(text), java.nio.charset.StandardCharsets.UTF_8);
    }

    static String nfc(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFC);
    }

    static LinkedHashMap<String, String> views(String raw, String transformation) throws Exception {
        var result = new LinkedHashMap<String, String>();
        result.put("literal", raw);
        result.put("OpenRussian stress apostrophe", (String) openRussian.invoke(validator, raw));
        result.put("Wikibooks emphasis", (String) wikiEmphasis.invoke(validator, raw));
        result.put("unfoldWikiLabels", validator.unfoldWikiLabels$app(raw));
        if (raw.indexOf('<') >= 0) result.put("htmlVisible", retained.htmlVisible(raw));
        if (transformation.equals("wiktionary template selection")) {
            result.put("unfoldWiktionary", retained.unfoldWiktionary(raw));
        }
        if (transformation.equals("wikimedia emphasis formatting")) {
            result.put("Wikimedia emphasis + unfoldWikiLabels + htmlVisible",
                retained.htmlVisible(validator.unfoldWikiLabels$app(raw.replace("'''", "").replace("''", ""))));
        }
        return result;
    }

    static String matchView(String raw, String text, V2ProvenanceRecord record, boolean typed,
                            Method normalized, Object test) throws Exception {
        var views = views(raw, record.getTransformation());
        for (var entry : views.entrySet()) {
            String label = entry.getKey();
            String view = entry.getValue();
            if (validator.containsWhole$app(view, text)) return label;
            if (validator.containsWhole$app(nfc(view), nfc(text))) return label + " + NFC";
        }
        if (!typed && text.indexOf('\u0301') < 0 && text.indexOf('\'') < 0 && validator.displayedInFrozen$app(record)) {
            for (var entry : views.entrySet()) {
                // Restrict the intake fallback to unmarked text on validated records. Fold
                // stress in the validator's display view, preserving word boundaries and ё.
                String view = (String) normalized.invoke(test, nfc(entry.getValue()));
                String governed = (String) fold.invoke(validator, nfc(entry.getValue()));
                if (validator.containsWhole$app(view, text)
                    && validator.containsWhole$app(governed, (String) fold.invoke(validator, text))) {
                    return entry.getKey() + " + normalized()";
                }
            }
        }
        return null;
    }

    static void checkSources(V2CurriculumPack pack, Path requests) throws Exception {
        var testClass = Class.forName("dev.russiancompanion.v2.Units1620SourceIntakeTest");
        var test = testClass.getConstructor().newInstance();
        var normalized = method(testClass, "normalized", String.class);
        var records = pack.getProvenanceRecords().stream().collect(
            Collectors.toMap(V2ProvenanceRecord::getItemId, r -> r));
        var items = pack.getItems().stream().collect(Collectors.toMap(V2CheckItem::getId, i -> i));
        for (var line : Files.readAllLines(requests)) {
            var row = line.split("\t", -1);
            var record = records.get(decode(row[0]));
            var item = items.get(decode(row[1]));
            var text = decode(row[2]);
            var raw = decode(row[3]);
            var result = "-";
            var original = record.getOriginalSourceText();
            boolean extractedPage = record.getTransformation().equals("readyrussian text extraction") && !raw.equals(original);
            String visiblePage = extractedPage ? retained.htmlVisible(raw) : raw;
            if (validator.isFrozenSourceRecord$app(pack, record)
                && validator.containsWhole$app(record.getShippedText(), text)
                && (item == null || (Boolean) keyExactly.invoke(validator, record, item, text))
                && (!extractedPage || Arrays.stream(original.split("\n\n"))
                    .filter(piece -> !piece.isBlank()).allMatch(visiblePage::contains))) {
                var lines = raw.split("\n", -1);
                for (int n = 0; n < lines.length; n++) {
                    if (extractedPage) {
                        var visibleLine = retained.htmlVisible(lines[n]).strip();
                        if (visibleLine.isEmpty() || !(original.contains(visibleLine) || visibleLine.contains(original))) continue;
                    }
                    var how = matchView(lines[n], text, record, item != null, normalized, test);
                    if (how != null) {
                        result = n + "\t" + n + "\t" + how;
                        break;
                    }
                }
                if (result.equals("-") && !extractedPage) {
                    var how = matchView(raw, text, record, item != null, normalized, test);
                    if (how != null) result = "0\t" + (lines.length - 1) + "\t" + how;
                }
                if (result.equals("-") && item != null && raw.equals(original)) {
                    result = "0\t" + (lines.length - 1) + "\tkeyDisplayedExactly";
                }
            }
            System.out.println("SOURCE\t" + result);
        }
    }

    public static void main(String[] args) throws Exception {
        var root = new File(args[0]);
        var input = new File(root, "app/src/main/assets/content/v2-curriculum.json");
        var pack = V2PackLoader.INSTANCE.parse(Files.readString(input.toPath()));
        checkSources(pack, Path.of(args[2]));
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


def load_metadata(source, fields, requests):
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
            ("junit", "junit", "4.13.2"),
            ("org.jetbrains.kotlinx", "kotlinx-serialization-core-jvm", "1.11.0"),
            ("org.jetbrains.kotlinx", "kotlinx-serialization-json-jvm", "1.11.0"),
        )
    ]
    classes = source / "app/build/intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes"
    test_classes = source / "app/build/intermediates/built_in_kotlinc/debugUnitTest/compileDebugUnitTestKotlin/classes"
    classpath = os.pathsep.join(map(str, [classes, test_classes, platforms[-1], *libs]))
    with TemporaryDirectory(prefix="t21-") as directory:
        work = Path(directory)
        bridge = work / "PacketMetadata.java"
        bridge.write_text(BRIDGE, encoding="utf-8")
        field_file = work / "fields.base64"
        field_file.write_bytes(b"".join(base64.b64encode(value.encode()) + b"\n" for value in fields))
        request_file = work / "sources.tsv"
        with request_file.open("wb") as stream:
            for request in requests:
                stream.write(b"\t".join(base64.b64encode(field.encode()) for field in request) + b"\n")
        raw = run(java, "-Xmx1600m", "-cp", classpath, str(bridge), str(source), str(field_file),
                  str(request_file), cwd=source, text=True)
        report_path = work / "design.json"
        run(java, "-Xmx1600m", "-cp", classpath, "dev.russiancompanion.v2.curriculum.CurriculumDesignCliKt",
            "--input", str(source / PACK), "--output", str(report_path), cwd=source)
        report = load(report_path)
        assert report["rawInputSha256"] == hashlib.sha256((source / PACK).read_bytes()).hexdigest()
    metadata = defaultdict(lambda: {"tests": [], "review": []})
    normalized, errors, matches = [], [], []
    valid = False
    for line in raw.splitlines():
        kind, number, *values = line.split("\t")
        if kind == "SOURCE":
            matches.append(None if number == "-" else (int(number), int(values[0]), values[1]))
        elif kind == "VALID":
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
    assert len(matches) == len(requests)
    return metadata, report["report"], errors, dict(zip(fields, normalized)), dict(zip(requests, matches))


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
    def __init__(self, root, records, pool, units):
        self.root = root
        self.pool = pool
        self.records = {row["itemId"]: row for row in records}
        self.by_objective = defaultdict(list)
        self.by_unit = defaultdict(list)
        self.objective_unit = {obj["id"]: unit["number"] for unit in units for obj in unit["objectives"]}
        self.matches = {}
        self.by_url = defaultdict(set)
        self.by_revision = defaultdict(set)
        self.by_hash = defaultdict(set)
        base = root / "catalog/sources"
        for row in records:
            self.by_objective[row["objectiveId"]].append(row)
            self.by_unit[row["unitNumber"]].append(row)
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
    def scopes(self, record_id):
        record = self.records[record_id]
        locator = record["sourceRecordId"]
        original = record.get("originalSourceText") or self.pool.get(record.get("originalSourceTextRef"), "")
        found = []
        for path in self.files(record):
            raw = self.content(path)
            bounds = []
            if path.suffix == ".csv" and locator.startswith(path.name + ":"):
                headword, _, column = locator.split(":", 1)[1].partition("#")
                for start, end, cells in self.tsv_rows(path).get(headword, ()):
                    if not column:
                        bounds.append((start, end))
                    elif column in cells:
                        bounds.append(cells[column])
            elif line := re.search(r":line-(\d+)$", locator):
                index = int(line[1]) - 1
                starts = self.starts[path]
                if 0 <= index < len(starts):
                    bounds = [(starts[index], starts[index + 1] if index + 1 < len(starts) else len(raw))]
            elif original and original in raw:
                bounds = [(m.start(), m.end()) for m in re.finditer(re.escape(original), raw)]
            # ReadyRussian extraction records point to visible paragraphs. The bridge
            # separately confirms the original pieces in htmlVisible(the pinned page).
            elif record["transformation"] == "readyrussian text extraction":
                bounds = [(0, len(raw))]
            for start, end in bounds:
                found.append((path, bisect_right(self.starts[path], start), raw[start:end].rstrip("\r\n")))
        return found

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

    def candidates(self, item, text, direct):
        explicit = item.get("acceptedAnswerCitations", {}).get(text)
        if text == item["answer"]:
            explicit = item.get("keyCitation") or explicit
        if explicit:
            return [self.records[explicit]], item["id"]
        by_scope = self.by_unit[self.objective_unit[item["objectiveId"]]]
        # Unit-scoped whole coverage is a validator binding. The JVM checks
        # the boundaries and frozen-source eligibility on every candidate.
        matched = [row["itemId"] for row in [*direct, *by_scope] if text in row["shippedText"] and self.files(row)]
        return [self.records[identity] for identity in unique(matched)], ""

    def item_requests(self, item):
        direct = self.item_records(item)
        for text in item_spans(item):
            candidates, typed = self.candidates(item, text, direct)
            for record in candidates:
                for _, _, raw in self.scopes(record["itemId"]):
                    yield record["itemId"], typed, text, raw

    def cite(self, item, text, direct):
        closest = []
        candidates, typed = self.candidates(item, text, direct)
        for record in candidates:
            for path, line, raw in self.scopes(record["itemId"]):
                result = self.matches[record["itemId"], typed, text, raw]
                if result:
                    first, last, method = result
                    quote = excerpt("\n".join(raw.split("\n")[first:last+1]), text)
                    return (record["itemId"], self.location(path, line+first, line+last), quote,
                            f"{record['transformation']} · {method}")
                closest.append((record["itemId"], path, line, raw))
            if not self.scopes(record["itemId"]):
                for path in self.files(record):
                    closest.append((record["itemId"], path, 1, self.content(path)))
        if not closest:
            # These are the item's explicitly recorded sources. A nearest line is
            # informational and cannot turn an unlinked span into a MATCH.
            fallback = [row for row in direct if self.files(row)]
            if not fallback:
                fallback = [row for row in self.by_objective[item["objectiveId"]]
                            if row["sourceId"] == item["sourceId"] and self.files(row)]
            closest = [(row["itemId"], path, first, raw)
                       for row in fallback for path, first, raw in self.scopes(row["itemId"])]
            if not closest:
                paths = {}
                for row in fallback:
                    for path in self.files(row):
                        paths.setdefault(path, row["itemId"] if row in direct else None)
                closest = [(identity, path, 1, self.content(path)) for path, identity in paths.items()]
        if closest:
            identity, path, line, quote = closest_line(closest, text)
            return identity, self.location(path, line, line), quote, None
        return None, None, None, None

    def location(self, path, first, last):
        line = str(first) if first == last else f"{first}–{last}"
        return f"{path.relative_to(self.root)}:{line}"


def excerpt(raw, text):
    if len(raw) <= 200:
        return raw
    match = SequenceMatcher(None, text, raw, autojunk=False).find_longest_match()
    start = max(0, min(len(raw) - 200, match.b - 45))
    return raw[start:start+200]


def closest_line(candidates, text):
    # Similarity is used exclusively to annotate NOT FOUND entries.
    words = set(RUSSIAN_SPAN.findall(text.casefold()))
    ranked = []
    terms = text.casefold().split()
    for record, path, first, raw in candidates:
        lines = [(index, line) for index, line in enumerate(raw.split("\n")) if line.strip()]
        best_line = max(lines or [(0, "")], key=lambda row: (
            sum(word in row[1].casefold() for word in words),
            sum(term in row[1].casefold() for term in terms),
            -abs(len(row[1]) - len(text)), -row[0]))
        similarity = SequenceMatcher(None, text, best_line[1], autojunk=False).ratio()
        ranked.append((similarity, record, path, first + best_line[0], excerpt(best_line[1], text)))
    return max(ranked, key=lambda row: row[0])[1:]


def item_spans(item):
    fields = [item["prompt"], item.get("promptLetter") or "", *item["options"],
              *item.get("distractorRationales", []), *item_keys(item), item["feedback"]]
    return unique(span for text in fields for span in russian_spans(text))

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


def write_packet(path, unit, mapping, counts, meta, signals, errors, items, examples, references, sources, normalized, statuses, misses):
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
        if item["options"]:
            for position, option in enumerate(item["options"], 1):
                put_field(out, f"Option {position}", option)
                rationales = item.get("distractorRationales", [])
                rationale = rationales[position - 1] if position <= len(rationales) else None
                put_field(out, f"Rationale {position}", rationale)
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
        spans = item_spans(item)
        evidence = [sources.cite(item, span, direct) for span in spans]
        for span, (record_id, location, quote, method) in zip(spans, evidence):
            if method:
                out.extend([f"- MATCH · {inline(record_id)} · {inline(location)} · {method}", "",
                            code(quote), ""])
            else:
                missing_sources += 1
                label = inline(record_id) if record_id else "unlinked"
                out.extend([f"- SOURCE NOT FOUND · Record {label}", "", code(span), ""])
                misses.append((item_id, span, record_id, item["sourceId"], location, quote))
        statuses[item_id] = "MATCH" if all(row[3] for row in evidence) else "NOT FOUND"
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


def one_line(text):
    # HTML line breaks preserve internal breaks without making an option
    # rationale occupy multiple physical lines in the digest.
    return html.escape(text, quote=False).replace("\r\n", "\n").replace("\n", "<br>")


def put_compact(out, label, value):
    if value is not None and value != "":
        out.append(f"- **{label}** — {one_line(value)}")


def compact_item(out, item, status, trim):
    out.append(f"- **{item['id']}** · `{item['kind']}` · {status}")
    put_compact(out, "Prompt", item["prompt"])
    if item.get("promptLetterRole", "CUE") == "CUE":
        put_compact(out, "Cue", item.get("promptLetter"))
    rationales = item.get("distractorRationales", [])
    for index, option in enumerate(item["options"]):
        rationale = rationales[index] if index < len(rationales) else ""
        if trim:
            rationale = rationale[:160]
        out.append(f"  - **Option {index+1}** — {one_line(option)} · **Rationale** — "
                   f"{one_line(rationale) if rationale else 'None stored'}")
    put_compact(out, "Key", item["answer"])
    for variant in item_keys(item):
        if variant != item["answer"]:
            put_compact(out, "Accepted variant", variant)
    put_compact(out, "Feedback", item["feedback"])


def write_digest(path, unit, mapping, counts, meta, signals, items, examples, references, normalized, statuses):
    def render(trim):
        out = [f"# Unit {unit['number']:02d} — {unit['title']}", "", f"Source commit (D87c) — `{PIN}`", "",
               f"- Penguin Lesson {mapping['proposedLessonNumber']}, printed pages {mapping['printedPageStart']}–{mapping['printedPageEnd']} · `{mapping['status']}`.",
               f"- A2-23 — {counts['checkedItems']} checked, {counts['typedRequiredChecks']} of "
               f"{counts['requiredChecks']} required typed ({typed_percent(counts)})."]
        for objective in unit["objectives"]:
            out.append(f"- `{objective['id']}` — {objective['title']}")
        if trim:
            out.append("- Option rationales are capped at 160 characters in this digest.")
        seen = set()
        for session in unit["sessions"]:
            out.extend(["", f"## {session['title']} · `{session['id']}`", ""])
            for position, step in enumerate(session["steps"]):
                out.append(f"### {step['title']} · `{step['id']}` · `{step['kind']}`")
                for label, value in authored_step_fields(step, examples, references):
                    if label == "Title":
                        continue
                    if label == "Dominant action" and position == len(session["steps"]) - 1:
                        value = "Finish session"
                    prefix = {"Book work": "Book work: ", "Companion": "Companion: ",
                              "Unavailable reason": "Unavailable: "}.get(label, "")
                    put_compact(out, label, prefix + value if value else value)
                for item_id in step.get("itemIds", []):
                    compact_item(out, items[item_id], statuses[item_id], trim)
                    seen.add(item_id)
        unplaced = [i for i in statuses if i not in seen]
        if unplaced:
            out.extend(["## Items without an authored session placement", ""])
            for item_id in unplaced:
                compact_item(out, items[item_id], statuses[item_id], trim)
        out.extend(["", "## A2-24 placement", "",
                    "| Check | Session | Step | Same session before | Same session after | Previous session | Review |",
                    "| --- | --- | --- | --- | --- | --- | --- |"])
        for item_id, session, step, before, after, previous in placements(unit, items, normalized, examples, references):
            review = "D88a REVIEW" if previous else "—"
            out.append(f"| `{item_id}` | `{session}` | `{step}` | {ids(before)} | {ids(after)} | {ids(previous)} | {review} |")
        out.extend(["", "## Design diagnostics", ""])
        for signal in signals:
            out.append(f"- {signal['kind']} · `{signal['rule']}` · {ids(signal['entityIds'])} · "
                       f"`{signal['field']}` · {ids(signal['relatedStepIds'])} — {one_line(signal['explanation'])}")
        if not signals:
            out.append("None.")
        out.extend(["", "## Binder, tutor, and unit test", ""])
        binder = unit.get("binderTask")
        tutor = unit.get("tutorTask")
        if binder:
            put_compact(out, f"Binder prompt · `{binder['id']}`", binder["prompt"])
            put_compact(out, "Binder model answer", binder.get("modelAnswer"))
        if tutor:
            put_compact(out, f"Tutor task · `{tutor['id']}`", tutor["bring"])
        out.append(f"- Unit-test item IDs — {ids(meta['tests'])}.")
        return "\n".join(out) + "\n"

    document = render(False)
    if document.count("\n") > 1200:
        document = render(True)
    lines = document.count("\n")
    if lines > 1200:
        raise ValueError(f"{path.name} exceeds the 1,200-line limit: {lines}")
    path.write_bytes(document.encode())
    return lines


def write_misses(path, misses):
    out = ["# T21 source matches still open", "", f"Source commit (D87c) — `{PIN}`", "",
           f"{len(misses)} item spans marked SOURCE NOT FOUND.", "",
           "Closest lines are pointers for review. The text may differ in punctuation, stress, or spelling. "
           "Where a physical file cannot be bound to the item's citation, the record or source ID is listed.", ""]
    for item, span, record, source, location, quote in misses:
        out.extend([f"## {item}", "", f"- Recorded source — {inline(location) if location else inline(source) + ' (no bound frozen file)'}",
                    f"- Provenance record — {inline(record) if record else 'unlinked'}", ""])
        put_field(out, "Shipped text", span)
        put_field(out, "Closest line excerpt", quote)
    path.write_bytes(("\n".join(out) + "\n").encode())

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
            result = subprocess.run([str(source / "gradlew"), ":app:compileDebugUnitTestKotlin", "--quiet"],
                                    cwd=source, stdout=output, stderr=subprocess.STDOUT)
        if result.returncode:
            import sys
            sys.stderr.write("\n".join(log.read_text(errors="replace").splitlines()[-18:]) + "\n")
            raise SystemExit(result.returncode)
    sources = FrozenSources(source, pack["provenanceRecords"], pack.get("sourceTextPool", {}), units)
    requests = unique(request for item in items.values() for request in sources.item_requests(item))
    metadata, design, errors, normalized, sources.matches = load_metadata(source, fields, requests)
    by_number = {row["unit"]: row for row in design["unitAssessments"]}
    mappings = {row["unitNumber"]: row for row in pack["ownedEditionMappings"]}
    assert set(metadata) == set(by_number) == set(mappings) == set(range(1, 31))
    unit_signals = signals_by_unit(units, items, design["signals"])
    args.output.mkdir(parents=True, exist_ok=True)
    misses = []
    index = ["# T21 curriculum review packets", "", f"Source commit (D87c) — `{PIN}`", "",
             "A2-23 typed percentages use the required-check denominator. D88a counts check placements with at least one "
             "matching teaching step in the preceding session. Source matches use the pinned validator’s display rules and the source-intake helper in recorded frozen files. "
             "The packets capture authored content fields and linked references. The app supplies shared controls and status messages at runtime.", "",
             "## Six review blocks", ""]
    for block in range(1, 7):
        first, last = 5 * block - 4, 5 * block
        index.append(f"- Block {block} · Units {first:02d}–{last:02d} — " +
                     " · ".join(f"[{n:02d}](unit-{n:02d}.md)" for n in range(first, last + 1)))
    index.extend(["", "## Unit inventory", "",
                  "| Unit | Checked | Required | Typed required | Typed % | D88a REVIEW | SOURCE NOT FOUND | Packet lines | Digest lines |",
                  "| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |"])
    total_review = total_missing = 0
    for unit in units:
        n = unit["number"]
        packet = f"unit-{n:02d}.md"
        counts = by_number[n]
        meta = metadata[n]
        assert DIGEST.fullmatch(meta["digest"]) and set(meta["tests"]) <= items.keys()
        statuses = {}
        flagged, lines, missing = write_packet(args.output / packet, unit, mappings[n], counts, meta,
                                               unit_signals[n], errors, items, examples, references, sources, normalized, statuses, misses)
        digest = f"digest-{n:02d}.md"
        digest_lines = write_digest(args.output / digest, unit, mappings[n], counts, meta, unit_signals[n],
                                    items, examples, references, normalized, statuses)
        total_review += flagged
        total_missing += missing
        index.append(f"| [{n:02d}]({packet}) | {counts['checkedItems']} | {counts['requiredChecks']} | "
                     f"{counts['typedRequiredChecks']} | {typed_percent(counts)} | {flagged} | {missing} | {lines} | [{digest_lines}]({digest}) |")
    write_misses(args.output / "SOURCE-NOT-FOUND.md", misses)
    assert total_missing == len(misses)
    structural = sum(signal["kind"] == "STRUCTURAL_ERROR" for signal in design["signals"])
    index.extend(["", f"Production validator errors — {len(errors)}. "
                  f"Design diagnostics — {structural} structural errors and {len(design['signals']) - structural} review signals."])
    index.append(f"Unverified Russian spans — {total_missing}. See [SOURCE-NOT-FOUND.md](SOURCE-NOT-FOUND.md).")
    (args.output / "INDEX.md").write_bytes(("\n".join(index) + "\n").encode())
    print(f"30 packets. Validator errors: {len(errors)}. Design signals: {len(design['signals'])}. "
          f"D88a rows: {total_review}. Unlocated Russian spans: {total_missing}.")


if __name__ == "__main__":
    main()
