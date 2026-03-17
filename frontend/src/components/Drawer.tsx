import { useRef, useEffect } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { X, Plus, Settings, FileText, Clock } from 'lucide-react';
import { formatDate, truncate } from '../lib/utils';
import type { Note } from '../types';

interface Props {
  open: boolean;
  onClose: () => void;
  notes: Note[];
  activeNoteId?: string;
  onSelectNote: (note: Note) => void;
  onCreateNote: () => void;
  onOpenSettings: () => void;
}

export default function Drawer({
  open,
  onClose,
  notes,
  activeNoteId,
  onSelectNote,
  onCreateNote,
  onOpenSettings,
}: Props) {
  const overlayRef = useRef<HTMLDivElement>(null);

  // Close on Escape key
  useEffect(() => {
    if (!open) return;
    const handler = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', handler);
    return () => window.removeEventListener('keydown', handler);
  }, [open, onClose]);

  return (
    <AnimatePresence>
      {open && (
        <>
          {/* Backdrop */}
          <motion.div
            ref={overlayRef}
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            transition={{ duration: 0.2 }}
            onClick={onClose}
            className="fixed inset-0 z-30"
            style={{ background: 'var(--bg-overlay)' }}
          />

          {/* Drawer panel */}
          <motion.aside
            initial={{ x: '-100%' }}
            animate={{ x: 0 }}
            exit={{ x: '-100%' }}
            transition={{ duration: 0.28, ease: [0.32, 0.72, 0, 1] }}
            className="fixed left-0 top-0 bottom-0 z-40 w-80 flex flex-col overflow-hidden"
            style={{
              background: 'var(--bg-drawer)',
              borderRight: '1px solid var(--border)',
              boxShadow: 'var(--shadow-drawer)',
            }}
          >
            {/* Header */}
            <div
              className="flex items-center justify-between px-5 py-4 flex-shrink-0"
              style={{ borderBottom: '1px solid var(--border)' }}
            >
              <h2 className="font-semibold text-base" style={{ color: 'var(--text-primary)' }}>
                All Notes
              </h2>
              <div className="flex items-center gap-1">
                <motion.button
                  whileTap={{ scale: 0.92 }}
                  onClick={onCreateNote}
                  className="p-2 rounded-xl transition-colors"
                  style={{ color: 'var(--accent-primary)' }}
                  title="New note"
                >
                  <Plus size={18} />
                </motion.button>
                <motion.button
                  whileTap={{ scale: 0.92 }}
                  onClick={onClose}
                  className="p-2 rounded-xl transition-colors hover:bg-[var(--bg-secondary)]"
                  style={{ color: 'var(--text-muted)' }}
                  aria-label="Close drawer"
                >
                  <X size={18} />
                </motion.button>
              </div>
            </div>

            {/* Notes list */}
            <div className="flex-1 overflow-y-auto py-2">
              {notes.length === 0 ? (
                <div className="flex flex-col items-center justify-center h-full py-12 gap-3">
                  <FileText size={32} style={{ color: 'var(--text-muted)' }} />
                  <p className="text-sm" style={{ color: 'var(--text-muted)' }}>
                    No notes yet
                  </p>
                  <button
                    onClick={onCreateNote}
                    className="text-sm font-medium px-4 py-2 rounded-xl transition-colors"
                    style={{
                      color: 'var(--accent-primary)',
                      background: 'var(--accent-glow)',
                    }}
                  >
                    Create your first note
                  </button>
                </div>
              ) : (
                <ul className="px-2 space-y-0.5">
                  {notes.map((note) => (
                    <motion.li
                      key={note.id}
                      initial={{ opacity: 0, x: -8 }}
                      animate={{ opacity: 1, x: 0 }}
                      transition={{ duration: 0.18 }}
                    >
                      <button
                        onClick={() => onSelectNote(note)}
                        className="w-full text-left px-3 py-3 rounded-2xl transition-colors group"
                        style={{
                          background:
                            activeNoteId === note.id
                              ? 'var(--accent-glow)'
                              : 'transparent',
                          border:
                            activeNoteId === note.id
                              ? '1px solid var(--border-focus)'
                              : '1px solid transparent',
                        }}
                        onMouseEnter={(e) => {
                          if (activeNoteId !== note.id) {
                            e.currentTarget.style.background = 'var(--bg-secondary)';
                          }
                        }}
                        onMouseLeave={(e) => {
                          if (activeNoteId !== note.id) {
                            e.currentTarget.style.background = 'transparent';
                          }
                        }}
                      >
                        {/* Title */}
                        <div
                          className="font-medium text-sm truncate leading-snug"
                          style={{ color: 'var(--text-primary)' }}
                        >
                          {note.title || (
                            <span style={{ color: 'var(--text-muted)', fontStyle: 'italic' }}>
                              Untitled
                            </span>
                          )}
                        </div>

                        {/* Preview snippet */}
                        {note.body && (
                          <div
                            className="text-xs mt-0.5 leading-relaxed"
                            style={{ color: 'var(--text-secondary)' }}
                          >
                            {truncate(note.body, 60)}
                          </div>
                        )}

                        {/* Timestamps */}
                        <div
                          className="flex items-center gap-1 mt-1.5"
                          style={{ color: 'var(--text-muted)' }}
                        >
                          <Clock size={10} />
                          <span className="text-xs">{formatDate(note.updatedAt)}</span>
                        </div>
                      </button>
                    </motion.li>
                  ))}
                </ul>
              )}
            </div>

            {/* Settings footer */}
            <div
              className="flex-shrink-0 px-3 py-3"
              style={{ borderTop: '1px solid var(--border)' }}
            >
              <motion.button
                whileTap={{ scale: 0.97 }}
                onClick={onOpenSettings}
                className="w-full flex items-center gap-3 px-3 py-3 rounded-2xl transition-colors"
                style={{ color: 'var(--text-secondary)' }}
                onMouseEnter={(e) => (e.currentTarget.style.background = 'var(--bg-secondary)')}
                onMouseLeave={(e) => (e.currentTarget.style.background = 'transparent')}
              >
                <Settings size={17} />
                <span className="text-sm font-medium">Settings</span>
              </motion.button>
            </div>
          </motion.aside>
        </>
      )}
    </AnimatePresence>
  );
}
