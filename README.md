English | [Русский](README.ru.md)

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/icon.png" width="96" height="96" alt="Minis Downloader icon" />
</p>

<h1 align="center">Minis Downloader (DM)</h1>

<p align="center">
  Open-source Android download manager with multi-thread downloads, SAF storage, and <b>remote control by AI agents via MCP</b><br />
  <sub>Part of the Minis App Suite · GNU GPL-3.0-only</sub>
</p>

<p align="center">
  <a href="https://github.com/agaruppa/minis-downloader/releases/latest"><img src="https://img.shields.io/github/v/release/agaruppa/minis-downloader?label=Release&color=111111" alt="Latest Release" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-blue.svg" alt="License: GPL-3.0" /></a>
  <img src="https://img.shields.io/badge/Android-5.0%2B-3DDC84" alt="Android 5.0+" />
</p>

- **Package:** `com.tachibana.downloader`
- **Version:** 2.2 (versionCode 19)
- **Developer:** `agaruppa` (Minis App Suite)
- **F-Droid repository:** https://agaruppa.github.io/fdroid/
- **Obtainium:** add `https://github.com/agaruppa/minis-downloader` directly

## Highlights

- **Unified Minis App Suite UI & 2-level Settings Hub** — clean light/dark/AMOLED themes, rounded cards, bottom sheets, adaptive & Android 13 Material You monochrome icons.
- **Remote control by AI agents via MCP (Local HTTP JSON API)** — runs a foreground loopback server (`127.0.0.1:8799`, configurable port) secured by a 256-bit Bearer token so local AI agents or MCP bridges can manage downloads headlessly without opening the UI.
- **Reliable Downloads** — multi-part HTTP/HTTPS downloads, pause/resume, speed limits, Wi-Fi-only & battery rules, Android Storage Access Framework (SAF) directory selection, and built-in browser.

## Remote Control for AI Agents (MCP / HTTP JSON API)

Enable and configure under **Settings → MCP & Agent API** (copy the Bearer token with one tap).

- Base URL: `http://127.0.0.1:8799` (loopback only, never exposed to LAN)
- Auth header: `Authorization: Bearer <token>`

| Method & Path | Purpose |
|---|---|
| `GET /status` | Engine state, active/queued/finished counters |
| `GET /list` | Full list of downloads with progress & status |
| `POST /add` | Enqueue download (`{"url": "https://...", "name": "..."}`) |
| `POST /pause` | Pause download by ID or all |
| `POST /resume` | Resume download by ID or all |
| `POST /remove` | Remove download from list / storage |
| `POST /limit` | Update download speed limit |
| `POST /open_ui` | Bring Minis Downloader UI to the foreground |

## Building Offline

Requires JDK 21 and Android SDK build-tools (`aapt2`, `d8`, `zipalign`, `apksigner`, `dexdump`):

```sh
sh build.sh
```

## License & Attribution

Minis Downloader (DM) is free software licensed under the **GNU General Public License v3.0 (`GPL-3.0-only`)** — see [LICENSE](LICENSE).

This project is a derivative work based on the open-source **Download Navi** codebase (GPL-3.0, original copyright © Yaroslav Pronin), substantially reworked and maintained by **agaruppa** as part of the **Minis App Suite** (alongside [Minis Launcher](https://github.com/agaruppa/minis-launcher), [Minis News](https://github.com/agaruppa/minisnews), [Minis Weather](https://github.com/agaruppa/minis-weather), and [SysLine](https://github.com/agaruppa/sysline)).
