import React, { createContext, useContext, useState, useCallback, useEffect } from 'react';
import type { AuthUser, UserRole } from '../types';
import { authApi, getToken, setToken, clearToken } from '../services/api';

interface AuthContextValue {
  user: AuthUser | null;
  isAuthenticated: boolean;
  loading: boolean;          // initial bootstrap (verifying token with backend)
  login: (email: string, password: string) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser]       = useState<AuthUser | null>(null);
  const [loading, setLoading] = useState<boolean>(!!getToken());

  // Bootstrap: if we have a token, verify it by fetching /auth/me
  useEffect(() => {
    if (!getToken()) { setLoading(false); return; }
    authApi.me()
      .then(setUser)
      .catch(() => clearToken())
      .finally(() => setLoading(false));
  }, []);

  const login = useCallback(async (email: string, password: string) => {
    const { token, user } = await authApi.login(email, password);
    setToken(token);
    setUser(user);
  }, []);

  const logout = useCallback(() => {
    clearToken();
    setUser(null);
  }, []);

  return (
    <AuthContext.Provider value={{ user, isAuthenticated: !!user, loading, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = (): AuthContextValue => {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
};

// Role-based navigation helper — mirrors backend @PreAuthorize matrix
export const ROLE_NAV: Record<UserRole, string[]> = {
  ADMIN:      ['dashboard', 'patients', 'medecins', 'consultations', 'ordonnances', 'laboratoire', 'pharmacie'],
  MEDECIN:    ['dashboard', 'patients', 'consultations', 'ordonnances', 'laboratoire'],
  PATIENT:    ['dashboard', 'consultations', 'ordonnances', 'laboratoire'],
  PHARMACIEN: ['dashboard', 'ordonnances', 'pharmacie'],
};

export const canAccess = (user: AuthUser | null, module: string): boolean => {
  if (!user) return false;
  return ROLE_NAV[user.role].includes(module);
};
