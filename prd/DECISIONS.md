# Architectural Decisions Record

## D1: Additive Kotlin-Defaulted Save Schema
- **Decision**: Keep `SAVE_CURRENT_VERSION = 1` in `SaveData.kt`, give every new field a Kotlin default value, and configure `SaveRepository.kt` with `Json { ignoreUnknownKeys = true; encodeDefaults = true }`.
- **Rationale**: Guarantees existing `rack.json` saves from v1.0.0 and v1.1.0 deserialize cleanly without data loss or migration failures.
- **Alternatives rejected**: Bumping `SAVE_CURRENT_VERSION` with manual JSON migration scripts (higher risk of breaking older saves).

## D2: Speech Bubbles + Procedural Chirps for Speaking Script
- **Decision**: Deliver Rackie's speaking script (status lines, musings, time callouts) via in-app speech bubbles and existing procedural `AudioService` chirps, without Android TTS.
- **Rationale**: Preserves zero external voice assets and the cozy retro Tamagotchi feel.

## D3: Compose Canvas Pixel-Art Overlay Accessories
- **Decision**: Render `HEAD`, `FACE`, and `DESK` accessories as crisp pixel-style Compose Canvas overlays anchored to Rackie's bounding box.
- **Rationale**: Works automatically across all 4 skins and 4 evolutionary stages without generating 4 x 4 x 8 = 128 new PNGs.

## D4: Upgrade Existing RemoteViews Widgets
- **Decision**: Upgrade the existing `SmallRackWidgetProvider` (2x2) and `MediumRackWidgetProvider` (4x2) `RemoteViews` layouts with Rackie's live sprite, cozy/hardcore backgrounds, speech snippet, and Boop/Ping/Quick Dust actions.
- **Rationale**: Avoids rewriting working widget receivers in Jetpack Glance while delivering a rich interactive widget experience.

## D5: Inexact AlarmManager + Daily Cap + Quiet Hours for Notifications
- **Decision**: Use `AlarmManager` inexact alarms with 3 `NotificationChannel`s, configurable frequency caps (`OFF=0`, `GENTLE=1`, `BALANCED=2`, `ACTIVE=3`), and quiet hours.
- **Rationale**: Avoids `SCHEDULE_EXACT_ALARM` permission friction on Android 12+ and prevents notification fatigue.
