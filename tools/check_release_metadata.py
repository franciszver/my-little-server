#!/usr/bin/env python3
"""Validate Fastlane Android release metadata for F-Droid / Play Store."""

from __future__ import annotations

from pathlib import Path


def validate_metadata(base_dir: Path) -> list[str]:
    errors: list[str] = []
    title_file = base_dir / "title.txt"
    short_file = base_dir / "short_description.txt"
    full_file = base_dir / "full_description.txt"
    changelog_dir = base_dir / "changelogs"

    if not title_file.exists():
        errors.append("Missing title.txt")
    else:
        title = title_file.read_text(encoding="utf-8").strip()
        if not title or len(title) > 30:
            errors.append(f"title.txt length {len(title)} must be 1..30")

    if not short_file.exists():
        errors.append("Missing short_description.txt")
    else:
        short = short_file.read_text(encoding="utf-8").strip()
        if not short or len(short) > 80:
            errors.append(f"short_description.txt length {len(short)} must be 1..80")

    if not full_file.exists():
        errors.append("Missing full_description.txt")
    else:
        full = full_file.read_text(encoding="utf-8").strip()
        if not full or len(full) > 4000:
            errors.append(f"full_description.txt length {len(full)} must be 1..4000")

    if not changelog_dir.exists() or not any(changelog_dir.glob("*.txt")):
        errors.append("Missing changelogs/*.txt")

    return errors


if __name__ == "__main__":
    errs = validate_metadata(Path("fastlane/metadata/android/en-US"))
    if errs:
        raise SystemExit("\n".join(errs))
    print("Fastlane metadata OK")
