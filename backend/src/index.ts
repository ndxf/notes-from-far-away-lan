// Load .env from the project root before anything else reads process.env.
// In Docker, env vars come from docker-compose.yml instead — dotenv is a no-op
// when the variables are already set (it does not override existing env vars).
import dotenv from 'dotenv';
import path from 'path';
dotenv.config({ path: path.resolve(process.cwd(), '..', '.env') });

import express from 'express';
import cookieParser from 'cookie-parser';
import cors from 'cors';

import authRoutes from './routes/auth';
import notesRoutes from './routes/notes';
import settingsRoutes from './routes/settings';

const app = express();
const PORT = parseInt(process.env.PORT ?? '3000', 10);
const isDev = process.env.NODE_ENV !== 'production';

// ─── Middleware ───────────────────────────────────────────────────────────────

app.use(express.json());
app.use(cookieParser());

// Allow CORS only in development (Vite dev server runs on :5173)
if (isDev) {
  app.use(
    cors({
      origin: 'http://localhost:5173',
      credentials: true,
    }),
  );
}

// ─── API Routes ───────────────────────────────────────────────────────────────

app.use('/api/auth', authRoutes);
app.use('/api/notes', notesRoutes);
// Settings + export live under /api/settings
// Export is at GET /api/settings/export  (see routes/settings.ts)
app.use('/api/settings', settingsRoutes);

app.get('/api/health', (_req, res) => {
  res.json({ status: 'ok', ts: Date.now() });
});

// ─── Serve Frontend (production only) ────────────────────────────────────────

if (!isDev) {
  // In Docker: /app/frontend/dist  |  Local build: ../../frontend/dist
  const frontendDist = path.resolve(__dirname, '..', '..', 'frontend', 'dist');

  app.use(express.static(frontendDist));

  // SPA fallback — every non-API route gets index.html
  app.get('*', (req, res) => {
    if (req.path.startsWith('/api/')) {
      res.status(404).json({ error: 'Not found' });
      return;
    }
    res.sendFile(path.join(frontendDist, 'index.html'));
  });
}

// ─── Start ────────────────────────────────────────────────────────────────────

app.listen(PORT, '0.0.0.0', () => {
  // Single startup message visible in Docker logs
  process.stdout.write(`[notes] Server running on http://0.0.0.0:${PORT}\n`);
});
