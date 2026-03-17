import { Router, Response } from 'express';
import { z } from 'zod';
import { db, getSetting, setSetting } from '../db';
import { requireAuth, AuthRequest } from '../middleware/auth';

const router = Router();

router.use(requireAuth);

const UpdateSettingsSchema = z.object({
  theme: z.enum(['light', 'dark']).optional(),
  columns: z.number().int().min(1).max(5).optional(),
});

interface NoteRow {
  id: string;
  title: string;
  body: string;
  createdAt: number;
  updatedAt: number;
}

function currentSettings() {
  return {
    theme: (getSetting('theme') ?? 'dark') as 'light' | 'dark',
    columns: parseInt(getSetting('columns') ?? '2', 10),
  };
}

// GET /api/settings
router.get('/', (_req: AuthRequest, res: Response): void => {
  res.json(currentSettings());
});

// PATCH /api/settings
router.patch('/', (req: AuthRequest, res: Response): void => {
  const parsed = UpdateSettingsSchema.safeParse(req.body);
  if (!parsed.success) {
    res.status(400).json({ error: parsed.error.errors[0]?.message ?? 'Invalid request' });
    return;
  }

  if (parsed.data.theme !== undefined) setSetting('theme', parsed.data.theme);
  if (parsed.data.columns !== undefined) setSetting('columns', String(parsed.data.columns));

  res.json(currentSettings());
});

// GET /api/settings/export — download all notes as a JSON file
router.get('/export', (_req: AuthRequest, res: Response): void => {
  const notes = db
    .prepare('SELECT * FROM notes ORDER BY createdAt ASC')
    .all() as NoteRow[];

  res.setHeader('Content-Disposition', 'attachment; filename="notes-export.json"');
  res.setHeader('Content-Type', 'application/json; charset=utf-8');
  res.json(notes);
});

export default router;
