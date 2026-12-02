import { DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { CartService } from '../../core/cart.service';

@Component({
  selector: 'app-mis-compras',
  imports: [DecimalPipe, RouterLink],
  templateUrl: './mis-compras.html',
})
export class MisCompras implements OnInit {
  readonly carrito = inject(CartService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly claveCopiada = signal<string | null>(null);

  ngOnInit(): void {
    if (!this.auth.autenticado()) {
      this.router.navigate(['/login'], { queryParams: { returnUrl: '/mis-compras' } });
      return;
    }
    if (this.auth.esAdmin()) {
      this.router.navigate(['/admin']);
      return;
    }
    this.carrito.cargarHistorial();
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

  
}