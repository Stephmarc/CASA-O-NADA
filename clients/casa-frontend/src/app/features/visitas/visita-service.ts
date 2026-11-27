import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Visita, VisitaAgenda, VisitaRequest } from './visita.model';

@Injectable({ providedIn: 'root' })
export class VisitaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/api/v1/visitas`;

  crear(request: VisitaRequest): Observable<Visita> {
    return this.http.post<Visita>(this.url, request);
  }

  // Siempre son las visitas del cliente que inició sesión (el backend usa el sub del token)
  listar(): Observable<Visita[]> {
    return this.http.get<Visita[]>(this.url);
  }

  cancelar(id: number): Observable<Visita> {
    return this.http.patch<Visita>(`${this.url}/${id}/cancelar`, {});
  }

  agenda(): Observable<VisitaAgenda[]> {
    return this.http.get<VisitaAgenda[]>(`${this.url}/agenda`);
  }
}
