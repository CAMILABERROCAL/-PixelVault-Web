// Modelos TypeScript que reflejan los DTO y entidades del backend Spring Boot.

export type Rol = 'ADMIN' | 'CLIENTE';

export interface Videojuego {
  id?: number;
  titulo: string;
  descripcion?: string | null;
  genero: string;
  plataforma: string;
  precio: number;
  /** Calculado por el backend a partir de licencias DISPONIBLES (solo lectura). */
  stock?: number;
  imagenUrl?: string | null;
  activo: boolean;
}

export interface LoginRequest {
  correo: string;
  password: string;
}

export interface RegistroRequest {
  nombre: string;
  apellido: string;
  correo: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  tipo: string;
  expiraEnSegundos: number;
  nombre: string;
  correo: string;
  rol: Rol;
}

export interface Sesion {
  token: string;
  nombre: string;
  correo: string;
  rol: Rol;
  /** Marca de tiempo (ms) en que vence el token. */
  expira: number;
}

export interface ItemCarrito {
  videojuego: Videojuego;
  cantidad: number;
}

/** Formato de error que devuelve GlobalExceptionHandler en el backend. */
export interface ErrorApi {
  status: number;
  error: string;
  mensaje: string;
  campos?: Record<string, string>;
}
