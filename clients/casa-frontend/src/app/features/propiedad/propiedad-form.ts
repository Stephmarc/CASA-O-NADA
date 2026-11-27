import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { PropiedadService } from './propiedad-service';
import { TipoPropiedadService } from './tipoPropiedad-service';
import { TipoPropiedad } from './tipoPropiedad.model';

type Campo = 'nombre' | 'descripcion' | 'tipoPropiedadId' | 'direccion' | 'ciudad' | 'areaM2' | 'dormitorios' | 'precio';

// Crear o editar una propiedad (VENDEDOR o ADMIN). Sigue el mismo patrón que tipoPropiedad-form.
@Component({
  selector: 'app-propiedad-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './propiedad-form.html',
})
export class PropiedadForm {
  private readonly fb = inject(FormBuilder);
  private readonly propiedadService = inject(PropiedadService);
  private readonly tipoPropiedadService = inject(TipoPropiedadService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  protected readonly id = signal<number | null>(null);
  protected readonly tipos = signal<TipoPropiedad[]>([]);
  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);

  // La disponibilidad (stock) no se edita aquí: la cambian las reservas y los pagos
  private stock = 1;

  protected readonly form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    descripcion: ['', [Validators.maxLength(255)]],
    tipoPropiedadId: [0, [Validators.required, Validators.min(1)]],
    direccion: ['', [Validators.required, Validators.maxLength(200)]],
    ciudad: ['', [Validators.required, Validators.maxLength(80)]],
    areaM2: [100, [Validators.required, Validators.min(1)]],
    dormitorios: [2, [Validators.required, Validators.min(0)]],
    precio: [1000, [Validators.required, Validators.min(1)]],
    activo: [true],
  });

  constructor() {
    this.tipoPropiedadService.listar().subscribe((tipos) => this.tipos.set(tipos));

    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      const id = Number(idParam);
      this.id.set(id);
      this.cargando.set(true);
      this.propiedadService.obtener(id).subscribe({
        next: (p) => {
          this.stock = p.stock;
          this.form.patchValue({ ...p, tipoPropiedadId: p.tipoPropiedad.id });
          this.cargando.set(false);
        },
        error: () => {
          this.error.set('No se pudo cargar la propiedad.');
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
    const valor = { ...this.form.getRawValue(), stock: this.stock };
    const id = this.id();
    const peticion = id ? this.propiedadService.actualizar(id, valor) : this.propiedadService.crear(valor);

    peticion.subscribe({
      next: () => this.router.navigate(['/mis-propiedades']),
      error: (err: HttpErrorResponse) => {
        this.error.set(
          err.status === 404
            ? 'Solo puedes editar tus propias propiedades.'
            : err.status === 403
              ? 'No tienes permiso para esta acción.'
              : 'No se pudo guardar la propiedad. Revisa los datos.',
        );
      },
    });
  }

  protected mensajeValidacion(campo: Campo): string {
    const control = this.form.controls[campo];
    if (!control.touched) return '';
    if (control.hasError('required')) return 'Este campo es obligatorio.';
    if (control.hasError('min')) return 'Ingresa un valor válido.';
    if (control.hasError('maxlength')) {
      return `Máximo ${control.getError('maxlength').requiredLength} caracteres.`;
    }
    return '';
  }
}
