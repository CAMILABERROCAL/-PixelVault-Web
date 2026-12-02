import { DatePipe, DecimalPipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

interface Venta {
  numeroOrden: string;
  fecha: string;
  cliente: string;
  correo: string;
  total: number;
  licencias: number;
}

interface ResumenVentas {
  totalVendido: number;
  ventasHoy: number;
  pedidos: number;
  licenciasVendidas: number;
  ventas: Venta[];
}

@Component({
  selector: 'app-admin-ventas',
  imports: [RouterLink, DecimalPipe, DatePipe],
  templateUrl: './admin-ventas.html',
})
export class AdminVentas {
  private readonly http = inject(HttpClient);

  readonly resumen = signal<ResumenVentas | null>(null);
  readonly cargando = signal(true);
  readonly error = signal('');

  constructor() {
    this.http.get<ResumenVentas>('/api/admin/ventas').subscribe({
      next: (r) => {
        this.resumen.set(r);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set('No se pudieron cargar las ventas.');
        this.cargando.set(false);
      },
    });
  }
}