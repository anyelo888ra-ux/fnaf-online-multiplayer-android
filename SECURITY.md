# Security Policy

## Supported Versions

| Version | Supported |
| ------- | --------- |
| 1.0.x   | Yes       |

## Reporting a Vulnerability

If you discover a security vulnerability—such as unsafe WebSocket message parsing, microphone capture leaks, credential exposure, or Denial-of-Service vectors in room packet handling—please **do not** open a public issue with exploit details.

Instead:
1. Open a private GitHub Security Advisory on this repository, or contact the repository maintainers directly.
2. Include steps to reproduce, affected files/packages (`network/`, `audio/`, `permissions/`), and any suggested patch.

## Security & Privacy Commitments
- **Microphone Access (`RECORD_AUDIO`):** Audio is only captured when the user explicitly grants runtime permission and actively engages Push-To-Talk or Open-Mic mode. No background recording occurs when the app is minimized or muted.
- **No Hardcoded Secrets:** Release signing keys (`KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_PASSWORD`) are injected exclusively through GitHub Actions encrypted secrets and never committed to git.
- **Cross-Play Server Endpoints:** Players should prefer `wss://` (TLS-encrypted WebSockets) when connecting over public networks; `ws://` is intended only for trusted local LAN / emulator cross-play testing.
