# Product Requirements Document (PRD): My Little Server

| Field | Details |
| :--- | :--- |
| **Product Name** | My Little Server |
| **Platform** | Mobile App (iOS & Android — Portrait, Touch-First + Interactive Home Screen Widgets) |
| **Genre** | Virtual Pet / Tamagotchi Simulation & Casual Maintenance |
| **Author** | [Your Name] |
| **Status** | Approved Baseline v1.1 |
| **Target Release** | V1 (Pure Game Mode + Interactive Widgets + Serverless Social) -> V2 (Real-World Homelab & Focus Tie-In) |
| **Monetization** | Free-to-Play with Cosmetic Rack Skins & One-Time Paid Pro/Supporter Unlock |

---

## 1. Executive Summary
**My Little Server** is a mobile Tamagotchi-style virtual pet game starring an expressive, anthropomorphic 19-inch **Server Rack** ("Rackie"). Players keep their server healthy, cool, patched, and tidy through quick, tactile touch-screen micro-interactions and one-tap Home Screen widget actions anchored to real-world time. V1 launches as a standalone offline-first game featuring two selectable difficulty modes (**Cozy Uptime** vs. **Hardcore Sysadmin**), procedural retro audio, serverless QR/link rack sharing, and a cosmetic skin economy, followed by V2, which unlocks optional real-world tie-ins for homelab monitoring and Pomodoro focus sessions.

---

## 2. Problem Statement & Opportunity
* **The Problem:** Existing virtual pet apps rely heavily on generic animal mascots or guilt-driven habit checklists, while tech and IT enthusiasts lack a playful, low-friction companion game that celebrates server culture, homelabs, and uptime rituals.
* **The Opportunity:** Combine proven time-gated Tamagotchi retention loops with relatable sysadmin humor (thermal throttling, dust bunnies, cable spaghetti, DDoS waves, and "magic smoke") in a touch-native mobile experience with interactive widgets, serverless social sharing, and zero pay-to-win mechanics.

---

## 3. Target Audience & Personas
* **Persona 1: The Cozy Tech Enthusiast (Primary — V1):** Enjoys casual mobile games, cute desk aesthetics, RGB setups, and low-stress daily check-ins (2–4 sessions/day, 30–90 seconds each, plus quick Home Screen widget taps).
* **Persona 2: The Homelabber / Sysadmin (Secondary — V1 & Core V2):** Appreciates authentic IT jokes, 99.999% uptime streaks, Hardcore mode stakes, and V2 webhook/telemetry integration with real servers.

---

## 4. Goals & Success Metrics

| Metric Type | Metric Name | Target (30 Days Post-Launch) |
| :--- | :--- | :--- |
| **Engagement** | Daily Active Check-Ins (App + Interactive Widget Taps) | 3.0+ interactions/day |
| **Retention** | Day-7 / Day-30 Retention | >= 35% D7 / >= 15% D30 |
| **Monetization** | Conversion to One-Time Paid Unlock or Cosmetic Pack | >= 4% of active players |
| **Guardrail** | Notification Opt-Out / Uninstall Rate | < 10% opt-out in first 7 days |

---

## 5. Scope & Roadmap

### V1: Pure Game Mode (MVP)
* **Anthropomorphic Server Rack Mascot:** 2D rigged vector/chibi character (Rive/Spine) with an LCD face display, blinking drive LEDs, articulating side panels, and swappable chassis skins.
* **Two Selectable Game Modes:** **Cozy Mode** and **Hardcore Mode** (chosen at onboarding; switchable when provisioning a new rack).
* **All 5 Core IT Maintenance Loops:** Cooling & Dusting, Patching & Security, Storage & Logs, Cable Management & Power, and Hardware Evolution.
* **Touch-Screen Micro-Interactions:** Multi-touch gestures (swiping, scrubbing, pinching, dragging, tapping) tailored for mobile screens.
* **Interactive OS Widgets:** iOS (`WidgetKit` / `AppIntents`) and Android (`Jetpack Glance`) Home Screen widgets showing live rack face, temperature, uptime counter, and one-tap quick actions (**Quick Dust** & **Ping**).
* **Procedural Retro Audio:** Lightweight synthesized 8-bit POST beeps, chirps, and dynamic fan-speed hums—zero voice acting or localization overhead.
* **Serverless Async Social (QR / Share Links):** Stateless URL/QR encoding allowing players to view friends' racks, send a remote "Ping" heart/packet, and leave a short sticky note on their chassis without requiring user accounts or a backend database.
* **Monetization:** Free base game + cosmetic rack skins/accessories + single one-time paid "Root Access Edition" unlock.

