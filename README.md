# My Little Server

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-API%2026%2B-3DDC84.svg)](app/build.gradle.kts)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF.svg)](app/build.gradle.kts)
[![Unit Tests](https://img.shields.io/badge/Unit%20Tests-176%20passing-4CAF82.svg)](app/src/test)

A cozy, retro-inspired **Tamagotchi-style server companion** for Android built with Kotlin and Jetpack Compose.

---

## Screenshots

| Dashboard (Landscape) | Dashboard (Portrait) |
| :---: | :---: |
| ![Dashboard Landscape](docs/screenshots/dashboard-landscape.png) | ![Dashboard Portrait](docs/screenshots/dashboard-portrait.png) |

| Shop & Procedural Stock | Rack Card & Co-op Boost |
| :---: | :---: |
| ![Shop](docs/screenshots/shop.png) | ![Rack Card](docs/screenshots/rack-card.png) |

---

## Late-Game Vision (Concept Art)

| 4-Node Family Cluster | Retired Server Sanctuary | Year-Round Seasonal Loop |
| :---: | :---: | :---: |
| ![Cluster Concept](docs/media/concept-cluster.jpg) | ![Sanctuary Concept](docs/media/concept-sanctuary.jpg) | ![Seasons Concept](docs/media/concept-seasons.jpg) |

> See [NARRATION-SCRIPT.md](docs/demo/NARRATION-SCRIPT.md) for the timed demo walkthrough script.

---

## Features
- **Tactile Care Mini-Games**:
  - **Cooling & Dust**: Scrub vents, blast compressed air, and reseat fans.
  - **Patching & Security**: Zap incoming DDoS packets and swipe right to apply security patches.
  - **Storage & Logs**: Incinerate `/var/log` blocks and defragment storage rows.
  - **Cables & Power**: Drag-and-snap animated Bezier power cables and crank the UPS during brownouts.
- **Daily Tasks, Streaks & GitHub Sync**:
  - Complete 3 daily tasks for Compute Credits, unlock the Bonus Chest, and protect your streak with Streak Freezes.
  - Optional **GitHub Public Activity Sync** awards daily bonus credits and tracks your coding streak.
- **Multi-Server Cluster & Retired Sanctuary**:
  - Run up to **4 concurrent servers**, load-balance vitals across nodes, and retire Stage-4 legends into an animated **Sanctuary**.
- **Customization & Seasonal Loop**:
  - Procedural Shop with **2,300+ template combinations**, purchasable backgrounds, wearable accessories, realistic server consumables (`Backup Snapshot`, `Log Archive`, `Coolant Flush`, `Data Packets`), and an **Animal Crossing–style year-round seasonal loop** with 12 monthly events.
- **Android Widgets, Notifications, Backups & Dark Mode**:
  - Interactive 2×2 and 4×2 home screen widgets with live equipped accessories, configurable Duolingo-style notifications, JSON save export/import, responsive portrait & landscape layouts, and `System / Light / Dark` themes.

---

## Building & Testing
Requires **JDK 21** and Android SDK (`compileSdk 36`, `minSdk 26`).

```bash
./gradlew testDebugUnitTest assembleDebug --console=plain
```

---

## Support & Donate
If you enjoy **My Little Server** and want to support continued development:
- **Ko-fi**: [ko-fi.com/Z8Z5CR3S](https://ko-fi.com/Z8Z5CR3S)
- **Venmo (Send/Donate only)**: [venmo.com/ciscodg?txn=pay](https://venmo.com/ciscodg?txn=pay)

---

## License & Attribution
Licensed under the **GNU General Public License v3.0 (GPLv3)** — see [LICENSE](LICENSE) and [NOTICE](NOTICE).
Original concept, design, and implementation by **franciszver (daedalusapps)**. You are free to fork and expand this project under the terms of the GPLv3 while preserving original attribution.
