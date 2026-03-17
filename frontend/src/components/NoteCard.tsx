import { useState, type MouseEvent } from 'react';
import { motion } from 'framer-motion';
import { Trash2, Clock } from 'lucide-react';
import { formatDate, truncate } from '../lib/utils';
import type { Note } from '../types';

interface Props {
  note: Note;
  onClick: () => void;
  onDelete: (id: string) => void;
}

export default function NoteCard({ note, onClick, onDelete }: Props) {
  const [hovered, setHovered] = useState(false);

  const handleDelete = (e: MouseEvent) => {
    e.stopPropagation();
    if (confirm(`Delete "${note.title || 'Untitled'}"?`)) {
      onDelete(note.id);
    }
  };

  return (
    <motion.article
      layout
      initial={{ opacity: 0, y: 12 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, scale: 0.96 }}
      transition={{ duration: 0.2 }}
      whileHover={{
        y: -3,
        transition: { duration: 0.18, ease: 'easeOut' },
      }}
      onHoverStart={() => setHovered(true)}
      onHoverEnd={() => setHovered(false)}
      onClick={onClick}
      className="relative cursor-pointer rounded-[var(--radius-card)] overflow-hidden"
      style={{
        background: 'var(--bg-card)',
        border: `1px solid ${hovered ? 'var(--border-focus)' : 'var(--border)'}`,
        boxShadow: hovered ? 'var(--shadow-card-hover)' : 'var(--shadow-card)',
        backdropFilter: 'blur(8px)',
      }}
    >
      {/* Accent top stripe */}
      <div
        className="h-0.5 w-full"
        style={{
          background: hovered
            ? 'linear-gradient(90deg, var(--accent-primary), var(--accent-secondary))'
            : 'transparent',
          transition: 'background 0.2s',
        }}
      />

      <div className="px-5 pt-4 pb-4">
        {/* Title */}
        <h3
          className="font-semibold text-sm leading-snug mb-2 line-clamp-2"
          style={{ color: 'var(--text-primary)' }}
        >
          {note.title || (
            <span style={{ color: 'var(--text-muted)', fontStyle: 'italic', fontWeight: 400 }}>
              Untitled
            </span>
          )}
        </h3>

        {/* Body preview */}
        {note.body && (
          <p
            className="text-xs leading-relaxed mb-3 line-clamp-4"
            style={{ color: 'var(--text-secondary)' }}
          >
            {truncate(note.body, 180)}
          </p>
        )}

        {/* Footer */}
        <div className="flex items-center justify-between mt-1">
          <div
            className="flex items-center gap-1"
            style={{ color: 'var(--text-muted)' }}
          >
            <Clock size={10} />
            <time className="text-xs">{formatDate(note.updatedAt)}</time>
          </div>

          {/* Delete button — only visible on hover */}
          <motion.button
            initial={{ opacity: 0 }}
            animate={{ opacity: hovered ? 1 : 0 }}
            transition={{ duration: 0.15 }}
            onClick={handleDelete}
            className="p-1.5 rounded-lg transition-colors"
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
          >
            <Trash2 size={13} />
          </motion.button>
        </div>
      </div>
    </motion.article>
  );
}
