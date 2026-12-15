## Summary
- What does this PR change?
- Closes #<issue-number>

## Review & Quality Gates
- [ ] Simplify review complete (state if reduced single-pass for small diff)
- [ ] Security review complete
- [ ] Code review complete
- [ ] Clean-code review complete

## Verification Checklist
- [ ] Red-first TDD: failing test committed before implementation
- [ ] `python3 tools/check_release_metadata.py` passes
- [ ] `./gradlew testDebugUnitTest assembleDebug assembleRelease --console=plain` passes
- [ ] Preserved backward compatibility for `rack.json` (`SaveData` defaults)
- [ ] No secrets, keystores, or local environment paths included
