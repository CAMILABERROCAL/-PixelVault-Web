import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Videojuego } from './models';

/** Consume la API REST /api/videojuegos (GET público; POST/PUT/DELETE solo ADMIN). */
@Injectable({ providedIn: 'root' })
export class VideojuegoService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/videojuegos';

  listar(): Observable<Videojuego[]> {
    return this.http.get<Videojuego[]>(this.url);
  }

  buscar(id: number): Observable<Videojuego> {
    return this.http.get<Videojuego>(`${this.url}/${id}`);
  }

  crear(datos: Videojuego): Observable<Videojuego> {
    return this.http.post<Videojuego>(this.url, datos);
  }

  actualizar(id: number, datos: Videojuego): Observable<Videojuego> {
    return this.http.put<Videojuego>(`${this.url}/${id}`, datos);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
