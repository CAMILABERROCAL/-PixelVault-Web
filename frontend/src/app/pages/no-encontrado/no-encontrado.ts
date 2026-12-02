import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-no-encontrado',
  imports: [RouterLink],
  template: `
    <section class="tarjeta-form">
      <h1>Página no encontrada</h1>
      <p class="sub">La ruta que buscas no existe.</p>
      <a routerLink="/" class="btn btn-primario">Volver al catálogo</a>
    </section>
  `,
})
export class NoEncontrado {}
