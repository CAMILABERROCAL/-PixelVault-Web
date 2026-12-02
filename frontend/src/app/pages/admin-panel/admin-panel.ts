import { HttpErrorResponse } from '@angular/common/http';
import { DecimalPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ErrorApi, Videojuego } from '../../core/models';
import { VideojuegoService } from '../../core/videojuego.service';

@Component({
  selector: 'app-admin-panel',
  imports: [RouterLink, DecimalPipe],
  templateUrl: './admin-panel.html',
})
export class AdminPanel {
  private readonly servicio = inject(VideojuegoService);

  readonly videojuegos = signal<Videojuego[]>([]);
  readonly cargando = signal(true);
  readonly error = signal('');
  readonly mensaje = signal('');

  readonly totalLicencias = computed(() =>
    this.videojuegos().reduce((suma, v) => suma + (v.stock ?? 0), 0),
  );
  readonly totalGeneros = computed(() => new Set(this.videojuegos().map((v) => v.genero)).size);

  constructor() {
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);
    this.servicio.listar().subscribe({
      next: (lista) => {
        this.videojuegos.set(lista);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set('No se pudo cargar el inventario.');
        this.cargando.set(false);
      },
    });
  }

  eliminar(juego: Videojuego): void {
    if (!juego.id || !confirm(`¿Desactivar "${juego.titulo}"? Dejará de mostrarse en el catálogo, pero se conservan las compras. Puedes reactivarlo desde Editar.`)) {
      return;
    }

    this.error.set('');
    this.servicio.eliminar(juego.id).subscribe({
      next: () => {
        this.mensaje.set(`"${juego.titulo}" fue desactivado.`);
        this.videojuegos.update((lista) =>
          lista.map((v) => (v.id === juego.id ? { ...v, activo: false } : v)),
        );
      },
      error: (e: HttpErrorResponse) => {
        const api = e.error as ErrorApi | null;
        this.error.set(api?.mensaje ?? 'No se pudo desactivar el videojuego.');
      },
    });
  }
}
