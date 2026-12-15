# Contributing & Developer Guide: My Little Server

This guide defines the standard engineering workflow for **My Little Server**, aligned with `apply-working-process`.

---

## 1. Roles & Phase Separation
- **Orchestrator vs. Implementer**: Plan, sequence, review, and merge separately from implementation. When working with subagents, delegate implementation to cost-effective models and run fresh reviewers on the diff (mechanical checks on fast/light models, correctness on mid-tier, high-stakes/data-persistence/security on top-tier).
- **Solo / No Subagents**: Keep strict phase separation: plan first, implement second, then review the full diff cold before committing.

---

## 2. Board-as-Plan & Effort Plan
- **GitHub Project & Issues**: The GitHub Project is the live operational plan (`scripts/sync_github_project.sh` / `tools/sync_github_project.py`). Issues use `P<phase>.<seq>` titles when mapped from `WORKPLAN.md`, and every issue body includes:
  - Scope
  - **Red-first**: the failing test/artifact to write before implementing
  - **Done when**: acceptance criteria and Definition-of-Done checklist
- **The board never lags reality**: Work discovered mid-task gets an issue first, then a branch.
- **Live Effort Plan**: Multi-step work tracks its working plan in `.agent/execution-plan.md` (already gitignored via `.agent/`). Update `.agent/execution-plan.md` before implementation starts.
- **No Decision Log**: Put rationale in the issue, `.agent/execution-plan.md`, the PR description, or an ADR for one-way-door architecture decisions.

---

## 3. One Issue = One Branch = One PR
- **No direct pushes or unreviewed local merges to `main`**. Every change goes through a feature branch and a Pull Request.
- **Branch naming**: `feat/<short-name>`, `fix/<short-name>`, `docs/<short-name>`, or `ci/<short-name>` branched from `main`.
- **PR linking**: Every PR description must link its issue (for example, `Closes #123`).
- **Commits & Prose**:
  - Use Conventional Commits (`feat:`, `fix:`, `docs:`, `test:`, `chore:`). Add an `Assisted-by: <tool>` trailer when an AI assisted.
  - Keep commit messages, PR titles, PR descriptions, and new code comments in plain, direct language with no em dashes. Do not rewrite unrelated comments.

---

## 4. Red-First TDD & Save Schema Rules
1. **Red first**: Write and commit the failing unit test (or UI/integration check) *before* implementing the fix or feature so red-to-green history is visible in the PR.
2. **Backward-compatible `SaveData`**:
   - Keep `SAVE_CURRENT_VERSION = 1` in `SaveData.kt`.
   - Every new field added to `SaveData` or `RackState` must have a Kotlin default value.
   - Extend `SaveCompatibilityTest.kt` (or the relevant catalog/update test) whenever adding save fields.

---

## 5. Quality & Review Gates (Before PR & Before Merge)
Run all gates in order on the full PR diff before opening or updating a PR, and fix findings immediately rather than deferring to follow-ups (cap at 2 review-fix rounds before rethinking the approach):

1. **Review Gates (in order)**:
   - **Simplify**: Collapse to one pass on small diffs (<150 lines / 1-2 files); fan out across reuse, simplification, efficiency, and altitude on larger diffs.
   - **Security Review**: Full strength regardless of diff size (check file/URI handling, permissions, intents, save parsing, network URLs).
   - **Code Review**: Full strength regardless of diff size (correctness, edge cases, lifecycle, state consistency).
   - **Clean-Code Review**: Single pass (no duplicated logic, small focused functions, clear naming).
2. **Automated Build & Metadata Gates** (re-run green *after* all review fixes):
   ```bash
   export JAVA_HOME=/path/to/jdk-21
   export PATH="$JAVA_HOME/bin:$PATH"

   python3 tools/check_release_metadata.py
   ./gradlew testDebugUnitTest assembleDebug assembleRelease --console=plain
   ```
   Never commit secrets, keystores (`*.jks`), `keystore.properties`, or local environment paths.

---

## 6. Version Bumping
When preparing a release PR:
1. Edit `app/build.gradle.kts`:
   - Increment `versionCode` by `1` (strictly monotonic; `UpdateChecker` compares `manifest.versionCode > BuildConfig.VERSION_CODE`).
   - Update `versionName` (`"X.Y.Z"`).
2. Add release notes in `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt` if needed.

---

## 7. Tagging, Release & Deployment
After the PR is merged into `main`:
1. **Tag on `main`** (triggers `.github/workflows/release.yml`):
   ```bash
   git checkout main && git pull origin main
   git tag -a vX.Y.Z -m "vX.Y.Z"
   git push origin vX.Y.Z
   ```
2. **Generate `version.json`** for the in-app `UpdateChecker` (polls `releases/latest/download/version.json`):
   ```bash
   cp app/build/outputs/apk/release/app-release.apk /tmp/app-release-X.Y.Z.apk
   python3 tools/write_version_json.py \
     --version-code <N> \
     --version-name X.Y.Z \
     --base-url https://github.com/franciszver/my-little-server/releases/download/vX.Y.Z \
     --notes "Release summary" \
     --out /tmp/version.json \
     /tmp/app-release-X.Y.Z.apk
   ```
3. **Publish GitHub Release**:
   ```bash
   gh release create vX.Y.Z /tmp/app-release-X.Y.Z.apk /tmp/version.json \
     --title "vX.Y.Z" \
     --notes "Release summary"
   rm -f /tmp/app-release-X.Y.Z.apk /tmp/version.json
   ```
4. **Deploy to connected Android device (ADB)**:
   ```bash
   adb install -r app/build/outputs/apk/release/app-release.apk
   ```
