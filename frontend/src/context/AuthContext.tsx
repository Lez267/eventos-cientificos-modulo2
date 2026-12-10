import React, { createContext, useCallback, useContext, useEffect, useRef, useState } from 'react';
import { apiRequest, getStoredToken, setStoredToken } from '../api/client';
import type { LoginResponse, UsuarioSesionDto } from '../types/api';

interface AuthContextValue {
  usuario: UsuarioSesionDto | null;
  cargando: boolean;
  avisoInactividad: boolean;
  login: (correo: string, contrasena: string) => Promise<UsuarioSesionDto>;
  logout: () => Promise<void>;
  tieneRol: (...roles: string[]) => boolean;
  descartarAvisoInactividad: () => void;
}

const AuthContext = createContext<AuthContextValue | null>(null);

const INACTIVITY_WARN_MS = 25 * 60 * 1000; // Aviso a los 25 min (expiración servidor: 30 min)
const INACTIVITY_EXPIRE_MS = 30 * 60 * 1000;

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [usuario, setUsuario] = useState<UsuarioSesionDto | null>(null);
  const [cargando, setCargando] = useState(true);
  const [avisoInactividad, setAvisoInactividad] = useState(false);

  const warnTimer = useRef<number | null>(null);
  const expireTimer = useRef<number | null>(null);

  const limpiarTimers = useCallback(() => {
    if (warnTimer.current) window.clearTimeout(warnTimer.current);
    if (expireTimer.current) window.clearTimeout(expireTimer.current);
  }, []);

  const cerrarLocal = useCallback(() => {
    limpiarTimers();
    setStoredToken(null);
    setUsuario(null);
    setAvisoInactividad(false);
  }, [limpiarTimers]);

  const logout = useCallback(async () => {
    try {
      if (getStoredToken()) {
        await apiRequest<void>('/api/v1/auth/logout', { method: 'POST' });
      }
    } catch {
      // Aunque falle la red, invalidamos la sesión local
    } finally {
      cerrarLocal();
    }
  }, [cerrarLocal]);

  const reiniciarTemporizador = useCallback(() => {
    if (!usuario) return;
    limpiarTimers();
    setAvisoInactividad(false);
    warnTimer.current = window.setTimeout(() => {
      setAvisoInactividad(true);
    }, INACTIVITY_WARN_MS);
    expireTimer.current = window.setTimeout(() => {
      void logout();
    }, INACTIVITY_EXPIRE_MS);
  }, [usuario, limpiarTimers, logout]);

  useEffect(() => {
    const token = getStoredToken();
    if (!token) {
      setCargando(false);
      return;
    }
    apiRequest<UsuarioSesionDto>('/api/v1/auth/me')
      .then((res) => setUsuario(res.datos))
      .catch(() => setStoredToken(null))
      .finally(() => setCargando(false));
  }, []);

  useEffect(() => {
    if (!usuario) {
      limpiarTimers();
      return;
    }
    reiniciarTemporizador();
    const events = ['click', 'keydown', 'mousemove', 'scroll'];
    const handler = () => reiniciarTemporizador();
    events.forEach((ev) => window.addEventListener(ev, handler, { passive: true }));
    return () => {
      events.forEach((ev) => window.removeEventListener(ev, handler));
      limpiarTimers();
    };
  }, [usuario, reiniciarTemporizador, limpiarTimers]);

  const login = useCallback(async (correo: string, contrasena: string) => {
    const res = await apiRequest<LoginResponse>('/api/v1/auth/login', {
      method: 'POST',
      body: JSON.stringify({ correo, contrasena }),
    });
    setStoredToken(res.datos.token);
    setUsuario(res.datos.usuario);
    return res.datos.usuario;
  }, []);

  const tieneRol = useCallback(
    (...roles: string[]) => {
      if (!usuario) return false;
      return roles.some((r) => usuario.roles.includes(r));
    },
    [usuario]
  );

  return (
    <AuthContext.Provider
      value={{
        usuario,
        cargando,
        avisoInactividad,
        login,
        logout,
        tieneRol,
        descartarAvisoInactividad: () => reiniciarTemporizador(),
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth debe utilizarse dentro de AuthProvider');
  return ctx;
}
