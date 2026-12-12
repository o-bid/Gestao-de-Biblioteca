export type RoleUsuario = 'ADMIN' | 'BIBLIOTECARIO';

export interface Usuario {
  id: number;
  nome: string;
  email: string;
  role: RoleUsuario;
  ativo: boolean;
  criadoEm: string | null;
  atualizadoEm: string | null;
  versao: number;
}

export interface LoginRequest {
  email: string;
  senha: string;
}

export interface LoginResponse {
  token: string;
  expiraEm: string;
  usuario: Usuario;
}

export interface CadastroRequest {
  nome: string;
  email: string;
  senha: string;
}

export interface UsuarioRequest {
  nome: string;
  email: string;
  senha: string | null;
  role: RoleUsuario;
  ativo: boolean;
}
