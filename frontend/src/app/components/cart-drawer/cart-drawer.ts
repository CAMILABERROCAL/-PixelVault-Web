import { DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { CartService } from '../../core/cart.service';

@Component({
  selector: 'app-cart-drawer',
  imports: [DecimalPipe],
  templateUrl: './cart-drawer.html',
})
export class CartDrawer {
  readonly carrito = inject(CartService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly aviso = signal('');
  readonly procesando = signal(false);
  readonly claveCopiada = signal<string | null>(null);

  proceder(): void {
    if (!this.auth.autenticado()) {
      this.carrito.abierto.set(false);
      this.router.navigate(['/login'], { queryParams: { returnUrl: '/' } });
      return;
    }

    if (this.carrito.items().length === 0 || this.procesando()) {
      return;
    }

    this.aviso.set('');
    this.procesando.set(true);

    this.aviso.set('');
    this.procesando.set(true);

    this.carrito.confirmarCompra().subscribe({
    next: () => this.procesando.set(false),
    error: (e) => {
      this.procesando.set(false);
      this.aviso.set(e.error?.mensaje ?? 'No se pudo completar la compra.');
      },
    });
  }

  copiarClave(clave: string): void {
    if (navigator.clipboard?.writeText) {
      navigator.clipboard.writeText(clave).catch(() => {});
    }
    this.claveCopiada.set(clave);
    setTimeout(() => {
      if (this.claveCopiada() === clave) {
        this.claveCopiada.set(null);
      }
    }, 1800);
  }

  cerrarModalExito(): void {
    this.claveCopiada.set(null);
    this.carrito.limpiarCompra();
    this.carrito.abierto.set(false);
  }

  cerrar(): void {
    this.aviso.set('');
    this.carrito.abierto.set(false);
  }
}