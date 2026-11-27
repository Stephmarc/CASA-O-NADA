export interface Pago {
  id: number;
  reservaId: number;
  monto: number;
  metodoPago: string;
  estado: string;
  fechaPago: string;
  medio: string | null; // por ejemplo "Visa •••• 1111"
  motivoRechazo: string | null; // por ejemplo "Fondos insuficientes"
}

export interface TarjetaRequest {
  numero: string;
  titular: string;
  mesVencimiento: number;
  anioVencimiento: number;
  cvv: string;
}

export interface YapeRequest {
  celular: string;
  codigo: string;
}

// Lo que devuelve pago-ms al validar el medio de pago
export interface TokenPago {
  token: string;
  metodo: 'TARJETA' | 'YAPE';
  medio: string;
}
