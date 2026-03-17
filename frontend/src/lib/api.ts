import type { Note, AppSettings } from '../types';

const BASE = '/api';

// In-memory token — set after login, used as Authorization header fallback
let _token: string | null = null;

function buildHeaders(): Record<string, string> {
  const h: Record<string, string> = { 'Content-Type': 'application/json' };
  if (_token) h['Authorization'] = `Bearer ${_token}`;
  return h;
}

async function request<T>(url: string, init?: RequestInit): Promise<T> {
  const res = await fetch(`${BASE}${url}`, {
    ...init,
    headers: { ...buildHeaders(), ...(init?.headers as Record<string, string> | undefined) },
    credentials: 'include', // send httpOnly cookie on every request
  });

  if (!res.ok) {
    let message = `HTTP ${res.status}`;
    try {
      const data = (await res.json()) as { error?: string };
      message = data.error ?? message;
    } catch {
      // response wasn't JSON
    }
    throw new Error(message);
  }

  // Some endpoints return { ok: true } with no useful body
  const text = await res.text();
  return text ? (JSON.parse(text) as T) : ({} as T);
}

// ─── Public API ───────────────────────────────────────────────────────────────

export const api = {
  setToken(token: string) {
    _token = token;
  },

  clearToken() {
    _token = null;
  },

  // ── Auth ────────────────────────────────────────────────────────────────────

  getAuthStatus(): Promise<{ passwordSet: boolean }> {
    return request('/auth/status');
  },

  setup(password: string): Promise<{ token: string }> {
    return request('/auth/setup', {
      method: 'POST',
      body: JSON.stringify({ password }),
    });
  },

  login(password: string): Promise<{ token: string }> {
    return request('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ password }),
    });
  },

  logout(): Promise<{ ok: boolean }> {
    return request('/auth/logout', { method: 'POST' });
  },

  // ── Notes ───────────────────────────────────────────────────────────────────

  getNotes(): Promise<Note[]> {
    return request('/notes');
  },

  createNote(data: { title: string; body: string }): Promise<Note> {
    return request('/notes', { method: 'POST', body: JSON.stringify(data) });
  },

  getNote(id: string): Promise<Note> {
    return request(`/notes/${id}`);
  },

  updateNote(id: string, data: Partial<Pick<Note, 'title' | 'body'>>): Promise<Note> {
    return request(`/notes/${id}`, {
      method: 'PATCH',
      body: JSON.stringify(data),
    });
  },

  deleteNote(id: string): Promise<{ ok: boolean }> {
    return request(`/notes/${id}`, { method: 'DELETE' });
  },

  // ── Settings & Export ───────────────────────────────────────────────────────

  getSettings(): Promise<AppSettings> {
    return request('/settings');
  },

  updateSettings(data: Partial<AppSettings>): Promise<AppSettings> {
    return request('/settings', { method: 'PATCH', body: JSON.stringify(data) });
  },

  /** Triggers a browser download of notes-export.json */
  exportNotes(): void {
    // Open in same tab — browser will handle the Content-Disposition: attachment header
    const a = document.createElement('a');
    a.href = `${BASE}/settings/export`;
    a.download = 'notes-export.json';
    a.click();
  },
};
