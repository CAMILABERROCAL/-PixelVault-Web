import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { AuthResponse, LoginRequest, RegistroRequest, Sesion } from './models';
import { CartService } from './cart.service';


const CLAVE_SESION = 'pixelvault.sesion';

/** Autenticación con JWT: inicia/cierra sesión y guarda el token en localStorage. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly cart = inject(CartService);
  private readonly _sesion = signal<Sesion | null>(this.leerSesionGuardada());

  readonly sesion = this._sesion.asReadonly();
  readonly autenticado = computed(() => {
    const s = this._sesion();
    return !!s && s.expira > Date.now();
  });
  readonly esAdmin = computed(() => this.autenticado() && this._sesion()?.rol === 'ADMIN');

  get token(): string | null {
    return this.autenticado() ? this._sesion()!.token : null;
  }

  login(datos: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>('/api/auth/login', datos).pipe(
      tap((resp) =>
        this.guardarSesion({
          token: resp.token,
          nombre: resp.nombre,
          correo: resp.correo,
          rol: resp.rol,
          expira: Date.now() + resp.expiraEnSegundos * 1000,
        }),
      ),
    );
  }

  registrar(datos: RegistroRequest): Observable<{ mensaje: string; correo: string }> {
    return this.http.post<{ mensaje: string; correo: string }>('/api/auth/registro', datos);
  }

  logout(irAlLogin = false): void {
    this.cart.limpiarSesion(); 
    this._sesion.set(null);
    try {
      localStorage.removeItem(CLAVE_SESION);
    } catch {
      /* almacenamiento no disponible */
    }
    this.router.navigate([irAlLogin ? '/login' : '/']);
  }

  private guardarSesion(sesion: Sesion): void {
    this._sesion.set(sesion);
    try {
      localStorage.setItem(CLAVE_SESION, JSON.stringify(sesion));
    } catch {
      /* almacenamiento no disponible: la sesión vive solo en memoria */
    }
  }

  private leerSesionGuardada(): Sesion | null {
    try {
      const texto = localStorage.getItem(CLAVE_SESION);
      if (!texto) return null;
      const sesion = JSON.parse(texto) as Sesion;
      return sesion.expira > Date.now() ? sesion : null;
    } catch {
      return null;
    }
  }

  
}
