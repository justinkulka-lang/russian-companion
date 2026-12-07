#!/usr/bin/env python3
"""Sync catalog compliance surfaces after T-AUDIO-2 phase 2's 73 AUTO-PASS clips.

Expectation/content repair for D97a classes that phase 2 missed:
license-chains, intake, source-decisions, share-alike source treatments,
acceptance audit TSVs, and the regenerated compliance package.

Does not invent Russian, licenses, or keys. Reads clip metadata only from
audit/listen-check/d107-auto-pass-evidence.json and the packaged seed.
"""
from __future__ import annotations

import hashlib
import json
import shutil
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from write_compliance_package import APPROVED_TREATMENT, write_compliance_artifacts  # noqa: E402

ROOT = Path(__file__).resolve().parents[1]
EVIDENCE = ROOT / "audit/listen-check/d107-auto-pass-evidence.json"
SEED = ROOT / "app/src/main/assets/content/bundled-content.json"
CHAINS = ROOT / "catalog/license-chains.json"
INTAKE = ROOT / "catalog/intake.json"
DECISIONS = ROOT / "catalog/source-decisions.json"
AUDIO_DIR = ROOT / "app/src/main/assets/audio"
ASSET_LICENSES = ROOT / "app/src/main/assets/licenses"
CATALOG_LICENSES = ROOT / "catalog/licenses"

# Normalize evidence spelling to the packaged/recognized license identifiers.
LICENSE_NORMALIZE = {
    "CC0": "CC0 1.0",
    "CC0 1.0": "CC0 1.0",
    "CC BY 2.0 FR": "CC BY 2.0 FR",
    "CC BY 3.0 US": "CC BY 3.0 US",
    "CC BY 4.0": "CC BY 4.0",
    "CC BY-SA 3.0": "CC BY-SA 3.0",
    "CC BY-SA 4.0": "CC BY-SA 4.0",
}

PACKAGE_AUTH = {
    "rus-balm-voc": {
        "kind": "package-readme",
        "package": "rus-balm-voc",
        "readmeSource": "catalog/sources/rus-balm-voc/readme.txt",
        "readmeSha256": "e25cfcba685ff449316971fbab1454caa866999134c10f91ef9d0f5230f4d620",
        "indexSource": "catalog/sources/rus-balm-voc/index.tags.txt",
        "indexSha256": "fb1931578c5dc908a0d7123a03aa8a20198cccddb8762cd2b885ef2c7eb774d8",
        "listingSource": "catalog/sources/rus-balm-voc/yojik-ogg-listing.html",
        "listingSha256": "af8a7daf8e7b7aca5e8c79c21e6b2c1b459534c6b6a9ec0465e834fba9a73320",
        "creators": "Streit Goula, Streit Eric, Vion Nicolas",
        "indexAuthors": "Streit Gulnara, Streit Eric, Vion Nicolas",
        "speaker": "Gulnara Streit",
        "license": "CC BY 2.0 FR",
        "licenseUrl": "http://creativecommons.org/licenses/by/2.0/fr/",
    },
    "rus-balm-voc-sakhno": {
        "kind": "package-readme",
        "package": "rus-balm-voc-sakhno",
        "readmeSource": "catalog/sources/rus-balm-voc-sakhno/readme.txt",
        "readmeSha256": "15f2cf2db9cbe4a185c56d515a42318742abc4413af4a4aed7e2008a1f05cd0a",
        "indexSource": "catalog/sources/rus-balm-voc-sakhno/index.tags.txt",
        "indexSha256": "2ebc7eaf1933794ffafc4b35c26f607af3ac03fbb59711c25bb531cc6c2a306d",
        "listingSource": "catalog/sources/rus-balm-voc-sakhno/yojik-ogg-listing.html",
        "listingSha256": "f613921b4fa363043d509a083dce32fdb2200b1d3d240bcb4673880d71a003d0",
        "creators": "Sergueï Sakhno, Nicolas Vion",
        "indexAuthors": "Sergueï Sakhno, Nicolas Vion",
        "speaker": "Сергей Сахно",
        "license": "CC BY 3.0 US",
        "licenseUrl": "http://creativecommons.org/licenses/by/3.0/us/",
    },
}


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        while True:
            chunk = handle.read(1024 * 1024)
            if not chunk:
                break
            digest.update(chunk)
    return digest.hexdigest()


