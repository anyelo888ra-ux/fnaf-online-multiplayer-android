# FNAF Online Multiplayer — Unofficial Android Port (Kotlin)

> **DISCLAIMER / AVISO IMPORTANTE**
>
> **EN:** This repository is an **unofficial, open-source community port for Android** of **FNAF Online Multiplayer**, originally created for PC by **BrianMPZ**. It is not affiliated with, endorsed by, or officially connected to BrianMPZ or Scott Cawthon. All credit for the original game concept, mechanics, and PC releases belongs to **BrianMPZ**.
>
> **ES:** Este repositorio es un **port comunitario no oficial y de código abierto para Android** de **FNAF Online Multiplayer**, creado originalmente para PC por **BrianMPZ**. No está afiliado ni respaldado oficialmente por BrianMPZ ni Scott Cawthon. Todo el crédito por el concepto original, mecánicas y versiones de PC pertenece a **BrianMPZ**.

---

## Original PC Releases by BrianMPZ / Versiones Originales de PC

- **Game Jolt Page:** https://gamejolt.com/games/fnaf-online/963459
- **Game Jolt PC Build Download (#2100494):** https://gamejolt.com/get/build?game=963459&build=2100494
- **itch.io Page:** https://brian-mpz.itch.io/fnaf-online

---

## English Documentation

### Overview
**FNAF Online Mobile** brings the asymmetric multiplayer survival horror experience of *FNAF Online Multiplayer* to Android phones, tablets, and Android emulators (such as LDPlayer), built natively with **Kotlin**, **Jetpack Compose**, **OkHttp WebSockets**, **Moshi**, and **Android AudioRecord**. The repository also includes an independent **GitHub Pages static website** (`index.html`, `download.html`, `changelog.html`).

### Key Features
1. **Cross-Play Server-Authoritative Architecture (No P2P)**
   - Connects directly to configurable WebSocket server endpoints (`ws://` or `wss://`) with public/private lobby visibility, room passwords, 9 lobby languages (`ENG`, `SPA`, `POR`, `RUS`, `FRA`, `POL`, `DEU`, `JPN`, `CHN`), Shuffle Roles, in-lobby chat, and exponential-backoff reconnection.
   - Includes an explicit **Solo Shift (Offline Practice)** mode for testing all 7 nights and roles offline.

2. **Full 7-Night Progression & Authentic Role Parity**
   - **7 Nights (Night 1 – Night 7):** Escalating animatronic aggression, power drain multipliers, **NIGHT SIX!?**, and **Night 7 (20/20)** with persistent completion stars in DataStore (plus an optional *Unlock All 7 Nights* setting).
   - **Security Office:** Monitor 11 procedural CCTV cameras (`CAM 1A`–`CAM 7`) with Night Vision mode, seal Left/Right blast doors, toggle corridor lights, wind Freddy's Music Box, flash Foxy, and authorize timed 4-digit Security Codes.
   - **Parts & Service:** Transfer +10% Reserve Power to the grid, manage thermal limits (`<120°C`), vent heat, and solve terminal override ciphers.
   - **Backstage:** Crank auxiliary generators (`+7% Power`), reboot offline facility nodes, and shock Prototype Endo-01 near the floor X marker.
   - **Janitor's Closet:** Manage Golden Freddy Suit oxygen, pull down the mask against closet exposure, toggle Motion Sensors, and deploy Audio Lures.
   - **Purple Guy & Spectator:** Spend hourly Purple Energy Orbs to jam CCTV feeds, inject Security Codes, and surge threats, or sit out in **Spectate** mode hazard-free.

3. **Procedural Dynamic Camera Feeds & Accessibility**
   - Multi-layer Compose `Canvas` CCTV scenes with spotlights, Pirate Cove curtains, corridor flickering, Backstage Endo-01 proximity tracking, Kitchen audio waveforms, and glowing animatronic silhouettes.
   - Includes a launch Flashing Lights notice, a 5-page **How To Play Manual**, and Settings toggles for **Remove Triggering Flashing**, **Remove Static Effect**, **Replace Jumpscare Sound**, and **Disable Voice Chat SFX**.

4. **Microphone Permission & Push-To-Talk (PTT) Voice Comms**
   - Runtime `RECORD_AUDIO` authorization dialog with clear rationale and muted fallback.
   - Hold-to-talk **PTT** or **Open Mic** toggle on the HUD with live RMS microphone level meter and speakerphone/earpiece routing.

### Independent Static Website (GitHub Pages Ready)
Root-level static files work out of the box when **Settings → Pages → Deploy from branch (`main` / `/ (root)`)** is enabled on GitHub:
- `index.html`: Project hub, 7-night progression table, role breakdown, and BrianMPZ links.
- `download.html`: GitHub Releases APK download links, sideloading & LDPlayer emulator guide, and PC build link.
- `changelog.html`: Version history and release highlights.
- `site.css`: Shared responsive dark CRT terminal styling.

### Build Locally
```bash
# Run unit & Robolectric tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug
```
Output APK path: `app/build/outputs/apk/debug/app-debug.apk`

### Automated GitHub Releases
Use **Actions → Build & Publish Android APK Release → Run workflow** (`workflow_dispatch`) to enter a custom **Release Title**, **Version Tag** (e.g. `v1.0.0`), and **Release Notes**, or push a tag matching `v*`.

---

## Documentación en Español

### Descripción General
**FNAF Online Mobile** adapta la experiencia multijugador asimétrica de terror y supervivencia de *FNAF Online Multiplayer* a teléfonos Android, tabletas y emuladores Android (como LDPlayer), desarrollado de forma nativa en **Kotlin**, **Jetpack Compose**, **OkHttp WebSockets**, **Moshi** y **AudioRecord**, acompañado de un sitio web estático independiente (`index.html`, `download.html`, `changelog.html`) listo para **GitHub Pages**.

### Características Principales
1. **Arquitectura Cross-Play Basada en Servidor (Sin P2P):** Conexión WebSocket (`ws://`/`wss://`), salas públicas/privadas con contraseña, 9 idiomas de sala, chat en lobby y reconexión automática, además de modo **Solo Shift (Práctica Offline)**.
2. **Progresión Completa de 7 Noches y Roles Fieles al Original:** Noches 1 a 7 (incluyendo *NIGHT SIX!?* y *Night 7 20/20*), Guardia de Seguridad (cámaras con visión nocturna, puertas, caja musical de Freddy, códigos de seguridad), Parts & Service (energía de reserva, temperatura <120°C y cifrado), Backstage (generador, reinicio de sistemas y descargas a Endo-01), Janitor's Closet (oxígeno, máscara, sensor de movimiento y señuelos), Purple Guy y Espectador.
3. **Cámaras Procedurales Dinámicas y Accesibilidad:** Gráficos de CCTV generados dinámicamente en `Canvas`, aviso de luces intermitentes, manual de 5 páginas y opciones para desactivar destellos, estática, sonidos fuertes de jumpscare y efectos de voz.
4. **Permiso de Micrófono (`RECORD_AUDIO`) y Voz (PTT):** Botón Push-To-Talk / Micrófono Abierto con medidor de nivel en vivo y enrutamiento de altavoz.

### Compilación Local y Sitio Web
```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```
El APK generado se guarda en `app/build/outputs/apk/debug/app-debug.apk`. Activa **GitHub Pages** desde la raíz del repositorio para publicar `index.html`, `download.html` y `changelog.html`.
