import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { VisitaService } from './visita-service';
import { VisitaAgenda } from './visita.model';

// Agenda del vendedor: próximas visitas a sus propiedades
@Component({
  selector: 'app-visita-agenda',
  imports: [RouterLink, DatePipe],
  templateUrl: './visita-agenda.html',
})
export class VisitaAgendaPage implements OnInit {
  private readonly visitaService = inject(VisitaService);

  protected readonly agenda = signal<VisitaAgenda[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    this.visitaService.agenda().subscribe({
      next: (data) => {
        this.agenda.set(data);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set('No se pudo cargar tu agenda.');
        this.cargando.set(false);
      },
    });
  }
}
