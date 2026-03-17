import { motion } from 'framer-motion';
import { X, Sun, Moon, Download, LogOut, Columns2 } from 'lucide-react';
import type { AppSettings } from '../types';

interface Props {
  settings: AppSettings;
  onUpdate: (updates: Partial<AppSettings>) => Promise<void>;
  onClose: () => void;
  onLogout: () => Promise<void>;
  onExport: () => void;
}

const COLUMN_OPTIONS = [1, 2, 3, 4, 5] as const;

export default function SettingsPanel({ settings, onUpdate, onClose, onLogout, onExport }: Props) {
  return (
    <>
      {/* Backdrop */}
      <motion.div
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
        exit={{ opacity: 0 }}
        transition={{ duration: 0.2 }}
        onClick={onClose}
        className="fixed inset-0 z-40"
        style={{ background: 'var(--bg-overlay)' }}
      />

      {/* Panel — slides up from bottom on mobile, right-side sheet on desktop */}
      <motion.div
        initial={{ opacity: 0, y: 32 }}
        animate={{ opacity: 1, y: 0 }}
        exit={{ opacity: 0, y: 32 }}
        transition={{ duration: 0.28, ease: [0.34, 1.56, 0.64, 1] }}
        className="fixed bottom-0 left-0 right-0 z-50 rounded-t-3xl md:bottom-auto md:top-1/2 md:left-auto md:right-6 md:-translate-y-1/2 md:w-80 md:rounded-3xl overflow-hidden"
        style={{
          background: 'var(--bg-drawer)',
          border: '1px solid var(--border)',
          boxShadow: 'var(--shadow-card-hover)',
          maxHeight: '90vh',
          overflowY: 'auto',
        }}
      >
        {/* Header */}
        <div
          className="flex items-center justify-between px-5 py-4"
          style={{ borderBottom: '1px solid var(--border)' }}
        >
          <h2 className="font-semibold text-base" style={{ color: 'var(--text-primary)' }}>
            Settings
          </h2>
          <motion.button
            whileTap={{ scale: 0.92 }}
            onClick={onClose}
            className="p-2 rounded-xl transition-colors hover:bg-[var(--bg-secondary)]"
            style={{ color: 'var(--text-muted)' }}
          >
            <X size={18} />
          </motion.button>
        </div>

        <div className="px-5 py-4 space-y-6">
          {/* ── Theme ──────────────────────────────────────────────────────── */}
          <section>
            <label className="text-xs font-semibold uppercase tracking-widest mb-3 block"
              style={{ color: 'var(--text-muted)' }}>
              Appearance
            </label>
            <div
              className="flex rounded-2xl p-1 gap-1"
              style={{ background: 'var(--bg-secondary)', border: '1px solid var(--border)' }}
            >
              {(['light', 'dark'] as const).map((t) => (
                <motion.button
                  key={t}
                  whileTap={{ scale: 0.96 }}
                  onClick={() => void onUpdate({ theme: t })}
                  className="flex-1 flex items-center justify-center gap-2 py-2.5 rounded-xl text-sm font-medium transition-all"
                  style={{
                    background: settings.theme === t ? 'var(--bg-primary)' : 'transparent',
                    color: settings.theme === t ? 'var(--text-primary)' : 'var(--text-muted)',
                    boxShadow: settings.theme === t ? 'var(--shadow-card)' : 'none',
                  }}
                >
                  {t === 'light' ? <Sun size={15} /> : <Moon size={15} />}
                  {t.charAt(0).toUpperCase() + t.slice(1)}
                </motion.button>
              ))}
            </div>
          </section>

          {/* ── Grid columns ───────────────────────────────────────────────── */}
          <section>
            <label className="text-xs font-semibold uppercase tracking-widest mb-3 block"
              style={{ color: 'var(--text-muted)' }}>
              <span className="flex items-center gap-1.5">
                <Columns2 size={12} />
                Grid Columns
              </span>
            </label>
            <div className="flex gap-2">
              {COLUMN_OPTIONS.map((n) => (
                <motion.button
                  key={n}
                  whileTap={{ scale: 0.92 }}
                  onClick={() => void onUpdate({ columns: n })}
                  className="flex-1 py-2.5 rounded-xl text-sm font-semibold transition-all"
                  style={{
                    background:
                      settings.columns === n ? 'var(--accent-primary)' : 'var(--bg-secondary)',
                    color: settings.columns === n ? 'white' : 'var(--text-secondary)',
                    border: `1px solid ${settings.columns === n ? 'var(--accent-primary)' : 'var(--border)'}`,
                    boxShadow: settings.columns === n ? 'var(--shadow-glow-sm, none)' : 'none',
                  }}
                >
                  {n}
                </motion.button>
              ))}
            </div>
          </section>

          {/* ── Actions ────────────────────────────────────────────────────── */}
          <section className="space-y-2">
            <label className="text-xs font-semibold uppercase tracking-widest mb-3 block"
              style={{ color: 'var(--text-muted)' }}>
              Data
            </label>

            <motion.button
              whileTap={{ scale: 0.97 }}
              onClick={onExport}
              className="w-full flex items-center gap-3 px-4 py-3 rounded-2xl text-sm font-medium transition-colors"
              style={{
                background: 'var(--bg-secondary)',
                color: 'var(--text-primary)',
                border: '1px solid var(--border)',
              }}
              onMouseEnter={(e) => (e.currentTarget.style.borderColor = 'var(--accent-secondary)')}
              onMouseLeave={(e) => (e.currentTarget.style.borderColor = 'var(--border)')}
            >
              <Download size={16} style={{ color: 'var(--accent-secondary)' }} />
              Export all notes
              <span className="ml-auto text-xs" style={{ color: 'var(--text-muted)' }}>
                .json
              </span>
            </motion.button>

            <motion.button
              whileTap={{ scale: 0.97 }}
              onClick={() => void onLogout()}
              className="w-full flex items-center gap-3 px-4 py-3 rounded-2xl text-sm font-medium transition-colors"
              style={{
                background: 'rgba(239,68,68,0.06)',
                color: '#ef4444',
                border: '1px solid rgba(239,68,68,0.15)',
              }}
              onMouseEnter={(e) => (e.currentTarget.style.background = 'rgba(239,68,68,0.12)')}
              onMouseLeave={(e) => (e.currentTarget.style.background = 'rgba(239,68,68,0.06)')}
            >
              <LogOut size={16} />
              Log out
            </motion.button>
          </section>

          {/* Version */}
          <p className="text-center text-xs pb-2" style={{ color: 'var(--text-muted)' }}>
            Notes From Far Away · v1.0
          </p>
        </div>
      </motion.div>
    </>
  );
}
