# Workplan: My Little Server

Tracked in `P<block>.<seq>` format for both historical releases and upcoming roadmap work.

---

## Historical Releases (Completed)

### P10.1 — Daily Tasks, Quests & Streaks (`v1.2.0`)
- **Status**: `DONE`
- **Context**: Duolingo-style daily micro-goals, check-in streaks, and Streak Freeze protection.
- **Red-first check**: `DailyQuestEngineTest` + `SaveCompatibilityTest`.
- **Done when**: 3 daily quests, Bonus Chest, and Streak Freeze wired and verified.

### P10.2 — Interactive Tutorial Mode (`v1.3.0`)
- **Status**: `DONE`
- **Context**: First-run 6-step walkthrough with Skip and Replay Tutorial in Settings.
- **Red-first check**: `TutorialControllerTest`.
- **Done when**: Auto-starts on fresh saves and replays cleanly from Settings.

### P10.3 — Speaking Script & Time Callouts (`v1.4.0`)
- **Status**: `DONE`
- **Context**: Time-of-day greetings, hour/half-hour callouts, and 12s auto-rotating speech bubbles.
- **Red-first check**: `RackieDialogueTest`.
- **Done when**: `RackieDialogue` powers `RackieHero` bubbles and widget snippets.

### P10.4 — Tamagotchi Accessories & Animations (`v1.5.0`)
- **Status**: `DONE`
- **Context**: 8 Canvas overlay accessories (`HEAD`/`FACE`/`DESK`) and sleepy/shiver animations.
- **Red-first check**: `AccessoryCatalogTest` + `TreatActionTest`.
- **Done when**: Accessories buyable/equippable in Shop and rendered on `RackieHero`.

### P10.5 — Duolingo-Style Notifications & Settings (`v1.6.0`)
- **Status**: `DONE`
- **Context**: Respectful frequency caps, quiet hours, and Quick Ping / Quick Dust actions.
- **Red-first check**: `NotificationPolicyTest`.
- **Done when**: `RackNotificationScheduler` and Settings controls verified.

### P10.6 — Interactive Visual Android Widgets (`v1.7.0`)
- **Status**: `DONE`
- **Context**: 2x2 and 4x2 RemoteViews widgets with live sprite, speech snippet, and Boop/Ping/Dust.
- **Red-first check**: `WidgetActionTest`.
- **Done when**: Both widgets render and mutate save state cleanly.

### P11.1 — Dark Mode & iOS Navigation (`v1.9.0`–`v1.10.0`)
- **Status**: `DONE`
- **Context**: `System/Light/Dark` theme mode + `< Dashboard` header and bottom tab bar.
- **Red-first check**: `ThemeModeTest` + `NavigationTabTest`.
- **Done when**: Theme persists in `SaveData` and tab navigation works across screens.

### P11.2 — Purchasable Backgrounds & Server Consumables (`v1.11.0`–`v1.12.0`)
- **Status**: `DONE`
- **Context**: 5 Canvas backdrops, realistic consumables (`Backup`, `Logs`, `Coolant`), and feeding animation.
- **Red-first check**: `BackgroundCatalogTest` + `ConsumableCatalogTest`.
- **Done when**: Backgrounds and consumables buyable/usable with feeding orb animation.

### P11.3 — Multi-Server Cluster & Retired Sanctuary (`v2.0.0`–`v2.1.0`)
- **Status**: `DONE`
- **Context**: Up to 4 concurrent servers, Load Balance, and animated Retired Server Sanctuary.
- **Red-first check**: `ClusterEngineTest` + `SanctuaryStateTest`.
- **Done when**: Cluster switching, load balancing, and Stage-4 retirement verified.

### P11.4 — Procedural Shop & Seasonal Loop (`v2.2.0`–`v2.3.0`)
- **Status**: `DONE`
- **Context**: 2,304+ procedural shop combinations + Animal Crossing-style 12-month seasonal loop.
- **Red-first check**: `ProceduralCatalogTest` + `SeasonEngineTest`.
- **Done when**: Daily Featured Stock rotates with seasonal exclusives and ambient particles.

### P11.5 — GitHub Activity Sync & Public Polish (`v2.4.0`–`v2.4.1`)
- **Status**: `DONE`
- **Context**: Public GitHub activity bonus (`+30c`/`+15 XP`) + coding streak + ClusterFamilyShelf.
- **Red-first check**: `GitHubActivityTest`.
- **Done when**: Syncs public GitHub events and displays cluster family shelf cleanly.

---

## Future Roadmap (Planned)

### P12.1 — JSON Save Export & Import Backup (`v2.5.0`)
- **Status**: `DONE`
- **Context**: Allow users to export/import `rack.json` via Android Storage Access Framework (`ACTION_CREATE_DOCUMENT` / `ACTION_OPEN_DOCUMENT`) so progress transfers safely between devices.
- **Red-first check**: `SaveBackupTest` verifies exported JSON round-trips cleanly and rejects corrupted/invalid files.
- **Done when**: Export and Import buttons in Settings work offline without storage permissions.

### P12.2 — Live Accessories on Home Screen Widgets (`v2.6.0`)
- **Status**: `DONE`
- **Context**: Render equipped `HEAD`/`FACE`/`DESK` accessories onto a composite `Bitmap` in `RackWidgetProviderBase` so the home screen widget matches the in-app buddy.
- **Red-first check**: `WidgetBitmapComposerTest` verifies composite bitmap dimensions and non-empty pixels.
- **Done when**: 2x2 and 4x2 widgets display equipped accessories.

### P12.3 — F-Droid & Play Store Release Metadata (`v2.7.0`)
- **Status**: `DONE`
- **Context**: Add Fastlane metadata (`fastlane/metadata/android/en-US/`), screenshots, and reproducible release checklist for F-Droid / Play Store submission.
- **Red-first check**: `tools/check_release_metadata.py` validates required title, short/full descriptions, and changelogs.
- **Done when**: Metadata passes F-Droid lint checks.

### P12.4 — Co-op Cluster Visitor Pings (`v2.8.0`)
- **Status**: `DONE`
- **Context**: Extend QR Rack Cards so scanning a friend's card can send a temporary "Cluster Boost" sticky note that grants +10% cooling/stability.
- **Red-first check**: `RackCardCodecTest` verifies boost payload encoding/decoding and signature validation.
- **Done when**: Visitor View applies and displays friend cluster boosts offline.
