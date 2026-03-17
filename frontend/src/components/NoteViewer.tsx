import { useState, useRef, useCallback, useEffect } from 'react';
import { motion } from 'framer-motion';
import { toast } from 'sonner';
import { ArrowLeft, Pencil, Copy, Trash2, Check, Save } from 'lucide-react';
import { formatDate, copyToClipboard } from '../lib/utils';
import type { Note } from '../types';

interface Props {
  note: Note;
  onBack: () => void;
  onUpdate: (id: string, updates: Partial<Pick<Note, 'title' | 'body'>>) => Promise<void>;
  onDelete: (id: string) => Promise<void>;
}

const AUTO_SAVE_MS = 600;

export default function NoteViewer({ note, onBack, onUpdate, onDelete }: Props) {
  const [editMode, setEditMode] = useState(!note.title && !note.body);
  const [title, setTitle] = useState(note.title);
  const [body, setBody] = useState(note.body);
  const [dirty, setDirty] = useState(false);
  const [saving, setSaving] = useState(false);
  const [copied, setCopied] = useState(false);

  const debounceRef = useRef<ReturnType<typeof setTimeout> | null>(null);
  const bodyRef = useRef<HTMLTextAreaElement>(null);

  // Keep local state in sync when the note prop changes (e.g. after save)
  useEffect(() => {
    setTitle(note.title);
    setBody(note.body);
    setDirty(false);
  }, [note.id]); // only reset on note change, not every update

  // Auto-resize textarea
  useEffect(() => {
    const ta = bodyRef.current;
    if (!ta) return;
    ta.style.height = 'auto';
    ta.style.height = `${ta.scrollHeight}px`;
  }, [body]);

  // Focus body when entering edit mode on a new note
  useEffect(() => {
    if (editMode && !note.title && !note.body) {
      bodyRef.current?.focus();
    }
  }, [editMode, note.title, note.body]);

  const save = useCallback(
    async (titleVal: string, bodyVal: string) => {
      if (!dirty) return;
      setSaving(true);
      try {
        await onUpdate(note.id, { title: titleVal, body: bodyVal });
        setDirty(false);
      } finally {
        setSaving(false);
      }
    },
    [dirty, note.id, onUpdate],
  );

  // Debounced auto-save while typing
  const scheduleAutoSave = useCallback(
    (t: string, b: string) => {
      if (debounceRef.current) clearTimeout(debounceRef.current);
      debounceRef.current = setTimeout(() => void save(t, b), AUTO_SAVE_MS);
    },
    [save],
  );

  // Flush on unmount / blur
  useEffect(() => {
    return () => {
      if (debounceRef.current) clearTimeout(debounceRef.current);
    };
  }, []);

  const handleTitleChange = (val: string) => {
    setTitle(val);
    setDirty(true);
    scheduleAutoSave(val, body);
  };

  const handleBodyChange = (val: string) => {
    setBody(val);
    setDirty(true);
    scheduleAutoSave(title, val);
  };

  const handleBlur = () => {
    if (dirty) {
      if (debounceRef.current) clearTimeout(debounceRef.current);
      void save(title, body);
    }
  };

  const handleCopy = async () => {
    try {
      await copyToClipboard(body);
      setCopied(true);
      toast.success('Copied to clipboard');
      setTimeout(() => setCopied(false), 2000);
    } catch {
      toast.error('Copy failed');
    }
  };

  const handleDelete = async () => {
    if (confirm(`Delete "${title || 'Untitled'}"? This cannot be undone.`)) {
      await onDelete(note.id);
    }
  };

  return (
    <div
      className="min-h-screen flex flex-col"
      style={{ background: 'var(--bg-primary)', color: 'var(--text-primary)' }}
    >
      {/* Top bar */}
      <header
        className="sticky top-0 z-10 flex items-center gap-2 px-4 py-3"
        style={{
          background: 'var(--bg-primary)',
          borderBottom: '1px solid var(--border)',
          backdropFilter: 'blur(12px)',
        }}
      >
        {/* Back */}
        <motion.button
          whileTap={{ scale: 0.92 }}
          onClick={onBack}
          className="p-2 rounded-xl transition-colors hover:bg-[var(--bg-secondary)]"
          style={{ color: 'var(--text-secondary)' }}
          aria-label="Back to notes"
        >
          <ArrowLeft size={18} />
        </motion.button>

        {/* Title (editable inline) */}
        <div className="flex-1 min-w-0">
          {editMode ? (
            <input
              type="text"
              value={title}
              onChange={(e) => handleTitleChange(e.target.value)}
              onBlur={handleBlur}
              placeholder="Note title…"
              className="w-full font-semibold text-base bg-transparent outline-none"
              style={{ color: 'var(--text-primary)' }}
            />
          ) : (
            <h2 className="font-semibold text-base truncate" style={{ color: 'var(--text-primary)' }}>
              {title || <span style={{ color: 'var(--text-muted)', fontStyle: 'italic', fontWeight: 400 }}>Untitled</span>}
            </h2>
          )}
        </div>

        {/* Action buttons */}
        <div className="flex items-center gap-1 flex-shrink-0">
          {/* Edit toggle */}
          <motion.button
            whileTap={{ scale: 0.92 }}
            onClick={() => setEditMode((e) => !e)}
            className="p-2 rounded-xl transition-colors"
            style={{
              color: editMode ? 'var(--accent-primary)' : 'var(--text-secondary)',
              background: editMode ? 'var(--accent-glow)' : 'transparent',
            }}
            aria-label="Toggle edit mode"
            title="Edit (e)"
          >
            <Pencil size={16} />
          </motion.button>

          {/* Copy body */}
          <motion.button
            whileTap={{ scale: 0.92 }}
            onClick={() => void handleCopy()}
            className="p-2 rounded-xl transition-colors hover:bg-[var(--bg-secondary)]"
            style={{ color: copied ? 'var(--accent-secondary)' : 'var(--text-secondary)' }}
            aria-label="Copy note body"
            title="Copy body"
          >
            {copied ? <Check size={16} /> : <Copy size={16} />}
          </motion.button>

          {/* Manual save (shown when dirty) */}
          {dirty && (
            <motion.button
              initial={{ opacity: 0, scale: 0.8 }}
              animate={{ opacity: 1, scale: 1 }}
              exit={{ opacity: 0, scale: 0.8 }}
              whileTap={{ scale: 0.92 }}
              onClick={() => void save(title, body)}
              disabled={saving}
              className="p-2 rounded-xl transition-colors"
              style={{ color: 'var(--accent-primary)', background: 'var(--accent-glow)' }}
              aria-label="Save"
              title="Save"
            >
              {saving ? (
                <motion.span
                  animate={{ rotate: 360 }}
                  transition={{ duration: 0.8, repeat: Infinity, ease: 'linear' }}
                  className="block w-4 h-4 rounded-full border-2 border-transparent"
                  style={{
                    borderTopColor: 'var(--accent-primary)',
                    borderRightColor: 'var(--accent-primary)',
                  }}
                />
              ) : (
                <Save size={16} />
              )}
            </motion.button>
          )}

          {/* Delete */}
          <motion.button
            whileTap={{ scale: 0.92 }}
            onClick={() => void handleDelete()}
            className="p-2 rounded-xl transition-colors hover:bg-[var(--bg-secondary)]"
            style={{ color: 'var(--text-muted)' }}
            onMouseEnter={(e) => {
              e.currentTarget.style.color = '#ef4444';
              e.currentTarget.style.background = 'rgba(239,68,68,0.1)';
            }}
            onMouseLeave={(e) => {
              e.currentTarget.style.color = 'var(--text-muted)';
              e.currentTarget.style.background = 'transparent';
            }}
            aria-label="Delete note"
            title="Delete"
          >
            <Trash2 size={16} />
          </motion.button>
        </div>
      </header>

      {/* Metadata bar */}
      <div
        className="px-6 py-2 flex items-center gap-4 text-xs"
        style={{
          color: 'var(--text-muted)',
          borderBottom: '1px solid var(--border)',
          background: 'var(--bg-secondary)',
        }}
      >
        <span>Created {formatDate(note.createdAt)}</span>
        <span>·</span>
        <span>Updated {formatDate(note.updatedAt)}</span>
        {saving && (
          <>
            <span>·</span>
            <span style={{ color: 'var(--accent-primary)' }}>Saving…</span>
          </>
        )}
        {!dirty && !saving && note.updatedAt > note.createdAt && (
          <>
            <span>·</span>
            <span style={{ color: 'var(--accent-secondary)' }}>Saved</span>
          </>
        )}
      </div>

      {/* Content area */}
      <div className="flex-1 px-6 py-6 max-w-3xl w-full mx-auto">
        {editMode ? (
          <textarea
            ref={bodyRef}
            value={body}
            onChange={(e) => handleBodyChange(e.target.value)}
            onBlur={handleBlur}
            placeholder="Start writing…"
            className="w-full bg-transparent outline-none text-sm leading-relaxed resize-none"
            style={{
              color: 'var(--text-primary)',
              minHeight: '60vh',
              fontFamily: 'Inter, system-ui, sans-serif',
            }}
            spellCheck
          />
        ) : (
          <div
            className="text-sm leading-relaxed whitespace-pre-wrap cursor-text"
            style={{ color: body ? 'var(--text-primary)' : 'var(--text-muted)' }}
            onClick={() => setEditMode(true)}
          >
            {body || (
              <span style={{ fontStyle: 'italic' }}>
                Empty note — click to start writing.
              </span>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
