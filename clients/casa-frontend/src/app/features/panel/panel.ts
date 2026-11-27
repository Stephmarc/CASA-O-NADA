import { Component, OnInit, inject, signal } from '@angular/core';
import { AuthService } from '../../core/auth/auth-service';
import { PropiedadService } from '../propiedad/propiedad-service';
import { ReservaService } from '../reservas/reserva-service';
import { PagoService } from '../reservas/pago-service';

interface Cifra {
  titulo: string;
  valor: string | number;
}

interface Barra {
  nombre: string;
  cantidad: number;
  porcentaje: number;
}

// Panel de inicio: cada rol ve un resumen distinto
@Component({
  selector: 'app-panel',
  templateUrl: './panel.html',
})
export class Panel implements OnInit {
  protected readonly auth = inject(AuthService);
  private readonly propiedadService = inject(PropiedadService);
  private readonly reservaService = inject(ReservaService);
  private readonly pagoService = inject(PagoService);

  protected readonly error = signal<string | null>(null);
  protected readonly cifras = signal<Cifra[]>([]);
  protected readonly barras = signal<Barra[]>([]);
  protected readonly columnas = signal<string[]>([]);
  protected readonly filas = signal<(string | number)[][]>([]);
  protected readonly tituloGrafico = signal('');
  protected readonly tituloTabla = signal('');

  protected rol(): string {
    if (this.auth.tieneRol('ADMIN')) return 'Administrador';
    if (this.auth.tieneRol('VENDEDOR')) return 'Vendedor';
    return 'Cliente';
  }

  ngOnInit(): void {
    if (this.auth.tieneRol('ADMIN')) this.cargarAdmin();
    else if (this.auth.tieneRol('VENDEDOR')) this.cargarVendedor();
    else this.cargarCliente();
  }

  private cargarAdmin(): void {
    this.propiedadService.listar().subscribe((todas) => {
      const publicadas = todas.filter((p) => p.activo);
      this.pagoService.listar().subscribe({
        next: (pagos) => {
          const ingresos = pagos
            .filter((p) => p.estado === 'VALIDADO')
            .reduce((suma, p) => suma + Number(p.monto), 0);
          this.cifras.set([
            { titulo: 'Propiedades publicadas', valor: publicadas.length },
            { titulo: 'Disponibles', valor: publicadas.filter((p) => p.stock === 1).length },
            { titulo: 'Pagos registrados', valor: pagos.length },
            { titulo: 'Ingresos por reservas', valor: 'S/ ' + ingresos.toFixed(2) },
          ]);
          this.tituloGrafico.set('Pagos por estado');
          this.barras.set(this.contar(pagos.map((p) => this.estado(p.estado))));
          this.tituloTabla.set('Últimos pagos');
          this.columnas.set(['Pago', 'Reserva', 'Monto', 'Método', 'Estado']);
          this.filas.set(
            [...pagos].sort((a, b) => b.id - a.id).slice(0, 8).map((p) => ['#' + p.id, '#' + p.reservaId, 'S/ ' + p.monto, p.metodoPago, this.estado(p.estado)]),
          );
        },
        error: () => this.error.set('No se pudieron cargar los pagos.'),
      });
    });
  }

  private cargarVendedor(): void {
    this.propiedadService.listar().subscribe({
      next: (todas) => {
        const mias = todas.filter((p) => p.activo && p.idVendedor === this.auth.idCliente());
        this.cifras.set([
          { titulo: 'Mis propiedades', valor: mias.length },
          { titulo: 'Disponibles', valor: mias.filter((p) => p.stock === 1).length },
          { titulo: 'Reservadas', valor: mias.filter((p) => p.stock !== 1).length },
        ]);
        this.tituloGrafico.set('Mis propiedades por ciudad');
        this.barras.set(this.contar(mias.map((p) => p.ciudad)));
        this.tituloTabla.set('Mis propiedades');
        this.columnas.set(['Nombre', 'Ciudad', 'Reserva', 'Estado']);
        this.filas.set(
          mias.map((p) => [p.nombre, p.ciudad, 'S/ ' + p.precio, p.stock === 1 ? 'Disponible' : 'Reservada']),
        );
      },
      error: () => this.error.set('No se pudieron cargar tus propiedades.'),
    });
  }

  private cargarCliente(): void {
    this.reservaService.listar().subscribe({
      next: (reservas) => {
        const pagadas = reservas.filter((r) => r.estado === 'PAGADA');
        const total = pagadas.reduce((suma, r) => suma + Number(r.total), 0);
        this.cifras.set([
          { titulo: 'Mis reservas', valor: reservas.length },
          { titulo: 'Pagadas', valor: pagadas.length },
          { titulo: 'Canceladas', valor: reservas.filter((r) => r.estado === 'CANCELADA').length },
          { titulo: 'Total pagado', valor: 'S/ ' + total.toFixed(2) },
        ]);
        this.tituloGrafico.set('Mis reservas por estado');
        this.barras.set(this.contar(reservas.map((r) => this.estado(r.estado))));
        this.tituloTabla.set('Mis últimas reservas');
        this.columnas.set(['Reserva', 'Propiedad', 'Fecha', 'Total', 'Estado']);
        this.filas.set(
          [...reservas].sort((a, b) => b.id - a.id).slice(0, 8).map((r) => [
            '#' + r.id,
            r.detalles[0]?.nombrePropiedad ?? '—',
            r.fechaCreacion.slice(0, 10),
            r.total ? 'S/ ' + r.total : '—',
            this.estado(r.estado),
          ]),
        );
      },
      error: () => this.error.set('No se pudieron cargar tus reservas.'),
    });
  }

  // Nombre legible de los estados que guarda la base de datos
  private estado(valor: string): string {
    const nombres: Record<string, string> = {
      VALIDADO: 'Aprobado',
      FALLIDO: 'Rechazado',
      PAGADA: 'Pagada',
      PENDIENTE_PAGO: 'En proceso',
      CANCELADA: 'Cancelada',
      CARRITO: 'Sin cupo',
    };
    return nombres[valor] ?? valor;
  }

  // Cuenta cuántas veces aparece cada valor y calcula el ancho de su barra
  private contar(valores: string[]): Barra[] {
    const conteo = new Map<string, number>();
    valores.forEach((v) => conteo.set(v, (conteo.get(v) ?? 0) + 1));
    const mayor = Math.max(1, ...conteo.values());
    return [...conteo].map(([nombre, cantidad]) => ({ nombre, cantidad, porcentaje: (cantidad / mayor) * 100 }));
  }
}
