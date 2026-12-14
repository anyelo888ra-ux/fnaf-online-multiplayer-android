# Changelog

All notable changes to this unofficial open-source Android port of **FNAF Online Multiplayer** (originally by BrianMPZ) will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-12-14

### Added
- Full **7-Night progression system** (`Night 1` through `Night 7`, including `NIGHT SIX!?` and `20/20` overtime scaling) with persistent completion stars and unlock tracking in `DataStore` (`ServerSettingsStore`).
- Authentic role mechanics across **Security Office**, **Parts & Service**, **Backstage**, **Janitor's Closet**, **Purple Guy**, and **Spectate (Sit Out)**—including Music Box winding, 4-digit Security Codes, Reserve Power routing & `<120°C` heat management, Terminal Cipher override, Prototype Endo-01 shocks & system reboots, Golden Freddy Mask oxygen/exposure, Audio Lure diminishing efficiency, Motion Sensor toggle, and hourly Purple Orbs.
- Dynamic procedural Compose `Canvas` CCTV feed renderer (`CameraTabletOverlay`) with Night Vision toggle, Show Stage spotlights, Pirate Cove curtains, corridor flickering, Backstage Endo-01 proximity zone, Kitchen audio oscilloscope, and animatronic silhouettes.
- Lobby parity upgrades: Public/Private rooms with password support, 9 lobby languages (`ENG/SPA/POR/RUS/FRA/POL/DEU/JPN/CHN`), Shuffle Roles, Purple Guy threat strength slider, and in-lobby chat.
- Safety & accessibility suite: Flashing lights launch warning, 5-page **How To Play Manual**, 7-Night Stats tracker, and Settings toggles (*Remove Triggering Flashing*, *Remove Static Effect*, *Replace Jumpscare Sound*, *Disable Voice Chat SFX*, *Unlock All 7 Nights*).
- Independent GitHub Pages static website (`index.html`, `download.html`, `changelog.html`, `site.css`).
- Runtime `RECORD_AUDIO` permission flow (`PermissionManager`), `AudioRecord` PTT/Open-Mic controller (`VoiceCommsController`), open-source docs (`LICENSE`, bilingual `README.md`, `CONTRIBUTING.md`, `SECURITY.md`), and custom GitHub Actions APK Release workflow (`.github/workflows/release.yml`).
