"""Read-only preflight for one claimed Windows task. Fetch the pilot ref first."""
import argparse
import json
from pathlib import Path
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
BRANCH = "codex/windows-pilot"
REF = f"refs/remotes/origin/{BRANCH}"
BEGIN, END = "<!-- WINDOWS:BEGIN -->", "<!-- WINDOWS:END -->"


def git(*args):
    return subprocess.check_output(["git", *args], cwd=ROOT).decode("utf-8")


def require(condition, reason):
    if not condition:
        raise ValueError(reason)


def assignment(text):
    require(text.count(BEGIN) == text.count(END) == 1, "Missing or duplicate Windows section")
    section = text.split(BEGIN)[1].split(END)[0]
    require(END in text.split(BEGIN)[1], "Reversed Windows markers")
    require(section.count("```json") == 1, "Expected one Windows assignment")
    data, close, _ = section.split("```json")[1].partition("```")
    require(close, "Missing end of assignment")
    job = json.loads(data)
    require(isinstance(job, dict), "Invalid Windows assignment")
    paths = job.get("paths")
    require(isinstance(paths, list) and paths, "Missing allowed files")
    for path in paths:
        require(isinstance(path, str) and path.startswith(("windows/core/", "windows/desktop/"))
                and not set(path.split("/")).intersection({"", ".", ".."})
                and not any(c in path for c in "\\:*?[]"), "Expected exact pilot file paths")
    return job


def changed_paths(tip):
    paths = set()
    for args in [
        ("diff", "--name-only", "-z", "--no-renames", tip, "HEAD", "--"),
        ("diff", "--name-only", "-z", "--no-renames", "--cached", "--"),
        ("diff", "--name-only", "-z", "--no-renames", "--"),
        ("ls-files", "-z", "--others", "--exclude-standard"),
    ]:
        paths.update(filter(None, git(*args).split("\0")))
    return paths


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("task")
    parser.add_argument("writer", choices=("Codex", "Cursor", "Claude Code"))
    args = parser.parse_args()
    require(git("branch", "--show-current").strip() == BRANCH, f"Use the {BRANCH} checkout")
    tip = git("rev-parse", "--verify", REF).strip()
    require(git("merge-base", tip, "HEAD").strip() == tip, "Local work lacks the fetched pilot tip")
    job = assignment(git("show", f"{tip}:WORK_QUEUE.md"))
    require(job.get("task") == args.task, "Task differs from the fetched queue")
    require(job.get("state") == "IN_PROGRESS", "No active claim. Check the Windows handoff")
    require(job.get("writer") == args.writer, "Another writer owns this task")
    changed = changed_paths(tip)
    extra = changed.difference(job["paths"])
    require(not extra, "Outside the claimed scope: " + ", ".join(sorted(extra)))
    print(f"Scope OK for {args.task} / {args.writer} at {tip}. Changed paths: {len(changed)}")


if __name__ == "__main__":
    try:
        main()
    except (ValueError, OSError, subprocess.CalledProcessError) as error:
        print(f"STOP: {error}", file=sys.stderr)
        sys.exit(1)
