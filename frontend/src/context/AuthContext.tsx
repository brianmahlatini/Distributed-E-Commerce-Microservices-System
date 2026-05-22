import { createContext, useContext, useMemo, useState, type ReactNode } from 'react';
import { clearSession, getSession, saveSession } from '../api/client';
import type { Session } from '../types/domain';

interface AuthContextValue {
  session: Session | null;
  setAuthenticatedSession: (session: Session) => void;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session | null>(getSession());

  const value = useMemo<AuthContextValue>(() => ({
    session,
    setAuthenticatedSession(nextSession) {
      saveSession(nextSession);
      setSession(nextSession);
    },
    logout() {
      clearSession();
      setSession(null);
    }
  }), [session]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used inside AuthProvider');
  }
  return context;
}

