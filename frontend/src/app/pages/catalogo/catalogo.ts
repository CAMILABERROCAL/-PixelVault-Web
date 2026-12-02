import { Component, computed, effect, inject, signal, untracked } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { VideoCard } from '../../components/video-card/video-card';
import { CartService } from '../../core/cart.service';
import { Videojuego } from '../../core/models';
import { VideojuegoService } from '../../core/videojuego.service';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-catalogo',
  imports: [VideoCard],
  templateUrl: './catalogo.html',
})
export class Catalogo {
  private readonly servicio = inject(VideojuegoService);
  private readonly carrito = inject(CartService);
  private readonly ruta = inject(ActivatedRoute);
  private readonly auth = inject(AuthService);

  readonly videojuegos = signal<Videojuego[]>([]);
  readonly cargando = signal(true);
  readonly error = signal('');
  readonly mensaje = signal('');
  readonly busqueda = signal('');
  readonly genero = signal('');
  readonly sinPermiso = this.ruta.snapshot.queryParamMap.has('sinPermiso');

  readonly generos = computed(() =>
    [...new Set(this.videojuegos().map((v) => v.genero))].sort(),
  );

  readonly filtrados = computed(() => {
    const texto = this.busqueda().trim().toLowerCase();
    const genero = this.genero();
    return this.videojuegos().filter(
      (v) =>
        v.activo !== false &&
        (!genero || v.genero === genero) &&
        (!texto ||
          v.titulo.toLowerCase().includes(texto) ||
          v.plataforma.toLowerCase().includes(texto)),
    );
  });

    constructor() {
    effect(() => {
      this.carrito.version(); // se re-ejecuta cuando hay una compra
      untracked(() => this.cargar());
    });
  }

  agregar(juego: Videojuego): void {
    if (this.auth.esAdmin()) {
      this.mensaje.set('El administrador no puede comprar. Usa una cuenta de cliente.');
      return;
    }

    const agregado = this.carrito.agregar(juego);
    this.mensaje.set(
      agregado
        ? `"${juego.titulo}" se agregó al carrito.`
        : `Ya agregaste todas las licencias disponibles de "${juego.titulo}".`,
    );
  }

  private cargar(): void {
    this.servicio.listar().subscribe({
      next: (lista) => {
        this.videojuegos.set(lista);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set('No se pudo cargar el catálogo. Verifica que el backend esté activo en el puerto 8081.');
        this.cargando.set(false);
      },
    });
  }
}
