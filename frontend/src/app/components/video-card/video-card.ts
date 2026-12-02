import { DecimalPipe } from '@angular/common';
import { Component, computed, input, output } from '@angular/core';
import { Videojuego } from '../../core/models';

/** Tarjeta de un videojuego del catálogo (entrada: el juego; salida: evento "agregar"). */
@Component({
  selector: 'app-video-card',
  imports: [DecimalPipe],
  templateUrl: './video-card.html',
})
export class VideoCard {
  readonly juego = input.required<Videojuego>();
  readonly agregar = output<Videojuego>();

  readonly sinStock = computed(() => (this.juego().stock ?? 0) <= 0);
}
