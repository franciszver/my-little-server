#!/usr/bin/env python3
"""Generate version.json for self-hosted auto-update checks."""

import argparse
import hashlib
import json
from pathlib import Path


def main() -> None:
    parser = argparse.ArgumentParser(description="Write version.json for My Little Server.")
    parser.add_argument("apk", type=Path, help="Path to signed release APK")
    parser.add_argument("--version-code", type=int, required=True)
    parser.add_argument("--version-name", required=True)
    parser.add_argument("--base-url", default="https://example.com/releases")
    parser.add_argument("--notes", default="")
    parser.add_argument("--out", type=Path, default=Path("version.json"))
    args = parser.parse_args()

    sha256 = hashlib.sha256(args.apk.read_bytes()).hexdigest()
    apk_filename = f"app-release-{args.version_name}.apk"
    manifest = {
        "versionCode": args.version_code,
        "versionName": args.version_name,
        "apkUrl": f"{args.base_url.rstrip('/')}/{apk_filename}",
        "sha256": sha256,
        "notes": args.notes,
    }
    args.out.write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf-8")
    print(f"Wrote {args.out} (versionCode={args.version_code}, sha256={sha256[:12]}...)")


if __name__ == "__main__":
    main()