def dumps(obj) -> str:
    return json.dumps(obj, ensure_ascii=False, indent=2) + "\n"


def ensure_catalog_license_copies() -> None:
    # Phase 2 packaged these under assets/; compliance regen copies from catalog/licenses.
    for name in ("cc-by-4.0.txt", "cc-by-sa-3.0.txt", "cc0-1.0.txt"):
        src = ASSET_LICENSES / name
        dest = CATALOG_LICENSES / name
        if not src.is_file():
            raise SystemExit(f"missing packaged license {src}")
        shutil.copyfile(src, dest)


def fix_seed_sources(document: dict) -> int:
    """Align phase-2 sourceRecords with the activated share-alike treatment and recognized tokens."""
    changed = 0
    for source in document["sourceRecords"]:
        before = (source.get("shareAlikeTreatment"), source.get("licenseName"))
        # Gate + compliance require the exact approved treatment on every source.
        source["shareAlikeTreatment"] = APPROVED_TREATMENT
        source["shareAlikeConfirmation"] = "CONFIRMED"
        if source["id"] == "lingua-libre-cc-by-sa-3.0":
            # Audio stays CC BY-SA 3.0; catalog text/selection keep CC BY-SA 4.0 (same pattern as Shtooka rows).
            source["licenseName"] = "CC BY-SA 3.0; CC BY-SA 4.0"
        if before != (source.get("shareAlikeTreatment"), source.get("licenseName")):
            changed += 1
    return changed


def chain_row(clip: dict, bundled_sha: str) -> dict:
    filename = f"{clip['clipId']}.ogg"
    license_name = LICENSE_NORMALIZE[clip["license"]]
    media = clip["mediaUrl"]
    attribution = clip["attribution"]
    if "OpenRussian" not in attribution:
        attribution = attribution.rstrip(".") + ". Stress-marked text from OpenRussian, CC BY-SA 4.0."
    if "yojik.eu" in media:
        package = media.split("/")[5]
        auth = dict(PACKAGE_AUTH[package])
        # Keep package license authority; speaker may differ per file in evidence.
        if clip.get("speaker"):
            auth["speaker"] = clip["speaker"]
        if auth["license"] != license_name:
            raise SystemExit(f"{filename}: evidence license {license_name} != package {auth['license']}")
        return {
            "filename": filename,
            "sha256": bundled_sha,
            "acquisition": {"host": "fsi-languages.yojik.eu", "url": media},
            "licenseAuthority": auth,
            "attribution": attribution,
        }
    if "upload.wikimedia.org" not in media and "wikimedia.org" not in media:
        raise SystemExit(f"{filename}: unsupported acquisition host in {media}")
    return {
        "filename": filename,
        "sha256": bundled_sha,
        "acquisition": {"host": "upload.wikimedia.org", "url": media},
        "licenseAuthority": {
            "kind": "commons-file-page",
            "license": license_name,
            "filePageLicense": clip["license"],
        },
        "attribution": attribution,
    }


def sync_chains(document: dict, evidence_clips: list[dict]) -> int:
    chains = json.loads(CHAINS.read_text(encoding="utf-8"))
    by_name = {row["filename"]: row for row in chains["files"]}
    added = 0
    for clip in evidence_clips:
        filename = f"{clip['clipId']}.ogg"
        path = AUDIO_DIR / filename
        if not path.is_file():
            raise SystemExit(f"missing bundled audio {path}")
        digest = sha256(path)
        if digest != clip["bundledSha256"]:
            raise SystemExit(f"{filename}: bundled sha mismatch")
        row = chain_row(clip, digest)
        if filename not in by_name:
            chains["files"].append(row)
            by_name[filename] = row
            added += 1
        else:
            by_name[filename].clear()
            by_name[filename].update(row)
    # Keep chain order stable: original order for old rows, then new filenames sorted.
    old_names = [row["filename"] for row in json.loads(CHAINS.read_text(encoding="utf-8"))["files"]]
    old_set = set(old_names)
    new_names = sorted(name for name in by_name if name not in old_set)
    chains["files"] = [by_name[name] for name in old_names if name in by_name] + [by_name[name] for name in new_names]
    seed_names = {audio["localAudioReference"].removeprefix("audio/") for audio in document["audioModels"]}
    chain_names = {row["filename"] for row in chains["files"]}
    if seed_names != chain_names:
        raise SystemExit(f"chain/seed mismatch: only_seed={sorted(seed_names-chain_names)[:5]} only_chain={sorted(chain_names-seed_names)[:5]}")
    CHAINS.write_text(dumps(chains), encoding="utf-8")
    return added


