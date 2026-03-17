import { useState, useEffect, useCallback } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Toaster, toast } from 'sonner';
import { Menu } from 'lucide-react';

import { api } from './lib/api';
import type { Note, AppSettings, AuthState, AppView } from './types';

import SetPasswordForm from './components/SetPasswordForm';
import LoginForm from './components/LoginForm';
import Drawer from './components/Drawer';
import NoteGrid from './components/NoteGrid';
import NoteViewer from './components/NoteViewer';
import FAB from './components/FAB';
import SettingsPanel from './components/SettingsPanel';

export default function App() {
  const [authState, setAuthState] = useState<AuthState>('loading');
  const [view, setView] = useState<AppView>('grid');
  const [selectedNote, setSelectedNote] = useState<Note | null>(null);
  const [notes, setNotes] = useState<Note[]>([]);
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [settingsOpen, setSettingsOpen] = useState(false);
  const [settings, setSettings] = useState<AppSettings>({ theme: 'dark', columns: 2 });

  // ── Apply theme class to <html> ────────────────────────────────────────────
  useEffect(() => {
    const root = document.documentElement;
    if (settings.theme === 'dark') {
      root.classList.add('dark');
    } else {
      root.classList.remove('dark');
    }
    localStorage.setItem('theme', settings.theme);
  }, [settings.theme]);

  // ── Bootstrap: check auth status, restore token ────────────────────────────
  useEffect(() => {
    // Apply saved theme immediately to avoid flash
    const savedTheme = localStorage.getItem('theme') as 'light' | 'dark' | null;
    if (savedTheme) setSettings((s) => ({ ...s, theme: savedTheme }));

    void (async () => {
      try {
        const status = await api.getAuthStatus();

        if (!status.passwordSet) {
          setAuthState('needs-setup');
          return;
        }

        // Try restoring a previously stored token
        const stored = localStorage.getItem('nfal_token');
        if (stored) {
          api.setToken(stored);
          try {
            // Validate by hitting a protected endpoint
            await api.getNotes();
            setAuthState('authenticated');
            return;
          } catch {
            localStorage.removeItem('nfal_token');
            api.clearToken();
          }
        }

        setAuthState('needs-login');
      } catch {
        setAuthState('needs-login');
      }
    })();
  }, []);

  // ── Load notes + settings once authenticated ───────────────────────────────
  useEffect(() => {
    if (authState !== 'authenticated') return;

    void (async () => {
      try {
        const [notesData, settingsData] = await Promise.all([
          api.getNotes(),
          api.getSettings(),
        ]);
        setNotes(notesData);
        setSettings(settingsData);

        // Also restore columns from localStorage for instant paint
        const localCols = localStorage.getItem('columns');
        if (localCols) {
          setSettings((s) => ({ ...s, columns: parseInt(localCols, 10) }));
        }
      } catch {
        toast.error('Failed to load notes');
      }
    })();
  }, [authState]);

  // ─── Auth handlers ──────────────────────────────────────────────────────────

  const handleLogin = useCallback((token: string) => {
    api.setToken(token);
    localStorage.setItem('nfal_token', token);
    setAuthState('authenticated');
  }, []);

  const handleLogout = useCallback(async () => {
    try {
      await api.logout();
    } catch {
      // ignore — clear cookie on the frontend regardless
    }
    api.clearToken();
    localStorage.removeItem('nfal_token');
    setAuthState('needs-login');
    setView('grid');
    setDrawerOpen(false);
    setSettingsOpen(false);
    setNotes([]);
  }, []);

  // ─── Note CRUD ──────────────────────────────────────────────────────────────

  const handleCreateNote = useCallback(async () => {
    try {
      const note = await api.createNote({ title: '', body: '' });
      setNotes((prev) => [note, ...prev]);
      setSelectedNote(note);
      setView('viewer');
      setDrawerOpen(false);
    } catch {
      toast.error('Failed to create note');
    }
  }, []);

  const handleSelectNote = useCallback((note: Note) => {
    setSelectedNote(note);
    setView('viewer');
    setDrawerOpen(false);
  }, []);

  const handleUpdateNote = useCallback(
    async (id: string, updates: Partial<Pick<Note, 'title' | 'body'>>) => {
      try {
        const updated = await api.updateNote(id, updates);
        setNotes((prev) =>
          prev
            .map((n) => (n.id === id ? updated : n))
            .sort((a, b) => b.updatedAt - a.updatedAt),
        );
        setSelectedNote((prev) => (prev?.id === id ? updated : prev));
      } catch {
        toast.error('Failed to save note');
      }
    },
    [],
  );

  const handleDeleteNote = useCallback(
    async (id: string) => {
      try {
        await api.deleteNote(id);
        setNotes((prev) => prev.filter((n) => n.id !== id));
        if (selectedNote?.id === id) {
          setSelectedNote(null);
          setView('grid');
        }
        toast.success('Note deleted');
      } catch {
        toast.error('Failed to delete note');
      }
    },
    [selectedNote],
  );

  const handleUpdateSettings = useCallback(async (updates: Partial<AppSettings>) => {
    // Optimistic update for instant feel
    setSettings((prev) => ({ ...prev, ...updates }));
    if (updates.columns !== undefined) {
      localStorage.setItem('columns', String(updates.columns));
    }
    try {
      const saved = await api.updateSettings(updates);
      setSettings(saved);
    } catch {
      toast.error('Failed to save settings');
    }
  }, []);

  const handleBackToGrid = useCallback(() => {
    setView('grid');
    setSelectedNote(null);
  }, []);

  // ─── Render state machine ───────────────────────────────────────────────────

  if (authState === 'loading') {
    return (
      <div
        className="h-screen flex items-center justify-center"
        style={{ background: 'var(--bg-primary)' }}
      >
        <motion.div
          animate={{ rotate: 360 }}
          transition={{ duration: 1, repeat: Infinity, ease: 'linear' }}
          className="w-10 h-10 rounded-full border-2 border-transparent"
          style={{
            borderTopColor: 'var(--accent-primary)',
            borderRightColor: 'var(--accent-primary)',
          }}
        />
      </div>
    );
  }

  if (authState === 'needs-setup') {
    return <SetPasswordForm onSuccess={handleLogin} />;
  }

  if (authState === 'needs-login') {
    return <LoginForm onSuccess={handleLogin} />;
  }

  return (
    <div
      className="min-h-screen relative overflow-x-hidden"
      style={{ background: 'var(--bg-primary)', color: 'var(--text-primary)' }}
    >
      <Toaster
        position="bottom-right"
        toastOptions={{
          style: {
            background: 'var(--bg-secondary)',
            color: 'var(--text-primary)',
            border: '1px solid var(--border)',
            borderRadius: '12px',
            fontSize: '14px',
          },
        }}
      />

      {/* ── Left Drawer ───────────────────────────────────────────────────── */}
      <Drawer
        open={drawerOpen}
        onClose={() => setDrawerOpen(false)}
        notes={notes}
        activeNoteId={selectedNote?.id}
        onSelectNote={handleSelectNote}
        onCreateNote={handleCreateNote}
        onOpenSettings={() => {
          setSettingsOpen(true);
          setDrawerOpen(false);
        }}
      />

      {/* ── Main Content ──────────────────────────────────────────────────── */}
      <AnimatePresence mode="wait">
        {view === 'grid' ? (
          <motion.div
            key="grid-view"
            initial={{ opacity: 0, y: 8 }}
            animate={{ opacity: 1, y: 0 }}
            exit={{ opacity: 0, y: -8 }}
            transition={{ duration: 0.18, ease: 'easeOut' }}
          >
            {/* Top bar */}
            <header
              className="sticky top-0 z-20 flex items-center gap-3 px-5 py-4"
              style={{
                background: 'var(--bg-primary)',
                borderBottom: '1px solid var(--border)',
                backdropFilter: 'blur(12px)',
              }}
            >
              <button
                onClick={() => setDrawerOpen(true)}
                className="p-2 rounded-xl transition-colors hover:bg-[var(--bg-secondary)]"
                aria-label="Open menu"
              >
                <Menu size={20} style={{ color: 'var(--text-secondary)' }} />
              </button>
              <h1 className="text-lg font-semibold tracking-tight">Notes</h1>
              <div className="ml-auto">
                <span
                  className="text-sm font-medium px-3 py-1 rounded-full"
                  style={{
                    background: 'var(--bg-secondary)',
                    color: 'var(--text-muted)',
                    border: '1px solid var(--border)',
                  }}
                >
                  {notes.length} {notes.length === 1 ? 'note' : 'notes'}
                </span>
              </div>
            </header>

            <NoteGrid
              notes={notes}
              columns={settings.columns}
              onSelectNote={handleSelectNote}
              onDeleteNote={handleDeleteNote}
            />
          </motion.div>
        ) : (
          <motion.div
            key="viewer-view"
            initial={{ opacity: 0, x: 24 }}
            animate={{ opacity: 1, x: 0 }}
            exit={{ opacity: 0, x: -24 }}
            transition={{ duration: 0.2, ease: 'easeOut' }}
          >
            {selectedNote && (
              <NoteViewer
                note={selectedNote}
                onBack={handleBackToGrid}
                onUpdate={handleUpdateNote}
                onDelete={handleDeleteNote}
              />
            )}
          </motion.div>
        )}
      </AnimatePresence>

      {/* ── FAB (only in grid view) ────────────────────────────────────────── */}
      <AnimatePresence>
        {view === 'grid' && <FAB key="fab" onClick={handleCreateNote} />}
      </AnimatePresence>

      {/* ── Settings overlay ──────────────────────────────────────────────── */}
      <AnimatePresence>
        {settingsOpen && (
          <SettingsPanel
            key="settings"
            settings={settings}
            onUpdate={handleUpdateSettings}
            onClose={() => setSettingsOpen(false)}
            onLogout={handleLogout}
            onExport={() => api.exportNotes()}
          />
        )}
      </AnimatePresence>
    </div>
  );
}
