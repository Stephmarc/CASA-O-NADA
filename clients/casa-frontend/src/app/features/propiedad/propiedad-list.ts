import { Component, OnInit, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth-service';
import { PropiedadService } from './propiedad-service';
import { Propiedad } from './propiedad.model';

// Gestión de propiedades: el VENDEDOR ve las suyas y el ADMIN ve todas (incluidas las no publicadas)
@Component({
  selector: 'app-propiedad-list',
  imports: [RouterLink],
  templateUrl: './propiedad-list.html',
})
export class PropiedadList implements OnInit {
  protected readonly auth = inject(AuthService);
  private readonly propiedadService = inject(PropiedadService);

  protected readonly propiedades = signal<Propiedad[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly errorAccion = signal<string | null>(null);

  ngOnInit(): void {
    this.cargar();
  }

  private cargar(): void {
    this.cargando.set(true);
    this.propiedadService.listar().subscribe({
      next: (data) => {
        const esAdmin = this.auth.tieneRol('ADMIN');
        const visibles = esAdmin ? data : data.filter((p) => p.idVendedor === this.auth.idCliente());
        // Primero las publicadas y, dentro de cada grupo, las más recientes
        this.propiedades.set(visibles.sort((a, b) => Number(b.activo) - Number(a.activo) || b.id - a.id));
        this.cargando.set(false);
      },
      error: () => {
        this.error.set('No se pudo cargar la lista de propiedades.');
        this.cargando.set(false);
      },
    });
  }

  eliminar(propiedad: Propiedad): void {
    if (!confirm(`¿Seguro que quieres eliminar "${propiedad.nombre}"?`)) {
      return;
    }
    this.errorAccion.set(null);
    this.propiedadService.eliminar(propiedad.id).subscribe({
      next: () => this.cargar(),
      error: (err: HttpErrorResponse) => {
        if (err.status === 404) {
          this.errorAccion.set('Solo puedes eliminar tus propias propiedades.');
        } else if (err.status === 403) {
          this.errorAccion.set('No tienes permiso para esta acción.');
        } else {
          this.errorAccion.set('No se pudo eliminar la propiedad.');
        }
      },
    });
  }
}
