"""Run the project's Gradle checks once per successful input snapshot."""
import hashlib
import json
from pathlib import Path
import subprocess
import sys

root = Path(__file__).resolve().parents[1]
stamp = root / ".gradle/codex-check.sha256"


def fingerprint():
    digest = hashlib.sha256()
    paths = [root / name for name in ("gradlew", "gradle.properties", ".editorconfig", "detekt.yml")]
    paths.extend(root.glob("*.gradle*"))
    for directory in ("src", "gradle", "buildSrc"):
        paths.extend((root / directory).rglob("*"))
    for path in sorted(p for p in paths if p.is_file()):
        digest.update(str(path.relative_to(root)).encode() + b"\0")
        digest.update(hashlib.sha256(path.read_bytes()).digest())
    return digest.hexdigest()


def check():
    event = json.load(sys.stdin)
    before = fingerprint()
    if stamp.exists() and stamp.read_text() == before:
        return {}
    try:
        run = subprocess.run(
            ["./gradlew", "--offline", "check", "--console=plain"],
            cwd=root, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
            text=True, errors="replace", timeout=160,
        )
        if run.returncode:
            reason = "Gradle verification failed. Review the errors and fix relevant changes.\n" + run.stdout[-3000:]
        elif before != fingerprint():
            reason = "Build inputs changed during verification. Recheck the current files."
        else:
            stamp.parent.mkdir(exist_ok=True)
            stamp.write_text(before)
            if ":test NO-SOURCE" in run.stdout or ":integrationTest NO-SOURCE" in run.stdout:
                return {"systemMessage": "Gradle passed with an empty test suite. Check skipped tests and coverage."}
            return {}
    except (OSError, subprocess.TimeoutExpired) as error:
        reason = f"Could not complete offline Gradle verification: {error}"
    if event.get("stop_hook_active"):
        return {"systemMessage": "Verification still incomplete after one retry. " + reason}
    return {"decision": "block", "reason": reason}


print(json.dumps(check()))
