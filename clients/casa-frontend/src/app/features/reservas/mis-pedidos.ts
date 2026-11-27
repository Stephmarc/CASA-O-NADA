import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ReservaService } from './reserva-service';
import { PagoService } from './pago-service';
import { AuthService } from '../../core/auth/auth-service';
import { PedidoConPago } from './pedido.model';

@Component({
  selector: 'app-mis-pedidos',
  imports: [RouterLink, DatePipe],
  templateUrl: './mis-pedidos.html',
})
export class MisPedidos implements OnInit, OnDestroy {
  private readonly reservaService = inject(ReservaService);
  private readonly pagoService = inject(PagoService);
  private readonly auth = inject(AuthService);

  protected readonly pedidos = signal<PedidoConPago[]>([]);
  protected readonly cargando = signal(true);
  private intervalo?: ReturnType<typeof setInterval>;

  ngOnInit(): void {
    this.cargar();
    this.intervalo = setInterval(() => this.refrescarPendientes(), 4000);
  }

  ngOnDestroy(): void {
    clearInterval(this.intervalo);
  }

  private cargar(): void {
    this.reservaService.listar().subscribe((reservas) => {
      const propias = reservas
        .filter((o) => o.idCliente === this.auth.idCliente())
        .sort((a, b) => b.id - a.id);
      this.pedidos.set(propias.map((reserva) => ({ reserva, pago: null })));
      this.cargando.set(false);
      for (const pedido of this.pedidos()) {
        if (pedido.reserva.estado !== 'PENDIENTE_PAGO') {
          this.cargarPago(pedido.reserva.id);
        }
      }
    });
  }

  private refrescarPendientes(): void {
    const pendientes = this.pedidos().filter((p) => p.reserva.estado === 'PENDIENTE_PAGO');
    for (const pendiente of pendientes) {
      this.reservaService.obtener(pendiente.reserva.id).subscribe((actualizada) => {
        this.pedidos.update((lista) =>
          lista.map((p) => (p.reserva.id === actualizada.id ? { ...p, reserva: actualizada } : p)),
        );
        if (actualizada.estado !== 'PENDIENTE_PAGO') {
          this.cargarPago(actualizada.id);
        }
      });
    }
  }

  private cargarPago(reservaId: number): void {
    this.pagoService.obtenerPorReserva(reservaId).subscribe({
      next: (pago) => {
        this.pedidos.update((lista) =>
          lista.map((p) => (p.reserva.id === reservaId ? { ...p, pago } : p)),
        );
      },
      error: () => {
        // 404 esperado (3.6): esta reserva (p. ej. CARRITO, sin stock) nunca tuvo un pago que generar.
      },
    });
  }

  protected etiqueta(estado: string): string {
    switch (estado) {
      case 'PENDIENTE_PAGO':
        return 'Procesando pago…';
      case 'PAGADA':
        return 'Pagado';
      case 'CANCELADA':
        return 'Pago rechazado';
      case 'CARRITO':
        return 'Sin cupo';
      default:
        return estado;
    }
  }

  // El servidor envía la fecha en UTC sin la 'Z'; se agrega para que se muestre en hora de Perú
  protected fechaLocal(fecha: string): string {
    return fecha.endsWith('Z') ? fecha : fecha + 'Z';
  }

  // Color de la etiqueta según el estado
  protected clase(estado: string): string {
    switch (estado) {
      case 'PAGADA':
        return 'verde';
      case 'PENDIENTE_PAGO':
        return 'amarilla';
      default:
        return 'roja';
    }
  }

  protected metodo(valor: string): string {
    const nombres: Record<string, string> = {
      TARJETA: 'Tarjeta',
      YAPE_PLIN: 'Yape o Plin',
      TRANSFERENCIA: 'Transferencia',
      TARJETA_RECHAZADA: 'Tarjeta sin fondos',
    };
    return nombres[valor] ?? valor;
  }
}
