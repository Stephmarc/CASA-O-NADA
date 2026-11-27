import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AuthService } from '../auth/auth-service';
import { PropiedadService } from '../../features/propiedad/propiedad-service';
import { TipoPropiedadService } from '../../features/propiedad/tipoPropiedad-service';
import { Propiedad } from '../../features/propiedad/propiedad.model';
import { TipoPropiedad } from '../../features/propiedad/tipoPropiedad.model';
import { FotoPropiedad } from '../../features/propiedad/foto-propiedad';

// Página principal: buscador, filtros, listado de propiedades y ciudades
@Component({
  selector: 'app-inicio',
  imports: [FormsModule, RouterLink, FotoPropiedad],
  templateUrl: './inicio.html',
  styleUrl: './inicio.css',
})
export class Inicio implements OnInit {
  protected readonly auth = inject(AuthService);
  private readonly propiedadService = inject(PropiedadService);
  private readonly tipoPropiedadService = inject(TipoPropiedadService);
  private readonly route = inject(ActivatedRoute);

  protected readonly propiedades = signal<Propiedad[]>([]);
  protected readonly tipos = signal<TipoPropiedad[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal<string | null>(null);

  // Filtros (se enlazan con ngModel)
  protected busqueda = '';
  protected ciudad = '';
  protected tipo = '';
  protected precioMax = 0;
  protected dormitoriosMin = 0;
  protected orden = '';

  // Ciudades con su cantidad de propiedades, de la que más tiene a la que menos
  protected readonly ciudades = computed(() => {
    const conteo = new Map<string, Propiedad[]>();
    for (const p of this.propiedades()) {
      conteo.set(p.ciudad, [...(conteo.get(p.ciudad) ?? []), p]);
    }
    return [...conteo.entries()]
      .map(([nombre, lista]) => ({ nombre, cantidad: lista.length, foto: this.fotoDe(lista[0]) }))
      .sort((a, b) => b.cantidad - a.cantidad);
  });

  ngOnInit(): void {
    // Los enlaces del pie y de las ciudades llegan como ?tipo=Casa o ?ciudad=Lima
    this.route.queryParamMap.subscribe((params) => {
      this.tipo = params.get('tipo') ?? '';
      this.ciudad = params.get('ciudad') ?? '';
    });

    this.propiedadService.listar().subscribe({
      next: (data) => {
        this.propiedades.set(data.filter((p) => p.activo));
        this.cargando.set(false);
      },
      error: () => {
        this.error.set('No se pudo cargar el catálogo de propiedades.');
        this.cargando.set(false);
      },
    });
    this.tipoPropiedadService.listar().subscribe((data) => this.tipos.set(data));
  }

  protected filtradas(): Propiedad[] {
    const texto = this.busqueda.toLowerCase();
    const lista = this.propiedades().filter(
      (p) =>
        `${p.nombre} ${p.direccion} ${p.ciudad}`.toLowerCase().includes(texto) &&
        (!this.ciudad || p.ciudad === this.ciudad) &&
        (!this.tipo || p.tipoPropiedad?.nombre === this.tipo) &&
        (!this.precioMax || p.precio <= this.precioMax) &&
        p.dormitorios >= this.dormitoriosMin,
    );
    if (this.orden === 'menor') lista.sort((a, b) => a.precio - b.precio);
    if (this.orden === 'mayor') lista.sort((a, b) => b.precio - a.precio);
    return lista;
  }

  protected limpiarFiltros(): void {
    this.busqueda = '';
    this.ciudad = '';
    this.tipo = '';
    this.precioMax = 0;
    this.dormitoriosMin = 0;
    this.orden = '';
  }

  // Solo el cliente (o quien aún no inicia sesión) ve el botón de reservar
  protected puedeReservar(p: Propiedad): boolean {
    return p.stock === 1 && (!this.auth.autenticado() || this.auth.tieneRol('CLIENTE'));
  }

  private fotoDe(p: Propiedad): string {
    const tipo = (p.tipoPropiedad?.nombre ?? 'casa').toLowerCase();
    return `url('/images/${tipo}-referencia.jpg')`;
  }
}
