# Contributing to My Little Server

Thank you for contributing to **My Little Server**!

## Development Flow
1. **Branch from `main`**: Create a dedicated branch (`feat/<name>`, `fix/<name>`, or `docs/<name>`).
2. **Red-First TDD**: Add or update unit tests before implementing the change.
3. **Backward-Compatible Save Schema**:
   - Keep `SAVE_CURRENT_VERSION = 1` in `SaveData.kt`.
   - Every new field added to `SaveData` or `RackState` must have a Kotlin default value.
   - Extend `SaveCompatibilityTest.kt` when adding new save fields.
4. **Local Verification**:
   ```bash
   export JAVA_HOME=/path/to/jdk-21
   export PATH="$JAVA_HOME/bin:$PATH"
   ./gradlew testDebugUnitTest assembleDebug --console=plain
   ./gradlew --stop
   ```
5. **Pre-Merge Quality Gates**:
   - Ensure all unit tests pass (`0` failures, `0` errors).
   - Keep functions focused, avoid duplicated logic, and never commit secrets, keystores, or local environment paths.
   - Open a Pull Request targeting `main`.
