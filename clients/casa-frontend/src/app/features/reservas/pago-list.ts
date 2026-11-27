import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { PagoService } from './pago-service';
import { Pago } from './pago.model';

@Component({
  selector: 'app-pago-list',
  imports: [DatePipe],
  templateUrl: './pago-list.html',
})
export class PagoList implements OnInit {
  protected metodo(valor: string): string {
    const nombres: Record<string, string> = {
      TARJETA: 'Tarjeta',
      YAPE_PLIN: 'Yape o Plin',
      TRANSFERENCIA: 'Transferencia',
      TARJETA_RECHAZADA: 'Tarjeta sin fondos',
    };
    return nombres[valor] ?? valor;
  }

  // El servidor envía la fecha en UTC sin la 'Z'; se agrega para que se muestre en hora de Perú
  protected fechaLocal(fecha: string): string {
    return fecha.endsWith('Z') ? fecha : fecha + 'Z';
  }

  private readonly pagoService = inject(PagoService);
  protected readonly pagos = signal<Pago[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    this.pagoService.listar().subscribe({
      next: (data) => {
        this.pagos.set([...data].sort((a, b) => b.id - a.id));
        this.cargando.set(false);
      },
      error: () => {
        this.error.set('No se pudo cargar la lista de pagos.');
        this.cargando.set(false);
      },
    });
  }
}
