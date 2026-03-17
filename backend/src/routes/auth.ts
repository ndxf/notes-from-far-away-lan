import { Router, Request, Response } from 'express';
import bcrypt from 'bcryptjs';
import jwt from 'jsonwebtoken';
import { z } from 'zod';
import { getSetting, setSetting, hasPasswordSet, getJwtSecret } from '../db';

const router = Router();

// ─── Zod schemas ─────────────────────────────────────────────────────────────

const PasswordSchema = z.object({
  password: z.string().min(1, 'Password is required'),
});

// ─── Helpers ─────────────────────────────────────────────────────────────────

function mintToken(): string {
  return jwt.sign({ sub: 'user' }, getJwtSecret(), { expiresIn: '1h' });
}

function sendTokenCookie(res: Response, token: string): void {
  res.cookie('nfal_token', token, {
    httpOnly: true,
    sameSite: 'lax',
    // Do NOT set secure:true so the cookie works over plain HTTP on LAN
    maxAge: 60 * 60 * 1000, // 1 hour in ms
    path: '/',
  });
}

// ─── Routes ──────────────────────────────────────────────────────────────────

// GET /api/auth/status — tells the frontend whether a password has been set yet
router.get('/status', (_req: Request, res: Response): void => {
  res.json({ passwordSet: hasPasswordSet() });
});

// POST /api/auth/setup — set the initial master password (only when no password exists)
router.post('/setup', async (req: Request, res: Response): Promise<void> => {
  if (hasPasswordSet()) {
    res.status(400).json({ error: 'Password already configured' });
    return;
  }

  const parsed = PasswordSchema.safeParse(req.body);
  if (!parsed.success) {
    res.status(400).json({ error: parsed.error.errors[0]?.message ?? 'Invalid request' });
    return;
  }

  const hash = await bcrypt.hash(parsed.data.password, 12);
  setSetting('password_hash', hash);

  const token = mintToken();
  sendTokenCookie(res, token);
  res.json({ token });
});

// POST /api/auth/login — verify password and issue JWT
router.post('/login', async (req: Request, res: Response): Promise<void> => {
  const parsed = PasswordSchema.safeParse(req.body);
  if (!parsed.success) {
    res.status(400).json({ error: parsed.error.errors[0]?.message ?? 'Invalid request' });
    return;
  }

  const hash = getSetting('password_hash');
  if (!hash) {
    res.status(400).json({ error: 'No password set — please complete setup first' });
    return;
  }

  const valid = await bcrypt.compare(parsed.data.password, hash);
  if (!valid) {
    res.status(401).json({ error: 'Incorrect password' });
    return;
  }

  const token = mintToken();
  sendTokenCookie(res, token);
  res.json({ token });
});

// POST /api/auth/logout — clear the session cookie
router.post('/logout', (_req: Request, res: Response): void => {
  res.clearCookie('nfal_token', { path: '/' });
  res.json({ ok: true });
});

export default router;
