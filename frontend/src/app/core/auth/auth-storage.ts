import { Usuario } from './auth.model';

const TOKEN_KEY = 'biblioteca.token';
const USUARIO_KEY = 'biblioteca.usuario';

export function readToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function readUsuario(): Usuario | null {
  const raw = localStorage.getItem(USUARIO_KEY);
  if (!raw) return null;
  try {
    return JSON.parse(raw) as Usuario;
  } catch {
    return null;
  }
}

export function saveSession(token: string, usuario: Usuario): void {
  localStorage.setItem(TOKEN_KEY, token);
  localStorage.setItem(USUARIO_KEY, JSON.stringify(usuario));
}

export function clearSession(): void {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USUARIO_KEY);
}
