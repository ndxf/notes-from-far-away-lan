# Notes From Far Away LAN

A local-first, single-user note-taking web application designed to run entirely over a LAN.
No cloud. No accounts. Just fast, beautiful notes.

## Features

- **Single-user password authentication** — bcrypt-hashed, JWT sessions
- **Rich note editor** — auto-save, inline title editing, copy-to-clipboard
- **Masonry card grid** — 1–5 configurable columns
- **Two themes** — "Citrus Dream" (light) + "Void Elegance" (dark)
- **Export** — download all notes as `notes-export.json`
- **Fully offline** — zero external services, runs on your LAN

---

## Configuration

All runtime settings live in a single `.env` file at the project root.

```bash
cp .env.example .env
# then edit .env as needed
```

| Variable    | Default       | Description                                              |
|-------------|---------------|----------------------------------------------------------|
| `PORT`      | `3000`        | Port Node.js listens on (inside container and locally)   |
| `HOST_PORT` | `3000`        | Port exposed on your host machine (change if 3000 is taken) |
| `DATA_DIR`  | `./data`      | Path to the directory that holds `notes.db`              |
| `NODE_ENV`  | `development` | `development` enables CORS + dotenv; `production` serves the built frontend |

> **Docker:** `docker-compose.yml` reads `HOST_PORT` and `PORT` from `.env` automatically.
> `NODE_ENV` and `DATA_DIR` are hardcoded to production values inside the container — you do not need to change them for Docker use.

> **Local dev:** the backend loads the root `.env` via `dotenv` at startup.
> `DATA_DIR` is resolved relative to the directory the backend process starts from (`backend/`), so the default `./data` creates `backend/data/`.

---

## Quick Start

### Docker (recommended)

```bash
# 1. Copy and (optionally) edit the env file
cp .env.example .env

# 2. Build and start
docker compose up --build -d

# 3. Follow logs
docker compose logs -f

# 4. Stop
docker compose down
```

App available at **http://localhost:3000** (or the `HOST_PORT` you set) and at
**http://YOUR-LAN-IP:HOST_PORT** from any device on the same network.

On first launch you will be prompted to set a master password.
Notes are persisted in `./data/notes.db` on the host (Docker volume mount).

---

### Local Development

**Prerequisites:** Node.js 20+

```bash
# 1. Copy the env file
cp .env.example .env          # edit if needed — NODE_ENV=development is the default

# 2. Install dependencies
cd backend && npm install && cd ..
cd frontend && npm install && cd ..

# 3. Terminal A — Express API (port from PORT in .env, default 3000)
cd backend && npm run dev

# 4. Terminal B — Vite dev server (port 5173, proxies /api → backend)
cd frontend && npm run dev
```

| URL                        | What                          |
|----------------------------|-------------------------------|
| http://localhost:5173      | Frontend (Vite hot-reload)    |
| http://localhost:3000      | Backend API                   |
| http://localhost:3000/api/health | Health check             |

---

## Project Structure

```
notes-from-far-away-lan/
├── .env                      ← Your local config (git-ignored)
├── .env.example              ← Committed template — copy to .env
├── .gitignore
├── .dockerignore
├── Dockerfile                ← Multi-stage: Vite build → tsc build → runner
├── docker-compose.yml        ← Reads HOST_PORT and PORT from .env
├── package.json              ← Root scripts only
├── README.md
├── backend/
│   ├── package.json          ← deps: express, better-sqlite3, dotenv, …
│   ├── tsconfig.json
│   └── src/
│       ├── index.ts          ← Entry point; loads dotenv, mounts routes
│       ├── db.ts             ← SQLite init, schema, getSetting/setSetting
│       ├── middleware/
│       │   └── auth.ts       ← JWT cookie + Bearer header verification
│       └── routes/
│           ├── auth.ts       ← /api/auth/{status,setup,login,logout}
│           ├── notes.ts      ← /api/notes CRUD
│           └── settings.ts   ← /api/settings + /api/settings/export
├── frontend/
│   ├── package.json          ← deps: react, vite, framer-motion, …
│   ├── tsconfig.json
│   ├── vite.config.ts        ← /api proxy → localhost:PORT in dev
│   ├── tailwind.config.ts
│   └── src/
│       ├── App.tsx           ← State machine: loading→setup→login→app
│       ├── types.ts
│       ├── index.css         ← CSS custom properties for both themes
│       ├── lib/
│       │   ├── api.ts        ← Typed fetch wrapper
│       │   └── utils.ts      ← formatDate, truncate, copyToClipboard
│       └── components/
│           ├── SetPasswordForm.tsx
│           ├── LoginForm.tsx
│           ├── Drawer.tsx
│           ├── FAB.tsx
│           ├── NoteCard.tsx
│           ├── NoteGrid.tsx
│           ├── NoteViewer.tsx
│           └── SettingsPanel.tsx
└── data/                     ← Git-ignored; auto-created at runtime
    └── notes.db              ← SQLite database
```

---

## Tech Stack

| Layer    | Tech                                                          |
|----------|---------------------------------------------------------------|
| Frontend | React 18, Vite, TypeScript, Tailwind CSS 3, Framer Motion     |
| UI       | lucide-react, sonner (toasts)                                 |
| Backend  | Node.js 20, Express 4, TypeScript, Zod, dotenv                |
| Database | SQLite via better-sqlite3                                     |
| Auth     | bcryptjs + JWT HS256 (1 h), httpOnly cookie                   |
| Deploy   | Docker multi-stage build, single container                    |

---

## Security Notes

- Runs over plain HTTP — suitable for **trusted** home/office LAN only.
- `navigator.clipboard` requires a secure context (HTTPS or `localhost`).
  The app includes an `execCommand` fallback so copy-to-clipboard works over HTTP.
- To add HTTPS, place the container behind a reverse proxy (nginx, Caddy, Traefik).
- The `.env` file is in `.gitignore` and `.dockerignore` — it will never be committed
  or baked into the Docker image.