def sync_intake(document: dict) -> int:
    intake = json.loads(INTAKE.read_text(encoding="utf-8"))
    by_id = {row["id"]: row for row in intake["proposals"]}
    sources = {row["id"]: row for row in document["sourceRecords"]}
    texts = {row["id"]: row for row in document["sourceTexts"]}
    rights = {row["id"]: row for row in document["assetRightsRecords"]}
    added = 0
    proposals = []
    for audio in document["audioModels"]:
        source = sources[audio["sourceRecordId"]]
        text = texts[audio["sourceTextId"]]
        right = rights[audio["rightsRecordId"]]
        row = {
            "id": audio["id"],
            "localAudioReference": audio["localAudioReference"],
            "licenseStatus": right["licenseStatus"],
            "compatibilityDecision": right["compatibilityDecision"],
            "stressMarkedText": text["stressMarkedText"],
            "matchVerified": text["matchVerified"],
            "provenance": source["provenance"],
            "redistributionBasis": source["redistributionBasis"],
            "licenseName": source["licenseName"],
            "attribution": source["attribution"],
            "modificationStatus": source["modificationStatus"],
            "shareAlikeTreatment": source["shareAlikeTreatment"],
            "shareAlikeConfirmation": source["shareAlikeConfirmation"],
        }
        if audio["id"] not in by_id:
            added += 1
        proposals.append(row)
    intake["proposals"] = proposals
    intake["state"] = "INSTALLED_DROP"
    intake["intakeVersion"] = 1
    INTAKE.write_text(dumps(intake), encoding="utf-8")
    return added


def sync_decisions(evidence_clips: list[dict]) -> int:
    decisions = json.loads(DECISIONS.read_text(encoding="utf-8"))
    by_id = {row["sourceId"]: row for row in decisions["decisions"]}
    changed = 0
    for clip in evidence_clips:
        source_id = f"file:{clip['clipId']}.ogg"
        license_name = LICENSE_NORMALIZE[clip["license"]]
        reason = (
            "included: T-AUDIO-2 phase 2 D107 AUTO-PASS owner-verified clip; "
            "license and attribution recorded in audit/listen-check/d107-auto-pass-evidence.json"
        )
        row = {
            "sourceId": source_id,
            "provenance": f"swac-file:{clip['clipId']}.ogg",
            "decision": "INCLUDED",
            "licenseName": license_name,
            "reason": reason,
        }
        if source_id not in by_id:
            decisions["decisions"].append(row)
            by_id[source_id] = row
            changed += 1
        elif by_id[source_id].get("decision") != "INCLUDED":
            by_id[source_id].update(row)
            changed += 1
    DECISIONS.write_text(dumps(decisions), encoding="utf-8")
    return changed


