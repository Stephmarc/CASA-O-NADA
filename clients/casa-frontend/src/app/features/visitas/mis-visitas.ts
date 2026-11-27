import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { VisitaService } from './visita-service';
import { Visita } from './visita.model';

// Visitas del cliente, de la más próxima a la más lejana
@Component({
  selector: 'app-mis-visitas',
  imports: [RouterLink, DatePipe],
  templateUrl: './mis-visitas.html',
})
export class MisVisitas implements OnInit {
  private readonly visitaService = inject(VisitaService);

  protected readonly visitas = signal<Visita[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    this.cargar();
  }

  private cargar(): void {
    this.visitaService.listar().subscribe({
      next: (data) => {
        this.visitas.set(data);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set('No se pudieron cargar tus visitas.');
        this.cargando.set(false);
      },
    });
  }

  // Solo se cancela una visita programada y hasta el día anterior (lo vuelve a validar el backend)
  protected puedeCancelar(visita: Visita): boolean {
    return visita.estado === 'PROGRAMADA' && visita.fecha > this.hoy();
  }

  cancelar(visita: Visita): void {
    if (!confirm('¿Seguro que quieres cancelar esta visita?')) return;
    this.visitaService.cancelar(visita.id).subscribe({
      next: () => this.cargar(),
      error: (err: HttpErrorResponse) => this.error.set(err.error?.message ?? 'No se pudo cancelar la visita.'),
    });
  }

  private hoy(): string {
    const d = new Date();
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
  }
}
