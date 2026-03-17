// ─── Domain types ─────────────────────────────────────────────────────────────

export interface Note {
  id: string;
  title: string;
  body: string;
  /** Unix timestamp in milliseconds */
  createdAt: number;
  /** Unix timestamp in milliseconds */
  updatedAt: number;
}

export interface AppSettings {
  theme: 'light' | 'dark';
  /** Number of columns in the masonry grid (1–5) */
  columns: number;
}

// ─── UI state ─────────────────────────────────────────────────────────────────

/** Top-level authentication state machine */
export type AuthState = 'loading' | 'needs-setup' | 'needs-login' | 'authenticated';

/** Which view is currently rendered in the main content area */
export type AppView = 'grid' | 'viewer';
