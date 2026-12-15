# Contributing & Developer Guide — My Little Server

Thank you for contributing to **My Little Server**! This guide defines the end-to-end workflow from issue tracking to release deployment.

---

## 1. GitHub Project & Issues
- **Issue Templates**: Use `.github/ISSUE_TEMPLATE/` for bugs and feature requests.
- **Workplan & Project Sync**: Keep `WORKPLAN.md` in sync with GitHub Issues & Projects v2 using:
  ```bash
  scripts/sync_github_project.sh
  ```
  (powered by `tools/sync_github_project.py`).
- **PR Linking**: Reference the tracked issue in PR descriptions (e.g. `Closes #123`).

---

## 2. Branching & Pull Request Flow
1. **Branch from `main`**: Create a dedicated branch using a standard prefix:
   - `feat/<short-name>` for new features
   - `fix/<short-name>` for bug fixes
   - `docs/<short-name>` for documentation-only changes
2. **Red-First TDD**: Add or update unit tests before implementing the change.
3. **Backward-Compatible Save Schema**:
   - Keep `SAVE_CURRENT_VERSION = 1` in `SaveData.kt`.
   - Every new field added to `SaveData` or `RackState` **must** have a Kotlin default value so existing saves deserialize cleanly.
   - Extend `SaveCompatibilityTest.kt` when adding new save fields.
4. **Open a Pull Request** targeting `main` and ensure all CI checks pass before merging.

---

## 3. Pre-Merge Quality Gates
Every change targeting `main` must pass all local/CI gates with zero errors:

```bash
export JAVA_HOME=/path/to/jdk-21
export PATH="$JAVA_HOME/bin:$PATH"

# 1. Fastlane & store metadata check
python3 tools/check_release_metadata.py

# 2. Unit tests, debug APK, and R8-minified signed release APK + lintVitalRelease
./gradlew testDebugUnitTest assembleDebug assembleRelease --console=plain
```

- Keep functions focused, avoid duplicated logic, and never commit secrets, keystores (`*.jks`), or local environment paths.

---

## 4. Commit & Merge Convention
- **Commits**: Use Conventional Commits (`feat:`, `fix:`, `docs:`, `chore:`, `test:`).
- **Merging to `main`**:
  ```bash
  git checkout main
  git merge --no-ff <branch-name> -m "Merge branch '<branch-name>' (vX.Y.Z)"
  git branch -d <branch-name>
  git push origin main
  ```

---

## 5. Version Bumping
When preparing a release:
1. Edit `app/build.gradle.kts`:
   - Increment `versionCode` by `1` (strictly monotonic; `UpdateChecker` compares `manifest.versionCode > BuildConfig.VERSION_CODE`).
   - Update `versionName` (`"X.Y.Z"`).
2. Add release notes in `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt` if needed.

---

## 6. Tagging, Release & Deployment
1. **Tag on `main`** (triggers `.github/workflows/release.yml` CI verification):
   ```bash
   git tag -a vX.Y.Z -m "vX.Y.Z"
   git push origin main vX.Y.Z
   ```
2. **Generate `version.json`** for the in-app `UpdateChecker` (which polls `releases/latest/download/version.json`):
   ```bash
   cp app/build/outputs/apk/release/app-release.apk /tmp/mls-X.Y.Z.apk
   python3 tools/write_version_json.py \
     --version-code <N> \
     --version-name X.Y.Z \
     --base-url https://github.com/franciszver/my-little-server/releases/download/vX.Y.Z \
     --notes "Release summary" \
     --out /tmp/version.json \
     /tmp/mls-X.Y.Z.apk
   ```
3. **Publish GitHub Release**:
   ```bash
   gh release create vX.Y.Z /tmp/mls-X.Y.Z.apk /tmp/version.json \
     --title "vX.Y.Z" \
     --notes "Release summary"
   rm -f /tmp/mls-X.Y.Z.apk /tmp/version.json
   ```
4. **Deploy to connected Android device (ADB)**:
   ```bash
   adb install -r app/build/outputs/apk/release/app-release.apk
   ```
