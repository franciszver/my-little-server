#!/usr/bin/env python3
"""Sync WORKPLAN.md cards (P<block>.<seq>) to GitHub Issues and optional Projects v2."""

from __future__ import annotations

import argparse
from dataclasses import dataclass
import json
import os
from pathlib import Path
import re
import urllib.error
import urllib.request


CARD_HEADER_RE = re.compile(r"^###\s+(P\d+\.\d+)\s+[—-]\s+(.+?)\s*$")
STATUS_RE = re.compile(r"^-\s+\*\*Status\*\*:\s+`?(DONE|TODO|IN_PROGRESS)`?")


@dataclass
class WorkCard:
    card_id: str
    title: str
    status: str
    body: str


def parse_workplan(text: str) -> list[WorkCard]:
    cards: list[WorkCard] = []
    current_id: str | None = None
    current_title: str = ""
    current_status: str = "TODO"
    body_lines: list[str] = []

    def flush() -> None:
        if current_id is not None:
            cards.append(
                WorkCard(
                    card_id=current_id,
                    title=current_title,
                    status=current_status,
                    body="\n".join(body_lines).strip(),
                )
            )

    for raw_line in text.splitlines():
        header = CARD_HEADER_RE.match(raw_line.strip())
        if header:
            flush()
            current_id = header.group(1)
            current_title = header.group(2).strip()
            current_status = "TODO"
            body_lines = []
            continue
        if current_id is not None:
            status_match = STATUS_RE.match(raw_line.strip())
            if status_match:
                current_status = status_match.group(1)
            body_lines.append(raw_line)
    flush()
    return cards


def build_issue_payload(card: WorkCard) -> dict:
    is_done = card.status == "DONE"
    return {
        "title": f"[{card.card_id}] {card.title}",
        "body": card.body or f"Tracked from WORKPLAN.md ({card.card_id}).",
        "state": "closed" if is_done else "open",
        "labels": ["historical", "done"] if is_done else ["roadmap", "todo"],
    }


def github_request(method: str, url: str, token: str, payload: dict | None = None) -> dict | list:
    data = json.dumps(payload).encode("utf-8") if payload is not None else None
    req = urllib.request.Request(
        url,
        data=data,
        method=method,
        headers={
            "Authorization": f"Bearer {token}",
            "Accept": "application/vnd.github+json",
            "User-Agent": "MyLittleServer-WorkplanSync",
            "Content-Type": "application/json",
        },
    )
    with urllib.request.urlopen(req, timeout=15) as resp:
        return json.loads(resp.read().decode("utf-8"))


def existing_issue_titles(owner: str, repo: str, token: str) -> set[str]:
    titles: set[str] = set()
    page = 1
    while True:
        url = f"https://api.github.com/repos/{owner}/{repo}/issues?state=all&per_page=100&page={page}"
        batch = github_request("GET", url, token)
        if not batch:
            break
        for issue in batch:
            titles.add(issue["title"])
        if len(batch) < 100:
            break
        page += 1
    return titles


def main() -> None:
    parser = argparse.ArgumentParser(description="Sync WORKPLAN.md to GitHub Issues.")
    parser.add_argument("--owner", default="franciszver")
    parser.add_argument("--repo", default="my-little-server")
    parser.add_argument("--workplan", type=Path, default=Path("WORKPLAN.md"))
    parser.add_argument("--dry-run", action="store_true")
    args = parser.parse_args()

    cards = parse_workplan(args.workplan.read_text(encoding="utf-8"))
    if args.dry_run:
        for card in cards:
            p = build_issue_payload(card)
            print(f"[DRY-RUN] {p['state'].upper():6s} {p['title']} labels={p['labels']}")
        print(f"Total cards parsed: {len(cards)}")
        return

    token = os.environ.get("GITHUB_TOKEN", "").strip()
    if not token:
        raise SystemExit("GITHUB_TOKEN is not set. Run tools/setup_github_repo.sh first.")

    existing = existing_issue_titles(args.owner, args.repo, token)
    created = 0
    for card in cards:
        payload = build_issue_payload(card)
        if payload["title"] in existing:
            print(f"[SKIP] Already exists: {payload['title']}")
            continue
        issue = github_request(
            "POST",
            f"https://api.github.com/repos/{args.owner}/{args.repo}/issues",
            token,
            {"title": payload["title"], "body": payload["body"], "labels": payload["labels"]},
        )
        if payload["state"] == "closed":
            github_request(
                "PATCH",
                f"https://api.github.com/repos/{args.owner}/{args.repo}/issues/{issue['number']}",
                token,
                {"state": "closed"},
            )
        created += 1
        print(f"[CREATED] #{issue['number']} ({payload['state']}) {payload['title']}")
    print(f"Sync complete. Created {created} issue(s).")


if __name__ == "__main__":
    main()
