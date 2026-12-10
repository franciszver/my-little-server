# Workplan: My Little Server v1.2.0 – v1.7.0

Active feature pass following `docs/CURR-AGENT-EFFORT.md` and `AGENTS.md`.
Each card = one feature branch -> red-first test commit -> implementation -> gates -> merge to `main` -> version bump.

---

### P10.1 — Daily Tasks, Quests & Streaks (`v1.2.0`, `versionCode = 3`)
- **Status**: `TODO`
- **Branch**: `feat/v1-2-daily-tasks`
- **Context**: Users need Duolingo-style daily micro-goals and a daily check-in streak with Streak Freezes so they can earn Compute Credits faster and stay engaged.
- **Red-first check**:
  - `SaveCompatibilityTest` deserializes v1.0.0 and v1.1.0 `rack.json` fixtures cleanly.
  - `DailyQuestEngineTest` verifies deterministic 3-quest generation per `(seed, dayEpoch)`, progress tracking, single-claim reward, Bonus Chest (+50 credits, +25 XP), and streak increment/freeze/reset logic.
- **Done when**: `DailyQuests.kt`, `SaveData.kt`, `SaveRepository.kt` (`ignoreUnknownKeys = true`), `Shop.kt`, `SimViewModel.kt`, `Screens.kt`, `ShopScreen.kt` updated; all unit tests & release build green; merged to `main`.

---

### P10.2 — Interactive Tutorial Mode (`v1.3.0`, `versionCode = 4`)
- **Status**: `TODO`
- **Branch**: `feat/v1-3-tutorial-mode`
- **Context**: First-time users need a guided 6-step walkthrough of Rackie, vitals, care loops, daily tasks, shop, and settings/widgets, with a Skip button on every step and a "Replay Tutorial" trigger in Settings.
- **Red-first check**:
  - `TutorialControllerTest` verifies `shouldAutoStart(save)` is true only for fresh saves (`!tutorialCompleted && totalCareSessions == 0`) and step navigation/skip/restart clamp cleanly.
- **Done when**: `TutorialOverlay.kt`, `SaveData.kt`, `SimViewModel.kt`, `Screens.kt`, `MainActivity.kt` updated; `SaveCompatibilityTest` extended with v1.2.0 fixture; all unit tests & release build green; merged to `main`.

---

### P10.3 — Rackie Speaking Script & Time Callouts (`v1.4.0`, `versionCode = 5`)
- **Status**: `TODO`
- **Branch**: `feat/v1-4-speaking-script`
- **Context**: Rackie should feel alive with a speaking script: status lines, cozy musings, event reactions, and time-of-day/hour callouts delivered via speech bubbles and procedural chirps.
- **Red-first check**:
  - `RackieDialogueTest` verifies time-of-day buckets, top-of-hour/half-hour callouts, critical/mood priority, event reactions, and deterministic cycling.
- **Done when**: `RackieDialogue.kt`, `RackieHero.kt`, `Screens.kt`, `MainActivity.kt` updated; all unit tests & release build green; merged to `main`.

---

### P10.4 — Tamagotchi Accessories & Animations (`v1.5.0`, `versionCode = 6`)
- **Status**: `TODO`
- **Branch**: `feat/v1-5-accessories-animations`
- **Context**: Add wearable accessories (`HEAD`, `FACE`, `DESK` slots) rendered as pixel-art Canvas overlays across all skins/stages, plus Tamagotchi animations (sleepy `Zzz`, celebration confetti, shiver, munch wiggle) and a "RAM Snack" quick-treat action.
- **Red-first check**:
  - `AccessoryCatalogTest` verifies purchase, equip per slot, unequip, and lockouts.
  - `TreatActionTest` verifies 30m cooldown, +5 XP, +3 lowest meter, and quest progress.
- **Done when**: `AccessoryCatalog.kt`, `AccessoryOverlay.kt`, `RackieHero.kt`, `ShopScreen.kt`, `Screens.kt`, `SimViewModel.kt` updated; `SaveCompatibilityTest` extended with v1.4.0 fixture; all unit tests & release build green; merged to `main`.

---

### P10.5 — Duolingo-Style Notifications & Settings (`v1.6.0`, `versionCode = 7`)
- **Status**: `TODO`
- **Branch**: `feat/v1-6-notifications`
- **Context**: Respectful, configurable Duolingo-style notifications with frequency caps, category toggles, quiet hours, and interactive notification actions ("Quick Ping", "Quick Dust").
- **Red-first check**:
  - `NotificationPolicyTest` verifies master toggle, frequency caps (`OFF=0`, `GENTLE=1`, `BALANCED=2`, `ACTIVE=3`), category toggles, quiet hours wrap-around, vacation mode, and priority message selection.
- **Done when**: `NotificationPrefs.kt`, `NotificationPolicy.kt`, `RackNotificationScheduler.kt`, `RackNotificationReceiver.kt`, `AndroidManifest.xml`, `Screens.kt`, `SimViewModel.kt` updated; `SaveCompatibilityTest` extended with v1.5.0 fixture; all unit tests & release build green; merged to `main`.

---

### P10.6 — Interactive Visual Android Widgets Upgrade (`v1.7.0`, `versionCode = 8`)
- **Status**: `TODO`
- **Branch**: `feat/v1-7-widget-upgrade`
- **Context**: Upgrade the 2x2 and 4x2 RemoteViews widgets with Rackie's live chibi sprite, cozy/hardcore card styling, streak badge, speech snippet, and interactive Boop / Ping / Quick Dust pill buttons.
- **Red-first check**:
  - `WidgetActionTest` verifies `WidgetActions.boop`, `ping`, and `quickDust` tick `SimEngine` and record daily quest progress.
- **Done when**: `WidgetActions.kt`, `RackWidgetProviderBase.kt`, `SmallRackWidgetProvider.kt`, `MediumRackWidgetProvider.kt`, `widget_small.xml`, `widget_medium.xml`, widget drawables, `AndroidManifest.xml`, `SimViewModel.kt` updated; all unit tests & release build green; merged to `main`.
