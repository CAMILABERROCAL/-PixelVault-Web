import { Component, computed, effect, input, signal } from '@angular/core';
import { AbstractControl, ValidationErrors } from '@angular/forms';

/**
 * Muestra el mensaje de validación de un control cuando fue tocado y es inválido.
 * Escucha los eventos del control (valor, estado, touched) para repintarse solo.
 */
@Component({
  selector: 'app-campo-error',
  template: `
    @if (errores(); as e) {
      <small class="error-campo">{{ mensaje(e) }}</small>
    }
  `,
})
export class CampoError {
  readonly control = input.required<AbstractControl>();

  /** Se incrementa cada vez que el control emite un evento, para recalcular. */
  private readonly version = signal(0);

  readonly errores = computed(() => {
    this.version();
    const c = this.control();
    return c.touched && c.errors ? c.errors : null;
  });

  constructor() {
    effect((onCleanup) => {
      const suscripcion = this.control().events.subscribe(() =>
        this.version.update((v) => v + 1),
      );
      onCleanup(() => suscripcion.unsubscribe());
    });
  }

  mensaje(e: ValidationErrors): string {
    if (e['servidor']) return e['servidor'];
    if (e['required']) return 'Este campo es obligatorio';
    if (e['email']) return 'Ingresa un correo válido';
    if (e['minlength']) return `Mínimo ${e['minlength'].requiredLength} caracteres`;
    if (e['maxlength']) return `Máximo ${e['maxlength'].requiredLength} caracteres`;
    if (e['min']) return `El valor mínimo es ${e['min'].min}`;
    if (e['max']) return `El valor máximo es ${e['max'].max}`;
    if (e['passwordFuerte']) return 'Debe incluir al menos una letra y un número';
    if (e['noCoinciden']) return 'Las contraseñas no coinciden';
    if (e['urlImagen']) return 'Usa una ruta (/img/juego.jpg) o una URL http(s)';
    return 'Valor no válido';
  }
}
