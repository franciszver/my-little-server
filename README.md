# My Little Server

A cozy, retro-inspired **Tamagotchi-style server companion** for Android built with Kotlin and Jetpack Compose.

## Features
- **Care Mini-Games**: Keep your server's 4 vitals healthy through tactile mini-games:
  - **Cooling & Dust**: Scrub vents, blast compressed air, and reseat fans.
  - **Patching & Security**: Zap incoming DDoS packets and swipe right to apply security patches.
  - **Storage & Logs**: Incinerate `/var/log` blocks and defragment storage rows.
  - **Cables & Power**: Drag-and-snap animated Bezier power cables and crank the UPS during brownouts.
- **Daily Tasks, Streaks & GitHub Sync**:
  - Complete 3 daily tasks for Compute Credits, unlock the Bonus Chest, and protect your streak with Streak Freezes.
  - Optional **GitHub Public Activity Sync** awards daily bonus credits and tracks your coding streak.
- **Multi-Server Cluster & Retired Sanctuary**:
  - Run up to 4 concurrent servers, load-balance vitals across nodes, and retire Stage-4 legends into an animated **Sanctuary**.
- **Customization & Seasonal Loop**:
  - Procedural Shop with **2,300+ template combinations**, purchasable backgrounds, wearable accessories, and an **Animal Crossing–style year-round seasonal loop** with 12 monthly events.
- **Android Widgets, Notifications & Dark Mode**:
  - Interactive 2×2 and 4×2 home screen widgets, configurable Duolingo-style notifications, responsive portrait & landscape layouts, and `System / Light / Dark` themes.

## Building & Testing
Requires **JDK 21** and Android SDK (`compileSdk 36`, `minSdk 26`).

```bash
./gradlew testDebugUnitTest assembleDebug --console=plain
```

## License
Licensed under the **GNU General Public License v3.0 (GPLv3)** — see [LICENSE](LICENSE) and [NOTICE](NOTICE).
You are free to fork and expand this project under the terms of the GPLv3 while preserving original attribution.
