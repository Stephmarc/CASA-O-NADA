import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { PropiedadService } from '../propiedad/propiedad-service';
import { Propiedad } from '../propiedad/propiedad.model';
import { FotoPropiedad } from '../propiedad/foto-propiedad';
import { ReservaService } from './reserva-service';
import { PagoService } from './pago-service';
import { Pago, TokenPago } from './pago.model';

type Paso = 'formulario' | 'procesando' | 'aprobado' | 'rechazado';

/**
 * Reservar y pagar, como en una pasarela real:
 * 1. pago-ms valida la tarjeta o el Yape y devuelve un token.
 * 2. Se crea la reserva con ese token (queda PENDIENTE_PAGO).
 * 3. pago-ms cobra por Kafka y la reserva pasa a PAGADA o CANCELADA; esta pantalla espera el resultado.
 */
@Component({
  selector: 'app-reserva-crear',
  imports: [RouterLink, FormsModule, FotoPropiedad],
  templateUrl: './reserva-crear.html',
})
export class ReservaCrear implements OnInit, OnDestroy {
  private readonly propiedadService = inject(PropiedadService);
  private readonly reservaService = inject(ReservaService);
  private readonly pagoService = inject(PagoService);
  private readonly route = inject(ActivatedRoute);

  protected readonly disponibles = signal<Propiedad[]>([]);
  protected readonly elegida = signal<Propiedad | null>(null);
  protected readonly cargando = signal(true);
  protected readonly enviando = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly paso = signal<Paso>('formulario');
  protected readonly reservaId = signal<number | null>(null);
  protected readonly pago = signal<Pago | null>(null);

  // Datos del formulario de pago
  protected metodo: 'TARJETA' | 'YAPE' = 'TARJETA';
  protected tarjeta = { numero: '', titular: '', vencimiento: '', cvv: '' };
  protected yape = { celular: '', codigo: '' };

  private espera?: ReturnType<typeof setTimeout>;

  ngOnInit(): void {
    this.propiedadService.listar().subscribe({
      next: (data) => {
        this.disponibles.set(data.filter((p) => p.activo && p.stock === 1));
        const id = Number(this.route.snapshot.queryParamMap.get('propiedad'));
        this.elegida.set(this.disponibles().find((p) => p.id === id) ?? null);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set('No se pudo cargar el catálogo de propiedades.');
        this.cargando.set(false);
      },
    });
  }

  ngOnDestroy(): void {
    clearTimeout(this.espera);
  }

  elegir(propiedad: Propiedad | null): void {
    this.error.set(null);
    this.elegida.set(propiedad);
  }

  confirmar(): void {
    const propiedad = this.elegida();
    if (!propiedad) return;
    this.enviando.set(true);
    this.error.set(null);

    // Paso 1: validar el medio de pago y obtener el token
    this.tokenizar().subscribe({
      next: (token) => this.reservar(propiedad, token),
      error: (err: HttpErrorResponse) => this.fallo(err.error?.message ?? 'Revisa los datos de pago.'),
    });
  }

  // Después de un rechazo, la propiedad vuelve a estar disponible y se puede pagar con otro medio
  reintentar(): void {
    this.paso.set('formulario');
    this.pago.set(null);
    this.tarjeta = { numero: '', titular: '', vencimiento: '', cvv: '' };
    this.yape = { celular: '', codigo: '' };
  }

  private tokenizar(): Observable<TokenPago> {
    if (this.metodo === 'YAPE') {
      return this.pagoService.tokenizarYape({ celular: this.yape.celular.trim(), codigo: this.yape.codigo.trim() });
    }
    const [mes, anio] = this.tarjeta.vencimiento.split('/').map((parte) => Number(parte));
    return this.pagoService.tokenizarTarjeta({
      numero: this.tarjeta.numero,
      titular: this.tarjeta.titular.trim(),
      mesVencimiento: mes || 0,
      anioVencimiento: anio || 0,
      cvv: this.tarjeta.cvv.trim(),
    });
  }

  // Paso 2: crear la reserva con el token
  private reservar(propiedad: Propiedad, token: TokenPago): void {
    this.reservaService
      .crear({ metodoPago: token.metodo, tokenPago: token.token, detalles: [{ idPropiedad: propiedad.id, cantidad: 1 }] })
      .subscribe({
        next: (reserva) => {
          this.reservaId.set(reserva.id);
          this.paso.set('procesando');
          this.enviando.set(false);
          window.scrollTo(0, 0);
          this.esperarResultado(reserva.id, 0);
        },
        error: (err: HttpErrorResponse) =>
          this.fallo(err.status === 409 ? 'Otro cliente acaba de reservar esta propiedad. Elige otra.' : 'No se pudo crear la reserva.'),
      });
  }

  // Paso 3: el cobro ocurre por Kafka; se consulta la reserva hasta que tenga resultado
  private esperarResultado(id: number, intento: number): void {
    this.reservaService.obtener(id).subscribe((reserva) => {
      if (reserva.estado === 'PAGADA' || reserva.estado === 'CANCELADA') {
        this.pagoService.obtenerPorReserva(id).subscribe((pago) => {
          this.pago.set(pago);
          this.paso.set(reserva.estado === 'PAGADA' ? 'aprobado' : 'rechazado');
        });
      } else if (intento < 20) {
        this.espera = setTimeout(() => this.esperarResultado(id, intento + 1), 1500);
      }
    });
  }

  private fallo(mensaje: string): void {
    this.error.set(mensaje);
    this.enviando.set(false);
  }
}
