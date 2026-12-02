import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CampoError } from '../../components/campo-error/campo-error';
import { ErrorApi, Videojuego } from '../../core/models';
import { urlImagenOpcional } from '../../core/validators';
import { VideojuegoService } from '../../core/videojuego.service';

/** Formulario reutilizado para crear (/admin/videojuegos/nuevo) y editar (/:id/editar). */
@Component({
  selector: 'app-admin-form',
  imports: [ReactiveFormsModule, RouterLink, CampoError],
  templateUrl: './admin-form.html',
})
export class AdminForm {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly servicio = inject(VideojuegoService);
  private readonly router = inject(Router);
  private readonly ruta = inject(ActivatedRoute);

  readonly id = Number(this.ruta.snapshot.paramMap.get('id')) || null;
  readonly editando = this.id !== null;
  readonly stockActual = signal(0);
  readonly form = this.fb.group({
    titulo: ['', [Validators.required, Validators.maxLength(150)]],
    genero: ['', [Validators.required, Validators.maxLength(80)]],
    plataforma: ['', [Validators.required, Validators.maxLength(80)]],
    precio: [0, [Validators.required, Validators.min(0.01), Validators.max(99999999)]],
    imagenUrl: ['', [Validators.maxLength(500), urlImagenOpcional]],
    descripcion: ['', [Validators.maxLength(1000)]],
    activo: [true],
    stock: [3, [Validators.required, Validators.min(0), Validators.max(500)]],
  });

  readonly cargando = signal(this.editando);
  readonly enviando = signal(false);
  readonly error = signal('');

  get f() {
    return this.form.controls;
  }

  constructor() {
    if (this.id !== null) {
      this.servicio.buscar(this.id).subscribe({
        next: (v) => {
          this.form.patchValue({
            titulo: v.titulo,
            genero: v.genero,
            plataforma: v.plataforma,
            precio: v.precio,
            imagenUrl: v.imagenUrl ?? '',
            descripcion: v.descripcion ?? '',
            activo: v.activo,
            stock: v.stock ?? 0,
          });
          this.stockActual.set(v.stock ?? 0);
          this.cargando.set(false);
        },
        error: () => {
          this.error.set('No se encontró el videojuego solicitado.');
          this.cargando.set(false);
        },
      });
    }
  }

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const valores = this.form.getRawValue();
    const datos: Videojuego = {
      ...valores,
      titulo: valores.titulo.trim(),
      genero: valores.genero.trim(),
      plataforma: valores.plataforma.trim(),
      imagenUrl: valores.imagenUrl.trim() || null,
      descripcion: valores.descripcion.trim() || null,
    };

    this.enviando.set(true);
    this.error.set('');

    const peticion =
      this.id !== null ? this.servicio.actualizar(this.id, datos) : this.servicio.crear(datos);

    peticion.subscribe({
      next: () => this.router.navigate(['/admin']),
      error: (e: HttpErrorResponse) => {
        const api = e.error as ErrorApi | null;
        if (e.status === 400 && api?.campos) {
          for (const [campo, mensaje] of Object.entries(api.campos)) {
            this.form.get(campo)?.setErrors({ servidor: mensaje });
            this.form.get(campo)?.markAsTouched();
          }
        } else {
          this.error.set(api?.mensaje ?? 'No se pudo guardar el videojuego.');
        }
        this.enviando.set(false);
      },
    });
  }
}
