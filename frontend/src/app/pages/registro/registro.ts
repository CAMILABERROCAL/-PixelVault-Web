import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { CampoError } from '../../components/campo-error/campo-error';
import { AuthService } from '../../core/auth.service';
import { ErrorApi } from '../../core/models';
import { camposIguales, passwordFuerte } from '../../core/validators';

@Component({
  selector: 'app-registro',
  imports: [ReactiveFormsModule, RouterLink, CampoError],
  templateUrl: './registro.html',
})
export class Registro {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly form = this.fb.group(
    {
      nombre: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
      apellido: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
      correo: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
      password: ['', [Validators.required, Validators.minLength(8), passwordFuerte]],
      confirmar: ['', [Validators.required]],
    },
    { validators: camposIguales('password', 'confirmar') },
  );

  readonly enviando = signal(false);
  readonly error = signal('');

  get f() {
    return this.form.controls;
  }

  registrar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.enviando.set(true);
    this.error.set('');

    const { confirmar, ...datos } = this.form.getRawValue();
    void confirmar;

    this.auth.registrar(datos).subscribe({
      next: () => this.router.navigate(['/login'], { queryParams: { registrado: 1 } }),
      error: (e: HttpErrorResponse) => {
        const api = e.error as ErrorApi | null;
        if (e.status === 400 && api?.campos) {
          for (const [campo, mensaje] of Object.entries(api.campos)) {
            this.form.get(campo)?.setErrors({ servidor: mensaje });
            this.form.get(campo)?.markAsTouched();
          }
        } else {
          this.error.set(
            e.status === 0
              ? 'No hay conexión con el servidor. Verifica que el backend esté activo.'
              : (api?.mensaje ?? 'No se pudo completar el registro.'),
          );
        }
        this.enviando.set(false);
      },
    });
  }
}
