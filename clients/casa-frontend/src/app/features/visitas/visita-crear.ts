import { Component, OnInit, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { PropiedadService } from '../propiedad/propiedad-service';
import { Propiedad } from '../propiedad/propiedad.model';
import { VisitaService } from './visita-service';

interface Parada {
  propiedad: Propiedad;
  hora: string;
}

// Agendar una visita: un día y hasta 3 propiedades, cada una con su hora
@Component({
  selector: 'app-visita-crear',
  imports: [FormsModule, RouterLink],
  templateUrl: './visita-crear.html',
})
export class VisitaCrear implements OnInit {
  private readonly propiedadService = inject(PropiedadService);
  private readonly visitaService = inject(VisitaService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  protected readonly maximo = 3;
  protected readonly disponibles = signal<Propiedad[]>([]);
  protected readonly paradas = signal<Parada[]>([]);
  protected readonly enviando = signal(false);
  protected readonly error = signal<string | null>(null);

  // Horario de atención: de 09:00 a 17:00, cada media hora
  protected readonly horas = Array.from({ length: 17 }, (_, i) => {
    const minutos = 9 * 60 + i * 30;
    return `${String(Math.floor(minutos / 60)).padStart(2, '0')}:${minutos % 60 === 0 ? '00' : '30'}`;
  });
  protected readonly fechaMinima = this.manana();
  protected fecha = this.fechaMinima;
  protected seleccion = 0;

  ngOnInit(): void {
    this.propiedadService.listar().subscribe((data) => {
      this.disponibles.set(data.filter((p) => p.activo && p.stock === 1));
      const id = Number(this.route.snapshot.queryParamMap.get('propiedad'));
      const elegida = this.disponibles().find((p) => p.id === id);
      if (elegida) this.paradas.set([{ propiedad: elegida, hora: '10:00' }]);
    });
  }

  // Propiedades que todavía no están en la visita
  protected restantes(): Propiedad[] {
    const elegidas = this.paradas().map((p) => p.propiedad.id);
    return this.disponibles().filter((p) => !elegidas.includes(p.id));
  }

  agregar(): void {
    const propiedad = this.disponibles().find((p) => p.id === Number(this.seleccion));
    if (!propiedad || this.paradas().length >= this.maximo) return;
    const ultimaHora = this.paradas().at(-1)?.hora;
    const siguiente = ultimaHora ? this.horas[Math.min(this.horas.indexOf(ultimaHora) + 2, this.horas.length - 1)] : '10:00';
    this.paradas.update((lista) => [...lista, { propiedad, hora: siguiente }]);
    this.seleccion = 0;
  }

  quitar(id: number): void {
    this.paradas.update((lista) => lista.filter((p) => p.propiedad.id !== id));
  }

  confirmar(): void {
    this.enviando.set(true);
    this.error.set(null);
    this.visitaService
      .crear({
        fecha: this.fecha,
        detalles: this.paradas().map((p) => ({ idPropiedad: p.propiedad.id, hora: p.hora })),
      })
      .subscribe({
        next: () => this.router.navigate(['/mis-visitas']),
        error: (err: HttpErrorResponse) => {
          // El backend explica qué regla no se cumplió (horario, fecha, disponibilidad...)
          this.error.set(err.error?.message ?? 'No se pudo agendar la visita.');
          this.enviando.set(false);
        },
      });
  }

  private manana(): string {
    const fecha = new Date();
    fecha.setDate(fecha.getDate() + 1);
    return `${fecha.getFullYear()}-${String(fecha.getMonth() + 1).padStart(2, '0')}-${String(fecha.getDate()).padStart(2, '0')}`;
  }
}
