# Notes Far Away — Android App

Native Android companion for the Notes From Far Away LAN server.

## Features

| Feature | Online | Offline |
|---------|--------|---------|
| View all notes | ✅ | ✅ (cached) |
| Read a note | ✅ | ✅ (cached) |
| Create note | ✅ | ❌ FAB hidden |
| Edit note | ✅ | ❌ edit button hidden |
| Delete note | ✅ | ❌ |
| Copy note body | ✅ | ✅ always |
| Theme / columns | ✅ synced | ✅ local |
| Export notes | ✅ opens browser | ❌ |

Offline mode shows an amber banner with the last-sync timestamp.
Notes are cached in a local SQLite database via Room and survive reboots.

## Requirements

- Android Studio Hedgehog (2023.1.1) or newer
- Android SDK 35
- Minimum Android version: **8.0 (API 26)**
- Your Notes Far Away LAN server running (see root `README.md`)

## Build & Run

```bash
# Open Android Studio → File → Open → select the mobile/ directory
# Connect a physical device or start an emulator
# Press Run ▶
```

Or from the command line:

```bash
cd mobile
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

## First-time setup

1. Start the Notes server (`docker compose up -d` from the project root)
2. Open the app — you'll see the **Connect to Your Server** screen
3. Enter the server URL: `http://<your-LAN-IP>:6970`
4. Enter your master password and tap **Connect**
5. Notes sync automatically; offline cached reads work from then on

The server URL can be changed later in **Settings → Server URL**.

## Architecture

```
ui/
├── screens/          Composable screens (one per route)
├── components/       Reusable Compose widgets
├── viewmodel/        HiltViewModels
└── theme/            Material 3 colour schemes (Citrus Dream + Void Elegance)

data/
├── local/            Room entity, DAO, Database
├── remote/           Retrofit service + OkHttp interceptors
├── preferences/      DataStore (server URL, token, theme, columns, lastSync)
└── repository/       NoteRepository — single source of truth

di/                   Hilt modules (Database, Network, Preferences)
util/                 ConnectivityObserver, DateUtils
```

## Themes

| Theme | Scheme | Key colour |
|-------|--------|-----------|
| Citrus Dream (Light) | M3 lightColorScheme | `#E8500A` blazing orange |
| Void Elegance (Dark) | M3 darkColorScheme  | `#06B6D4` electric cyan |

The theme follows whatever is set on the server (synced on login).
Toggle it in **Settings → Theme**.

## Notes on HTTP

The app uses plain HTTP to talk to the LAN server.
`network_security_config.xml` permits cleartext traffic to all hosts.
To use HTTPS, place the server behind a reverse proxy (Caddy, nginx, Traefik)
and remove the cleartext permission from that config file.
