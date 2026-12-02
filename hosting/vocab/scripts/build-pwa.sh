#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SRC="$ROOT/source"
PUB="$ROOT/public"

mkdir -p "$PUB/lessons" "$PUB/icons" "$PUB/audio"

SAVED_CONTENT_VERSION="$(python3 - "$PUB" <<'PY'
import json, pathlib, sys
p = pathlib.Path(sys.argv[1]) / "manifest.json"
if p.is_file():
    try:
        print(int(json.loads(p.read_text(encoding="utf-8")).get("contentVersion", 2)))
    except Exception:
        print(2)
else:
    print(2)
PY
)"

cat "$SRC"/app.js.part* > "$PUB/app.js"

cat "$SRC"/lessons.zip.b64.part* > "$SRC/lessons.zip.b64"
base64 -d "$SRC/lessons.zip.b64" > "$SRC/lessons.zip"

# The imported lesson archive has one known CRC-damaged entry (Lesson 16).
# Extract everything possible, then replace Lesson 16 from the clean source copy.
unzip -oq "$SRC/lessons.zip" -d "$PUB/lessons" || true
cp "$SRC/lesson-16.json" "$PUB/lessons/lesson-16.json"

cat "$SRC"/assets.zip.b64.part* > "$SRC/assets.zip.b64"
base64 -d "$SRC/assets.zip.b64" > "$SRC/assets.zip"
unzip -oq "$SRC/assets.zip" -d "$PUB"

# Copy all maintained source lesson JSON files (Lesson 16 clean copy, Lesson 26, 27, 28, ...).
for lesson_file in "$SRC"/lesson-*.json; do
  if [ -f "$lesson_file" ]; then
    cp "$lesson_file" "$PUB/lessons/$(basename "$lesson_file")"
  fi
done

# Rebuild and verify the complete hosted lesson catalog for all lesson-*.json files (1..N).
python3 - "$PUB" "$SAVED_CONTENT_VERSION" <<'PY'
import hashlib
import json
import pathlib
import re
import sys

pub = pathlib.Path(sys.argv[1])
saved_cv = int(sys.argv[2])
lessons_dir = pub / "lessons"
manifest_path = pub / "manifest.json"

if manifest_path.is_file():
    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
else:
    manifest = {"schemaVersion": 1, "contentVersion": 2, "lessons": []}

lesson_files = sorted(
    [p for p in lessons_dir.iterdir() if p.is_file() and re.fullmatch(r"lesson-[0-9]+\.json", p.name)],
    key=lambda p: int(re.search(r"([0-9]+)", p.name).group(1)),
)

entries = []
for path in lesson_files:
    raw = path.read_bytes()
    parsed = json.loads(raw.decode("utf-8"))
    num = int(parsed["lessonNumber"])
    entries.append({
        "lessonNumber": num,
        "title": parsed.get("title", f"Lesson {num}"),
        "version": int(parsed.get("version", 1)),
        "wordCount": len(parsed["words"]),
        "path": f"lessons/{path.name}",
        "sha256": hashlib.sha256(raw).hexdigest(),
        "sizeBytes": len(raw),
    })

entries.sort(key=lambda item: item["lessonNumber"])
manifest["schemaVersion"] = 1
manifest["contentVersion"] = max(int(manifest.get("contentVersion", 1)), saved_cv, 2)
manifest["lessons"] = entries
manifest_path.write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

# Verify the complete hosted lesson catalog.
for item in manifest["lessons"]:
    path = pub / item["path"]
    assert path.is_file(), f"Missing {item['path']}"
    data = path.read_bytes()
    assert len(data) == item["sizeBytes"], f"Size mismatch: {item['path']}"
    assert hashlib.sha256(data).hexdigest() == item["sha256"], f"Hash mismatch: {item['path']}"
    parsed = json.loads(data.decode("utf-8"))
    assert len(parsed["words"]) == item["wordCount"], f"Word count mismatch: {item['path']}"

assert len(manifest["lessons"]) >= 26, f"Expected at least 26 lessons, got {len(manifest['lessons'])}"
print(f"Verified {len(manifest['lessons'])} lesson files (contentVersion={manifest['contentVersion']}).")
PY

rm -f "$SRC/lessons.zip.b64" "$SRC/lessons.zip" "$SRC/assets.zip.b64" "$SRC/assets.zip"

echo "PWA build complete."
