import type { Session } from '../types/domain';

const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

export function getSession(): Session | null {
  const raw = localStorage.getItem('session');
  return raw ? (JSON.parse(raw) as Session) : null;
}

export function saveSession(session: Session): void {
  localStorage.setItem('session', JSON.stringify(session));
}

export function clearSession(): void {
  localStorage.removeItem('session');
}

export async function api<T>(path: string, options: RequestInit = {}): Promise<T> {
  const session = getSession();
  const headers = new Headers(options.headers);
  if (!(options.body instanceof FormData)) {
    headers.set('Content-Type', 'application/json');
  }
  if (session?.token) {
    headers.set('Authorization', `Bearer ${session.token}`);
  }

  const response = await fetch(`${API_BASE}${path}`, { ...options, headers });
  if (!response.ok) {
    const text = await response.text();
    throw new Error(text || response.statusText);
  }
  if (response.status === 204) return null as T;
  return response.json() as Promise<T>;
}

