export interface DetalleVisitaRequest {
  idPropiedad: number;
  hora: string; // "10:00"
}

export interface VisitaRequest {
  fecha: string; // "2026-12-01"
  detalles: DetalleVisitaRequest[];
}

export interface DetalleVisita {
  idPropiedad: number;
  nombrePropiedad: string;
  direccion: string;
  hora: string;
}

export interface Visita {
  id: number;
  fecha: string;
  estado: 'PROGRAMADA' | 'CANCELADA';
  fechaRegistro: string;
  detalles: DetalleVisita[];
}

// Una fila de la agenda del vendedor
export interface VisitaAgenda {
  visitaId: number;
  fecha: string;
  hora: string;
  idPropiedad: number;
  nombrePropiedad: string;
  direccion: string;
}