### V2: Real-World Tie-In (Planned Post-Launch)
* **Focus / Do-Not-Disturb Mode:** Starting a 25–90 minute focus timer spins up a heavy "Render/Compile Job" on the rack; leaving the app interrupts the job and causes thermal spikes.
* **Real Homelab / Server Telemetry Integration:** Optional read-only webhook / REST endpoint (e.g., Prometheus, Uptime Kuma, Netdata, or custom JSON push) so the virtual rack's mood, fan speed, and alerts mirror the user's real home server or PC metrics.

---

## 6. Game Modes: Cozy vs. Hardcore

Players choose their operational SLA (Service Level Agreement) when booting their first rack:

| Feature | Cozy Mode ("Home Lab") | Hardcore Mode ("Production Prod") |
| :--- | :--- | :--- |
| **Stat Decay Speed** | Gentle (12–24 hours from 100% to warning threshold). | Fast & demanding (4–8 hours; active traffic spikes). |
| **Neglect Consequence** | **Thermal Throttling:** Rack sweats, fans whir loudly, LCD face looks dizzy/grumpy, and XP/coin generation slows to 25%. | **Kernel Panic & Magic Smoke:** Unattended critical alerts trigger a BSOD; 24h in BSOD bricks the hardware permanently. |
| **Recovery Mechanic** | Always recoverable via basic care actions—zero permanent loss. | Requires an emergency **Cold Reboot** mini-game; if bricked, the rack retires to a "Hall of Fallen Hardware" and player must provision a new Tier-1 rack. |
| **Sleep / Quiet Hours** | Automatic overnight maintenance window (stats pause while user sleeps). | 24/7 global traffic; players must enable "Load Balancer / Vacation Mode" (earned in-game) before stepping away. |
| **Exclusive Rewards** | Cozy desk backgrounds, plushie toppers, pastel chassis skins. | Exclusive "Five Nines (99.999%)" golden rack badges, overclocked RGB skins, and leaderboard streaks. |

---

## 7. Core IT Maintenance Loops & Touch-Screen Controls

The server rack tracks **4 primary live meters** (`0%–100%`) plus **Progression XP**:

### Loop 1: Cooling & Dusting (Thermal Meter)
* **Decay Trigger:** Dust accumulates over time and during high-traffic events, raising internal temperature (`35°C` nominal -> `95°C` throttling).
* **Touch-Screen & Widget Interaction:**
  * **Home Screen Widget:** One-tap **"Quick Dust"** button blasts light surface dust without opening the app (4-hour cooldown).
  * **Swipe / Scrub** across intake vents to wipe away dust bunnies.
  * **Tap & Hold** compressed air can to blast dust out of heatsink fins (uses device haptic feedback).
  * **Two-Finger Pinch/Rotate** to reseat a wobbly cooling fan.

### Loop 2: Patching & Security (Integrity Meter)
* **Decay Trigger:** Pending OS updates queue up daily; random "Script Kiddie" or "DDoS Wave" events probe the firewall.
* **Touch-Screen Interaction:**
  * **Tap** incoming malicious red packets before they hit the firewall shield during a 10-second mini-wave.
  * **Swipe-to-Confirm** security patches and watch a live progress bar reboot services.

### Loop 3: Storage & Logs (Capacity Meter)
* **Decay Trigger:** `/var/log` files and cache bloat passively as the server processes fictional user requests.
* **Touch-Screen Interaction:**
  * **Flick / Drag** bloated log blocks into the `/dev/null` trash incinerator.
  * **Tap-and-Drag** fragmented data blocks into contiguous rows in a quick 5-second defrag puzzle.

### Loop 4: Cable Management & Power (Stability Meter)
* **Decay Trigger:** Cables gradually loosen or tangle; periodic brownouts drain the Uninterruptible Power Supply (UPS).
* **Touch-Screen Interaction:**
  * **Drag & Snap** color-coded Ethernet/fiber patch cables into matching ports (with magnetic snap haptics).
  * **Tap Rhythmically** on a hand-crank generator or swipe a battery pack in to recharge the UPS during a blackout event.

### Loop 5: Hardware Upgrades & Branching Evolution (Progression)
* **Progression Trigger:** Maintaining high average uptime and clean stats earns **Compute Credits** and XP.
* **Evolution Stages:**
  1. **Stage 1 (Boot):** Raspberry Pi / Mini-PC on a cardboard box.
  2. **Stage 2 (Tower):** Desktop Tower Server under a desk.
  3. **Stage 3 (Half-Rack):** 12U Open-Frame Rack with blinking switches.
  4. **Stage 4 (Branching Full 42U Rack):** Evolves based on care style—e.g., **AI GPU Cluster** (high cooling care), **Fortress Mainframe** (high security care), or **Retro Blade Server** (balanced classic care).

---

## 8. Audio, Interactive Widgets & Serverless Social Specs

