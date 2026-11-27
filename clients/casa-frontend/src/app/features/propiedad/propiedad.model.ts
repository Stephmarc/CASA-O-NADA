import { TipoPropiedad } from './tipoPropiedad.model';

export interface Propiedad {
  id: number;
  nombre: string;
  descripcion: string;
  precio: number;
  activo: boolean;
  stock: number;
  direccion: string;
  ciudad: string;
  areaM2: number;
  dormitorios: number;
  idVendedor?: string | null;
  tipoPropiedad: TipoPropiedad;
}

// Lo que se envía al crear o editar (el backend asigna el id y el vendedor)
export interface PropiedadRequest {
  nombre: string;
  descripcion: string;
  precio: number;
  activo: boolean;
  stock: number;
  direccion: string;
  ciudad: string;
  areaM2: number;
  dormitorios: number;
  tipoPropiedadId: number;
}
