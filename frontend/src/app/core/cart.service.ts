import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, map, tap } from 'rxjs';
import { ItemCarrito, Videojuego } from './models';

const CLAVE_CARRITO = 'pixelvault.carrito';

export interface LicenciaGenerada { titulo: string; plataforma?: string; clave: string; }
export interface ItemCompra { videojuegoId: number; titulo: string; cantidad: number; subtotal: number; }
export interface ResumenCompra {
  numeroOrden: string; fecha: string; items: ItemCompra[]; total: number; licencias: LicenciaGenerada[];
}

/** Carrito con finalización de compra, historial y entrega de licencias digitales. */
@Injectable({ providedIn: 'root' })
export class CartService {
  readonly items = signal<ItemCarrito[]>(this.cargar());
  readonly abierto = signal(false);
  readonly ultimaCompra = signal<ResumenCompra | null>(null);
  private readonly http = inject(HttpClient);
  readonly version = signal(0); // sube con cada compra para recargar el catálogo
  readonly historial = signal<ResumenCompra[]>([]);

  readonly cantidadTotal = computed(() => this.items().reduce((a, i) => a + i.cantidad, 0));
  readonly total = computed(() =>
    this.items().reduce((a, i) => a + i.cantidad * i.videojuego.precio, 0),
  );

  /** Devuelve false si ya se alcanzó el stock disponible. */
  agregar(videojuego: Videojuego): boolean {
    const maximo = videojuego.stock ?? Infinity;
    const actual = this.items().find((i) => i.videojuego.id === videojuego.id);

    if ((actual?.cantidad ?? 0) >= maximo) return false;

    this.items.update((lista) =>
      actual
        ? lista.map((i) => (i === actual ? { ...i, cantidad: i.cantidad + 1 } : i))
        : [...lista, { videojuego, cantidad: 1 }],
    );
    this.guardar();
    return true;
  }

  cambiarCantidad(id: number | undefined, delta: number): void {
    this.items.update((lista) =>
      lista
        .map((i) => {
          if (i.videojuego.id !== id) return i;
          const maximo = i.videojuego.stock ?? Infinity;
          return { ...i, cantidad: Math.min(maximo, i.cantidad + delta) };
        })
        .filter((i) => i.cantidad > 0),
    );
    this.guardar();
  }

  quitar(id: number | undefined): void {
    this.items.update((lista) => lista.filter((i) => i.videojuego.id !== id));
    this.guardar();
  }

  vaciar(): void {
    this.items.set([]);
    this.guardar();
  }

  
  limpiarCompra(): void {
    this.ultimaCompra.set(null);
  }

  private guardar(): void {
    try {
      localStorage.setItem(CLAVE_CARRITO, JSON.stringify(this.items()));
    } catch {
      /* sin almacenamiento: el carrito vive solo en memoria */
    }
  }

  private cargar(): ItemCarrito[] {
    try {
      const texto = localStorage.getItem(CLAVE_CARRITO);
      return texto ? (JSON.parse(texto) as ItemCarrito[]) : [];
    } catch {
      return [];
    }
  }

    confirmarCompra(): Observable<ResumenCompra> {
    const items = this.items().map((i) => ({ videojuegoId: i.videojuego.id!, cantidad: i.cantidad }));
    return this.http.post<ResumenCompra>('/api/compras', { items }).pipe(
      map((c) => this.formatear(c)),
      tap((resumen) => {
        this.ultimaCompra.set(resumen);
        this.historial.update((l) => [resumen, ...l]);
        this.vaciar();
        this.version.update((v) => v + 1);
      }),
    );
  }

  cargarHistorial(): void {
    this.http.get<ResumenCompra[]>('/api/compras/mis').subscribe({
      next: (lista) => this.historial.set(lista.map((c) => this.formatear(c))),
      error: () => this.historial.set([]),
    });
  }

  /** Al cerrar sesión: nada del usuario anterior queda en pantalla. */
  limpiarSesion(): void {
    this.items.set([]);
    this.historial.set([]);
    this.ultimaCompra.set(null);
    this.guardar();
  }

  private formatear(c: ResumenCompra): ResumenCompra {
    return { ...c, fecha: new Date(c.fecha).toLocaleString('es-PE', { dateStyle: 'medium', timeStyle: 'short' }) };
  }

  
}