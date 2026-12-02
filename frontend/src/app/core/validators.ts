import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

/** Contraseña con al menos una letra y un número (la longitud mínima se valida aparte). */
export const passwordFuerte: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const valor = (control.value ?? '') as string;
  if (!valor) return null;
  return /[A-Za-z]/.test(valor) && /\d/.test(valor) ? null : { passwordFuerte: true };
};

/** Valida a nivel de formulario que dos campos tengan el mismo valor. */
export function camposIguales(campo: string, confirmacion: string): ValidatorFn {
  return (grupo: AbstractControl): ValidationErrors | null => {
    const a = grupo.get(campo);
    const b = grupo.get(confirmacion);
    if (!a || !b || !b.value) return null;
    return a.value === b.value ? null : { noCoinciden: true };
  };
}

/** Acepta vacío, una ruta local (/img/x.jpg) o una URL http(s). */
export const urlImagenOpcional: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const valor = ((control.value ?? '') as string).trim();
  if (!valor) return null;
  return /^(\/[^\s]*|https?:\/\/[^\s]+)$/i.test(valor) ? null : { urlImagen: true };
};
