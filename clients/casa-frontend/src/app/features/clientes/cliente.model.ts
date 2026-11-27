export interface Cliente {
  tipoDocumento: 'DNI' | 'RUC';
  documento: string;
  nombre: string;
  correo: string;
  telefono: string;
  direccion: string;
}

// Respuesta del proveedor RENIEC (DNI) o SUNAT (RUC)
export interface DatosDocumento {
  nombres?: string;
  apellidoPaterno?: string;
  apellidoMaterno?: string;
  razonSocial?: string;
}
