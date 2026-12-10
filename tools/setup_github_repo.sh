#!/usr/bin/env bash
set -euo pipefail

OWNER="${1:-franciszver}"
REPO="${2:-my-little-server}"

echo "=== My Little Server: GitHub Token & Repo Setup ==="
echo "1. Open: https://github.com/settings/tokens/new"
echo "2. Give it a note (e.g. 'my-little-server-cli') and select scopes:"
echo "   - repo     (Full control of private/public repositories)"
echo "   - project  (Read/write access to GitHub Projects)"
echo "3. Generate the token and paste it below (input is hidden; never saved to git)."
echo ""

if [[ -z "${GITHUB_TOKEN:-}" ]]; then
  read -rsp "Paste your GitHub Personal Access Token: " GITHUB_TOKEN
  echo ""
  export GITHUB_TOKEN
fi

if [[ -z "${GITHUB_TOKEN:-}" ]]; then
  echo "Error: empty token." >&2
  exit 1
fi

echo "Checking if https://github.com/${OWNER}/${REPO} exists..."
STATUS=$(curl -s -o /dev/null -w "%{http_code}" \
  -H "Authorization: Bearer ${GITHUB_TOKEN}" \
  -H "Accept: application/vnd.github+json" \
  "https://api.github.com/repos/${OWNER}/${REPO}")

if [[ "$STATUS" == "404" ]]; then
  echo "Creating public repository ${OWNER}/${REPO}..."
  curl -sf -X POST \
    -H "Authorization: Bearer ${GITHUB_TOKEN}" \
    -H "Accept: application/vnd.github+json" \
    "https://api.github.com/user/repos" \
    -d "{\"name\":\"${REPO}\",\"private\":false,\"auto_init\":false}" >/dev/null
  echo "Repository created!"
elif [[ "$STATUS" == "200" ]]; then
  echo "Repository ${OWNER}/${REPO} already exists."
else
  echo "Unexpected GitHub API status: ${STATUS}" >&2
  exit 1
fi

git remote set-url origin "https://github.com/${OWNER}/${REPO}.git" 2>/dev/null || \
  git remote add origin "https://github.com/${OWNER}/${REPO}.git"

echo "Setting repository description and topics..."
curl -sf -X PATCH \
  -H "Authorization: Bearer ${GITHUB_TOKEN}" \
  -H "Accept: application/vnd.github+json" \
  "https://api.github.com/repos/${OWNER}/${REPO}" \
  -d '{"description":"Cozy retro Tamagotchi-style server companion for Android — mini-games, widgets, clusters, seasonal loop, and GitHub activity streaks."}' >/dev/null || true

curl -sf -X PUT \
  -H "Authorization: Bearer ${GITHUB_TOKEN}" \
  -H "Accept: application/vnd.github+json" \
  "https://api.github.com/repos/${OWNER}/${REPO}/topics" \
  -d '{"names":["android","kotlin","jetpack-compose","tamagotchi","virtual-pet","homelab","gplv3"]}' >/dev/null || true

echo "Pushing main and tags to origin..."
git -c credential.helper= push -u "https://${OWNER}:${GITHUB_TOKEN}@github.com/${OWNER}/${REPO}.git" main --tags

echo ""
read -rp "Populate GitHub Issues from WORKPLAN.md (historical + future roadmap)? [y/N]: " SYNC_CHOICE
if [[ "${SYNC_CHOICE,,}" == "y" ]]; then
  read -rp "Optional GitHub Project v2 number to attach issues to (leave blank to skip): " PROJ_NUM
  if [[ -n "${PROJ_NUM}" ]]; then
    python3 tools/sync_github_project.py --owner "${OWNER}" --repo "${REPO}" --project-number "${PROJ_NUM}"
  else
    python3 tools/sync_github_project.py --owner "${OWNER}" --repo "${REPO}"
  fi
fi

echo "Done! Visit: https://github.com/${OWNER}/${REPO}"
