# Contributing to FNAF Online Mobile

Thank you for helping improve this unofficial open-source Android port of **FNAF Online Multiplayer** (original PC game by **BrianMPZ**)!

## Attribution & Scope
- Please keep all unofficial port disclaimers and credits to **BrianMPZ** intact in the UI and documentation:
  - Game Jolt: https://gamejolt.com/games/fnaf-online/963459
  - itch.io: https://brian-mpz.itch.io/fnaf-online
- Do **not** commit copyrighted assets ripped from proprietary builds; use original/open-source assets or procedural graphics/audio.

## Development Setup
1. Install JDK 17 (or JDK 21) and Android SDK (API 36).
2. Clone the repository and build locally:
   ```bash
   ./gradlew testDebugUnitTest
   ./gradlew assembleDebug
   ```
3. Never commit `*.jks`, `*.keystore`, or `.env` files containing private secrets.

## Code Guidelines
- Keep code modular across `ui/`, `game/`, `network/`, `audio/`, and `permissions/`.
- Follow Jetpack Compose Material 3 conventions and keep interactive touch targets at least `48.dp`.
- Maintain strict separation between network protocol models (`NetworkModels.kt`) and UI state.
- Add unit or Robolectric tests under `app/src/test/` for new protocol packets, power calculations, or role mechanics.

## Pull Request Checklist
- [ ] `./gradlew testDebugUnitTest` passes
- [ ] `./gradlew assembleDebug` succeeds without warnings or errors
- [ ] `CHANGELOG.md` updated under `[Unreleased]`
- [ ] UI strings placed in `res/values/strings.xml` where appropriate
