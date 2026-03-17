import { Router, Response } from 'express';
import { z } from 'zod';
import { v4 as uuidv4 } from 'uuid';
import { db } from '../db';
import { requireAuth, AuthRequest } from '../middleware/auth';

const router = Router();

// All note routes require a valid JWT
router.use(requireAuth);

// ─── Zod schemas ─────────────────────────────────────────────────────────────

const CreateNoteSchema = z.object({
  title: z.string().default(''),
  body: z.string().default(''),
});

const UpdateNoteSchema = z.object({
  title: z.string().optional(),
  body: z.string().optional(),
});

// ─── Typed row returned from SQLite ──────────────────────────────────────────

interface NoteRow {
  id: string;
  title: string;
  body: string;
  createdAt: number;
  updatedAt: number;
}

function getNote(id: string): NoteRow | undefined {
  return db.prepare('SELECT * FROM notes WHERE id = ?').get(id) as NoteRow | undefined;
}

// ─── Routes ──────────────────────────────────────────────────────────────────

// GET /api/notes
router.get('/', (_req: AuthRequest, res: Response): void => {
  const notes = db.prepare('SELECT * FROM notes ORDER BY updatedAt DESC').all() as NoteRow[];
  res.json(notes);
});

// POST /api/notes
router.post('/', (req: AuthRequest, res: Response): void => {
  const parsed = CreateNoteSchema.safeParse(req.body);
  if (!parsed.success) {
    res.status(400).json({ error: parsed.error.errors[0]?.message ?? 'Invalid request' });
    return;
  }

  const id = uuidv4();
  const now = Date.now();

  db.prepare(
    'INSERT INTO notes (id, title, body, createdAt, updatedAt) VALUES (?, ?, ?, ?, ?)',
  ).run(id, parsed.data.title, parsed.data.body, now, now);

  res.status(201).json(getNote(id));
});

// GET /api/notes/:id
router.get('/:id', (req: AuthRequest, res: Response): void => {
  const note = getNote(req.params.id);
  if (!note) {
    res.status(404).json({ error: 'Note not found' });
    return;
  }
  res.json(note);
});

// PATCH /api/notes/:id
router.patch('/:id', (req: AuthRequest, res: Response): void => {
  const parsed = UpdateNoteSchema.safeParse(req.body);
  if (!parsed.success) {
    res.status(400).json({ error: parsed.error.errors[0]?.message ?? 'Invalid request' });
    return;
  }

  const existing = getNote(req.params.id);
  if (!existing) {
    res.status(404).json({ error: 'Note not found' });
    return;
  }

  const title = parsed.data.title !== undefined ? parsed.data.title : existing.title;
  const body = parsed.data.body !== undefined ? parsed.data.body : existing.body;

  db.prepare(
    'UPDATE notes SET title = ?, body = ?, updatedAt = ? WHERE id = ?',
  ).run(title, body, Date.now(), req.params.id);

  res.json(getNote(req.params.id));
});

// DELETE /api/notes/:id
router.delete('/:id', (req: AuthRequest, res: Response): void => {
  const existing = getNote(req.params.id);
  if (!existing) {
    res.status(404).json({ error: 'Note not found' });
    return;
  }
  db.prepare('DELETE FROM notes WHERE id = ?').run(req.params.id);
  res.json({ ok: true });
});

export default router;