### Procedural Retro Audio Design
* **Zero-Asset / AI-Friendly Pipeline:** Uses lightweight synthesized square/triangle-wave audio triggers (or generated retro SFX banks) for motherboard POST beeps, happy 8-bit chirps, error buzzers, and pitch-shifted pink noise that scales smoothly with internal fan RPM.
* **Respects OS Mute Switch:** Automatically honors silent mode and includes independent sliders for SFX and ambient fan hum.

### Interactive Home Screen Widgets (Quality of Life)
* **Small Widget (2x2):** Live animated-frame LCD face, current temperature (`°C`), and a single **"Ping"** button (gives a minor happiness/morale boost).
* **Medium Widget (4x2):** Rack preview, Thermal & Integrity bars, uptime counter, and two quick-action buttons: **"Quick Dust"** and **"Ping"**.
* **Sync Behavior:** Widget actions execute in the background via native OS intents, update the local save state immediately, and trigger a subtle haptic confirmation tick.

### Serverless Async Social (QR & Share Links)
* **Zero-Backend Architecture:** Generating a "Rack Card" encodes the player's Rack Name, Evolution Stage, Skin ID, Uptime Streak, and current mood into a compact, signed Base64 URL and QR code.
* **Visiting & Sticky Notes:** Opening a friend's link/QR renders an interactive visitor view of their rack where you can tap **"Send Ping"** (generates a return deep-link or sticker code) and attach a pre-moderated or short custom **Sticky Note** (up to 40 characters) onto their rack's side panel.

---

## 9. V1 vs. V2 Architecture Comparison

| System Layer | V1: Standalone Game Mode | V2: Real-World Tie-In Extension |
| :--- | :--- | :--- |
| **Simulation Engine** | Local deterministic clock-delta engine (`elapsed_time * decay_rate`) calculated on app foreground, widget tap, and background refresh. | Hybrid engine: switches between **Game Sim** and **External Telemetry Listener** per rack profile. |
| **Event Source** | Procedural RNG event scheduler (traffic spikes, dust accumulation, simulated DDoS). | **Focus Timer** (local OS timer + Screen Time/Focus state) OR **Webhook/API Poller** (CPU %, RAM %, Disk %, Ping latency). |
| **Alerting & Widgets** | Local scheduled push notifications (capped at max 2/day in Cozy, critical-only in Hardcore) + interactive Quick Dust/Ping widgets. | Real-time push alerts and live widget status shifts when connected homelab metrics cross user-defined thresholds. |
| **Privacy & Auth** | 100% offline-first local save + serverless QR/URL social sharing (optional iCloud / Google Play Games cloud backup). | Read-only API tokens stored in iOS Keychain / Android Keystore; zero telemetry stored on developer servers. |

---

## 10. Monetization & Economy Design
* **Free Download:** Full access to V1 gameplay, both Cozy and Hardcore modes, all 5 maintenance loops, interactive widgets, QR rack sharing, and earnable base rack skins via Compute Credits.
* **Cosmetic Rack Skins & Room Themes (IAP):**
  * Individual cosmetic packs ($0.99–$2.99): *1990s Beige Tower*, *Cyberpunk Neon Liquid-Cooled*, *Wooden Cozy Cabin Rack*, *Transparent Game Boy Atomic Purple*, and *Cat-Ear Bezel*.
  * Zero pay-to-win stat boosters or energy timers; Hardcore mode streaks cannot be bought.
* **One-Time Paid Unlock — "Root Access Edition" ($4.99 one-time):**
  * Unlocks multiple simultaneous server racks (manage a Cozy rack and a Hardcore rack side-by-side).
  * Unlocks custom LCD face pixel editor, extra sticky-note styles, and advanced color themes.
  * Includes V2 Real-World Homelab Telemetry & Focus Mode integration upon release.

---

## 11. Non-Functional & Touch-Screen Requirements
* **Touch-Screen Ergonomics:**
  * Designed for **one-handed portrait play** with primary interaction zones in the lower 70% of the viewport.
  * Minimum touch target size of **48x48 dp / 44x44 pt** for all ports, dust bunnies, and widget buttons.
  * Full support for **multi-touch gestures** (pinch-to-zoom into internal components, two-finger fan spin, multi-finger packet tapping) and native **Core Haptics / Android VibrationEffect** feedback (e.g., subtle clicks when snapping RJ45 cables, rumble during fan spin-up).
* **Animation & Performance:**
  * Character and chassis rendered via **2D skeletal vector rigging (Rive or Spine)** at 60 FPS, using modular attachment slots for skins and LCD facial expressions to minimize memory footprint (< 150 MB app size).
* **Offline Resilience:**
  * V1 runs 100% offline with tamper-resistant monotonic clock validation to prevent accidental time-zone bugs while traveling.
* **Accessibility:**
  * Color-blind safe cable shapes/icons (not color alone) for cable-matching mini-games, plus a "Tap Alternative" toggle for swipe/scrub gestures.

