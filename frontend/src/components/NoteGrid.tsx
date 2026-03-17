import { AnimatePresence } from 'framer-motion';
import { FileText } from 'lucide-react';
import NoteCard from './NoteCard';
import type { Note } from '../types';

interface Props {
  notes: Note[];
  columns: number;
  onSelectNote: (note: Note) => void;
  onDeleteNote: (id: string) => void;
}

export default function NoteGrid({ notes, columns, onSelectNote, onDeleteNote }: Props) {
  if (notes.length === 0) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[60vh] gap-4 px-6">
        <div
          className="w-20 h-20 rounded-3xl flex items-center justify-center"
          style={{ background: 'var(--bg-secondary)', border: '1px solid var(--border)' }}
        >
          <FileText size={36} style={{ color: 'var(--text-muted)' }} />
        </div>
        <div className="text-center">
          <p className="font-semibold text-base" style={{ color: 'var(--text-primary)' }}>
            No notes yet
          </p>
          <p className="text-sm mt-1" style={{ color: 'var(--text-secondary)' }}>
            Tap the <strong style={{ color: 'var(--accent-primary)' }}>+</strong> button to create your first note.
          </p>
        </div>
      </div>
    );
  }

  return (
    <main className="px-5 pt-6 pb-28">
      <div
        className="note-masonry"
        style={{ columnCount: columns }}
      >
        <AnimatePresence initial={false}>
          {notes.map((note) => (
            <NoteCard
              key={note.id}
              note={note}
              onClick={() => onSelectNote(note)}
              onDelete={onDeleteNote}
            />
          ))}
        </AnimatePresence>
      </div>
    </main>
  );
}
