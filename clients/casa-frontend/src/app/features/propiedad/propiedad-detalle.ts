import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth-service';
import { PropiedadService } from './propiedad-service';
import { Propiedad } from './propiedad.model';
import { FotoPropiedad } from './foto-propiedad';

// Ficha de una propiedad: foto, datos, caja de reserva y propiedades similares
@Component({
  selector: 'app-propiedad-detalle',
  imports: [RouterLink, FotoPropiedad],
  templateUrl: './propiedad-detalle.html',
})
export class PropiedadDetalle implements OnInit {
  protected readonly auth = inject(AuthService);
  private readonly propiedadService = inject(PropiedadService);
  private readonly route = inject(ActivatedRoute);

  protected readonly propiedad = signal<Propiedad | null>(null);
  protected readonly similares = signal<Propiedad[]>([]);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    // Al pulsar una propiedad similar cambia el id de la URL y se vuelve a cargar
    this.route.paramMap.subscribe((params) => this.cargar(Number(params.get('id'))));
  }

  protected puedeReservar(p: Propiedad): boolean {
    return p.stock === 1 && (!this.auth.autenticado() || this.auth.tieneRol('CLIENTE'));
  }

  private cargar(id: number): void {
    this.error.set(null);
    this.propiedadService.obtener(id).subscribe({
      next: (propiedad) => {
        this.propiedad.set(propiedad);
        this.cargarSimilares(propiedad);
      },
      error: () => this.error.set('No encontramos esta propiedad.'),
    });
  }

  // Mismo tipo de propiedad, publicadas y distintas a la actual (máximo 3)
  private cargarSimilares(actual: Propiedad): void {
    this.propiedadService.listar().subscribe((todas) =>
      this.similares.set(
        todas
          .filter((p) => p.activo && p.id !== actual.id && p.tipoPropiedad?.id === actual.tipoPropiedad?.id)
          .slice(0, 3),
      ),
    );
  }
}
