import { Component, OnInit, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { PropiedadService } from '../propiedad/propiedad-service';
import { Propiedad } from '../propiedad/propiedad.model';
import { FotoPropiedad } from '../propiedad/foto-propiedad';
import { ReservaService } from './reserva-service';
import { ReservaResponse } from './reserva.model';

interface MetodoPago {
  valor: string;
  nombre: string;
  detalle: string;
}

// Reservar una propiedad: se elige (o llega elegida desde el detalle), se escoge el pago y se confirma
@Component({
  selector: 'app-reserva-crear',
  imports: [RouterLink, FormsModule, FotoPropiedad],
  templateUrl: './reserva-crear.html',
})
export class ReservaCrear implements OnInit {
  private readonly propiedadService = inject(PropiedadService);
  private readonly reservaService = inject(ReservaService);
  private readonly route = inject(ActivatedRoute);

  protected readonly disponibles = signal<Propiedad[]>([]);
  protected readonly elegida = signal<Propiedad | null>(null);
  protected readonly cargando = signal(true);
  protected readonly enviando = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly resultado = signal<ReservaResponse | null>(null);

  // El servicio de pago aprueba todos los métodos excepto TARJETA_RECHAZADA (sirve para probar la cancelación)
  protected readonly metodos: MetodoPago[] = [
    { valor: 'TARJETA', nombre: 'Tarjeta de crédito o débito', detalle: 'Visa, Mastercard' },
    { valor: 'YAPE_PLIN', nombre: 'Yape o Plin', detalle: 'Pago desde tu celular' },
    { valor: 'TRANSFERENCIA', nombre: 'Transferencia bancaria', detalle: 'BCP, Interbank, BBVA' },
    { valor: 'TARJETA_RECHAZADA', nombre: 'Tarjeta sin fondos', detalle: 'Prueba de pago rechazado' },
  ];
  protected metodoPago = 'TARJETA';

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

  elegir(propiedad: Propiedad | null): void {
    this.error.set(null);
    this.elegida.set(propiedad);
  }

  confirmar(): void {
    const propiedad = this.elegida();
    if (!propiedad) return;
    this.enviando.set(true);
    this.error.set(null);
    this.reservaService
      .crear({ metodoPago: this.metodoPago, detalles: [{ idPropiedad: propiedad.id, cantidad: 1 }] })
      .subscribe({
        next: (reserva) => {
          this.resultado.set(reserva);
          window.scrollTo(0, 0);
          this.enviando.set(false);
        },
        error: (err: HttpErrorResponse) => {
          this.error.set(
            err.status === 409
              ? 'Otro cliente acaba de reservar esta propiedad. Elige otra.'
              : 'No se pudo crear la reserva. Inténtalo de nuevo.',
          );
          this.enviando.set(false);
        },
      });
  }
}
