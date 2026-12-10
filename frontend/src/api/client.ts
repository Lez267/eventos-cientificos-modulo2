import type { ApiResponse } from '../types/api';

const API_BASE = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/$/, '');
const TOKEN_KEY = 'eventos_mod2_token';

export class ApiClientError extends Error {
  status: number;
  codigo: string;
  erroresCampos?: Record<string, string>;

  constructor(status: number, codigo: string, mensaje: string, erroresCampos?: Record<string, string>) {
    super(mensaje);
    this.status = status;
    this.codigo = codigo;
    this.erroresCampos = erroresCampos;
  }
}

export function getStoredToken(): string | null {
  return sessionStorage.getItem(TOKEN_KEY);
}

export function setStoredToken(token: string | null): void {
  if (token) {
    sessionStorage.setItem(TOKEN_KEY, token);
  } else {
    sessionStorage.removeItem(TOKEN_KEY);
  }
}

export async function apiRequest<T>(
  path: string,
  options: RequestInit = {}
): Promise<ApiResponse<T>> {
  const token = getStoredToken();
  const headers = new Headers(options.headers || {});
  if (!headers.has('Content-Type') && options.body) {
    headers.set('Content-Type', 'application/json');
  }
  if (token && !headers.has('Authorization')) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  let response: Response;
  try {
    response = await fetch(`${API_BASE}${path}`, {
      ...options,
      headers,
    });
  } catch {
    throw new ApiClientError(
      0,
      'ERROR_CONEXION',
      'No se pudo establecer comunicación con el servidor. Verifica tu conexión e inténtalo nuevamente.'
    );
  }

  let body: ApiResponse<T> | null = null;
  try {
    body = (await response.json()) as ApiResponse<T>;
  } catch {
    body = null;
  }

  if (!response.ok || !body || !body.exito) {
    const mensaje =
      body?.mensaje ||
      (response.status === 401
        ? 'Tu sesión expiró o no es válida. Inicia sesión nuevamente.'
        : response.status === 403
          ? 'No tienes autorización para realizar esta acción.'
          : 'No se pudo completar la operación. Inténtalo nuevamente.');
    throw new ApiClientError(
      response.status,
      body?.codigo || 'ERROR_OPERACION',
      mensaje,
      body?.erroresCampos
    );
  }

  return body;
}

export function formatDate(iso?: string | null): string {
  if (!iso) return '—';
  const parsed = new Date(iso.includes('T') ? iso : `${iso}T12:00:00`);
  if (Number.isNaN(parsed.getTime())) return iso;
  return new Intl.DateTimeFormat('es-MX', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  }).format(parsed);
}

export function formatDateTime(iso?: string | null): string {
  if (!iso) return '—';
  const parsed = new Date(iso);
  if (Number.isNaN(parsed.getTime())) return iso;
  return new Intl.DateTimeFormat('es-MX', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  }).format(parsed);
}