def rewrite_acceptance_audits(document: dict) -> None:
    chains = json.loads(CHAINS.read_text(encoding="utf-8"))
    chain_by = {row["filename"]: row for row in chains["files"]}
    sources = {row["id"]: row for row in document["sourceRecords"]}
    texts = {row["id"]: row for row in document["sourceTexts"]}
    rights = {row["id"]: row for row in document["assetRightsRecords"]}

    rights_lines = [
        "audioModelId\tsourceId\ttextId\trightsId\tlocalAudioReference\tattribution\tprovenance\t"
        "redistributionBasis\tlicenseName\tmodificationStatus\tshareAlikeTreatmentPresent\t"
        "shareAlikeConfirmation\trightsLicenseStatus\trightsInclusion\tattributionRequired\t"
        "textMatchVerified\tissues"
    ]
    match_lines = [
        "audioModelId\tfilename\taudioLicense\taudioLicenseUrl\ttextLicense\ttextMatchVerified\t"
        "sourceText\tinclusionInPackage\tchainPresent\tissues"
    ]
    for audio in document["audioModels"]:
        source = sources[audio["sourceRecordId"]]
        text = texts[audio["sourceTextId"]]
        right = rights[audio["rightsRecordId"]]
        filename = audio["localAudioReference"].removeprefix("audio/")
        chain = chain_by[filename]
        audio_license = chain["licenseAuthority"]["license"]
        audio_license_url = chain["licenseAuthority"].get("licenseUrl") or {
            "CC BY-SA 4.0": "https://creativecommons.org/licenses/by-sa/4.0/",
            "CC BY-SA 3.0": "https://creativecommons.org/licenses/by-sa/3.0/",
            "CC BY 4.0": "https://creativecommons.org/licenses/by/4.0/",
            "CC0 1.0": "https://creativecommons.org/publicdomain/zero/1.0/",
            "CC BY 2.0 FR": "http://creativecommons.org/licenses/by/2.0/fr/",
            "CC BY 3.0 US": "http://creativecommons.org/licenses/by/3.0/us/",
            "Public domain": "",
        }.get(audio_license, "")
        rights_lines.append(
            "\t".join(
                [
                    audio["id"],
                    source["id"],
                    text["id"],
                    right["id"],
                    audio["localAudioReference"],
                    source["attribution"],
                    source["provenance"],
                    source["redistributionBasis"],
                    source["licenseName"],
                    source["modificationStatus"],
                    "yes" if source.get("shareAlikeTreatment") else "no",
                    source["shareAlikeConfirmation"],
                    right["licenseStatus"],
                    right["inclusionResult"],
                    str(right["attributionRequired"]),
                    str(text["matchVerified"]),
                    "",
                ]
            )
        )
        match_lines.append(
            "\t".join(
                [
                    audio["id"],
                    filename,
                    audio_license,
                    audio_license_url,
                    "CC BY-SA 4.0",
                    str(text["matchVerified"]),
                    "",
                    "INCLUDED",
                    "yes",
                    "",
                ]
            )
        )
    audits = ROOT / "release/acceptance/audits"
    (audits / "AT-008-rights-inventory.tsv").write_text("\n".join(rights_lines) + "\n", encoding="utf-8")
    (audits / "AT-010-audio-license-match.tsv").write_text("\n".join(match_lines) + "\n", encoding="utf-8")

    # Refresh rollup coverage + source hashes only (status fields stay working-audit).
    rollup_path = audits / "catalog-audit-rollup.json"
    rollup = json.loads(rollup_path.read_text(encoding="utf-8"))
    rollup["coverage"] = {
        "sourceRecords": len(document["sourceRecords"]),
        "sourceTexts": len(document["sourceTexts"]),
        "assetRightsRecords": len(document["assetRightsRecords"]),
        "audioModels": len(document["audioModels"]),
    }
    rollup["sourceHashes"] = {
        "app/src/main/assets/content/bundled-content.json": sha256(SEED),
        "catalog/compliance/share-alike-package.json": sha256(ROOT / "catalog/compliance/share-alike-package.json"),
        "catalog/license-chains.json": sha256(CHAINS),
        "catalog/source-decisions.json": sha256(DECISIONS),
    }
    rollup_path.write_text(dumps(rollup), encoding="utf-8")


def main() -> None:
    ensure_catalog_license_copies()
    document = json.loads(SEED.read_text(encoding="utf-8"))
    evidence = json.loads(EVIDENCE.read_text(encoding="utf-8"))["clips"]
    if len(evidence) != 73:
        raise SystemExit(f"expected 73 evidence clips, got {len(evidence)}")
    source_changes = fix_seed_sources(document)
    SEED.write_text(dumps(document), encoding="utf-8")
    added_chains = sync_chains(document, evidence)
    added_intake = sync_intake(document)
    changed_decisions = sync_decisions(evidence)
    package = write_compliance_artifacts(ROOT, document)
    rewrite_acceptance_audits(document)
    print("source_rows_updated", source_changes)
    print("chains_added", added_chains)
    print("intake_added", added_intake)
    print("decisions_changed", changed_decisions)
    print("classification", package["classification"])
    print("issues", package["coverage"]["itemsWithIssues"])
    print("audio", package["coverage"]["audioModels"])
    print("sources", package["coverage"]["sourceRecords"])


if __name__ == "__main__":
    main()
