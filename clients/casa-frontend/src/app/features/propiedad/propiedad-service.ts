import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Propiedad, PropiedadRequest } from './propiedad.model';

@Injectable({ providedIn: 'root' })
export class PropiedadService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/api/v1/propiedades`;

  listar(): Observable<Propiedad[]> {
    return this.http.get<Propiedad[]>(this.url);
  }

  obtener(id: number): Observable<Propiedad> {
    return this.http.get<Propiedad>(`${this.url}/${id}`);
  }

  crear(propiedad: PropiedadRequest): Observable<Propiedad> {
    return this.http.post<Propiedad>(this.url, propiedad);
  }

  actualizar(id: number, propiedad: PropiedadRequest): Observable<Propiedad> {
    return this.http.put<Propiedad>(`${this.url}/${id}`, propiedad);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
