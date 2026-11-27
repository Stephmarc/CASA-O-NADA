import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Cliente, DatosDocumento } from './cliente.model';

@Injectable({ providedIn: 'root' })
export class ClienteService {
  private readonly http = inject(HttpClient);
  private readonly api = `${environment.apiBaseUrl}/api/v1`;

  // Siempre es el perfil del usuario que inició sesión (el backend usa el sub del token)
  obtenerMiPerfil(): Observable<Cliente> {
    return this.http.get<Cliente>(`${this.api}/clientes/me`);
  }

  guardarMiPerfil(cliente: Cliente): Observable<Cliente> {
    return this.http.put<Cliente>(`${this.api}/clientes/me`, cliente);
  }

  consultarDocumento(tipo: string, numero: string): Observable<DatosDocumento> {
    return this.http.get<DatosDocumento>(`${this.api}/documentos/${tipo}/${numero}`);
  }
}
