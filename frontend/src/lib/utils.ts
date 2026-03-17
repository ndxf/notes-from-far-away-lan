import { format, formatDistanceToNow, isToday, isYesterday } from 'date-fns';

/**
 * Format a Unix-ms timestamp for display.
 * Returns "Today", "Yesterday", or a formatted date string.
 */
export function formatDate(ts: number): string {
  const date = new Date(ts);
  if (isToday(date)) return formatDistanceToNow(date, { addSuffix: true });
  if (isYesterday(date)) return 'Yesterday';
  return format(date, 'MMM d, yyyy');
}

/** Return the first `n` characters of a string, appending "…" if truncated. */
export function truncate(str: string, n: number): string {
  if (str.length <= n) return str;
  return str.slice(0, n).trimEnd() + '…';
}

/**
 * Cross-browser clipboard write.
 * Uses the Clipboard API when available (requires secure context or localhost).
 * Falls back to the legacy execCommand approach for plain-HTTP LAN usage.
 */
export async function copyToClipboard(text: string): Promise<void> {
  if (navigator.clipboard && window.isSecureContext) {
    await navigator.clipboard.writeText(text);
    return;
  }

  // Fallback: create a temporary textarea
  const ta = document.createElement('textarea');
  ta.value = text;
  ta.style.cssText = 'position:fixed;top:-9999px;left:-9999px;opacity:0';
  document.body.appendChild(ta);
  ta.focus();
  ta.select();
  document.execCommand('copy');
  document.body.removeChild(ta);
}

/** Join class strings, filtering falsy values. */
export function cn(...classes: (string | undefined | false | null)[]): string {
  return classes.filter(Boolean).join(' ');
}

/** Generate an accessible colour from a string (for note avatars, etc.) */
export function stringToHue(str: string): number {
  let hash = 0;
  for (let i = 0; i < str.length; i++) {
    hash = str.charCodeAt(i) + ((hash << 5) - hash);
  }
  return Math.abs(hash) % 360;
}
