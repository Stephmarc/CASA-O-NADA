import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pago, TarjetaRequest, TokenPago, YapeRequest } from './pago.model';

@Injectable({ providedIn: 'root' })
export class PagoService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/api/v1/pagos`;

  // Paso 1 del pago: validar el medio y obtener un token (como Culqi o Mercado Pago)
  tokenizarTarjeta(tarjeta: TarjetaRequest): Observable<TokenPago> {
    return this.http.post<TokenPago>(`${this.url}/token/tarjeta`, tarjeta);
  }

  tokenizarYape(yape: YapeRequest): Observable<TokenPago> {
    return this.http.post<TokenPago>(`${this.url}/token/yape`, yape);
  }

  obtenerPorReserva(reservaId: number): Observable<Pago> {
    return this.http.get<Pago>(`${this.url}/por-reserva/${reservaId}`);
  }

  listar(): Observable<Pago[]> {
    return this.http.get<Pago[]>(this.url);
  }
}
