import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CampoError } from '../../components/campo-error/campo-error';
import { AuthService } from '../../core/auth.service';
import { ErrorApi } from '../../core/models';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, RouterLink, CampoError],
  templateUrl: './login.html',
})
export class Login {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly ruta = inject(ActivatedRoute);

  readonly form = this.fb.group({
    correo: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required]],
  });

  readonly enviando = signal(false);
  readonly error = signal('');
  readonly verClave = signal(false);
  readonly registrado = this.ruta.snapshot.queryParamMap.has('registrado');

  get f() {
    return this.form.controls;
  }

  ingresar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.enviando.set(true);
    this.error.set('');

    this.auth.login(this.form.getRawValue()).subscribe({
      next: (resp) => {
        const destino =
          this.ruta.snapshot.queryParamMap.get('returnUrl') ?? (resp.rol === 'ADMIN' ? '/admin' : '/');
        this.router.navigateByUrl(destino);
      },
      error: (e: HttpErrorResponse) => {
        const api = e.error as ErrorApi | null;
        this.error.set(
          e.status === 0
            ? 'No hay conexión con el servidor. Verifica que el backend esté activo.'
            : (api?.mensaje ?? 'No se pudo iniciar sesión.'),
        );
        this.enviando.set(false);
      },
    });
  }
}
