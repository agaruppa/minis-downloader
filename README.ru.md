[English](README.md) | Русский

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/icon.png" width="96" height="96" alt="Minis Downloader icon" />
</p>

<h1 align="center">Minis Downloader (DM)</h1>

<p align="center">
  Свободный менеджер загрузок для Android с многопоточным скачиванием, SAF и <b>удалённым управлением ИИ-агентами через MCP</b><br />
  <sub>Часть Minis App Suite · GNU GPL-3.0-only</sub>
</p>

- **Пакет:** `com.tachibana.downloader`
- **Версия:** 2.2 (versionCode 19)
- **Разработчик:** `agaruppa` (Minis App Suite)
- **Репозиторий F-Droid:** https://agaruppa.github.io/fdroid/
- **Obtainium:** добавьте `https://github.com/agaruppa/minis-downloader`

## Возможности

- **Единый фирменный стиль и 2-уровневые настройки Minis App Suite** — светлая, тёмная и AMOLED-чёрная темы, скруглённые карточки, нижние шторки, адаптивная и монохромная (Android 13+) иконки.
- **Удалённое управление ИИ-агентами через MCP (HTTP JSON API)** — встроенный локальный сервер на `127.0.0.1:8799` с Bearer-токеном позволяет ИИ-агентам и MCP-мостам ставить загрузки в очередь, ставить на паузу, возобновлять, ограничивать скорость и проверять статус в фоне без открытия UI.
- **Надёжные загрузки** — многопоточное скачивание, пауза/возобновление, выбор папки через Android SAF, контроль Wi-Fi/батареи и встроенный браузер.

## Удалённое управление агентами (MCP / HTTP JSON API)

Настраивается в разделе **Настройки → MCP и управление агентами** (токен копируется в одно нажатие):

- Адрес: `http://127.0.0.1:8799` (только loopback, наружу не слушает)
- Авторизация: `Authorization: Bearer <token>`
- Эндпоинты: `GET /status`, `GET /list`, `POST /add`, `POST /pause`, `POST /resume`, `POST /remove`, `POST /limit`, `POST /open_ui`.

## Лицензия и происхождение

Minis Downloader (DM) распространяется под свободной лицензией **GNU General Public License v3.0 (`GPL-3.0-only`)** — см. [LICENSE](LICENSE).

Приложение основано на открытом исходном коде **Download Navi** (GPL-3.0, оригинал © Yaroslav Pronin), переработано и развивается **agaruppa** в составе **Minis App Suite**.
