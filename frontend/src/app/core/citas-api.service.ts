import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { AgendarCita, Cita } from './cita.model';

@Injectable({ providedIn: 'root' })
export class CitasApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api/citas';

  agendar(cita: AgendarCita): Observable<Cita> {
    return this.http.post<Cita>(this.baseUrl, cita);
  }

  buscar(id: string): Observable<Cita> {
    return this.http.get<Cita>(`${this.baseUrl}/${encodeURIComponent(id)}`);
  }

  cancelar(id: string): Observable<Cita> {
    return this.http.patch<Cita>(`${this.baseUrl}/${encodeURIComponent(id)}/cancelacion`, {});
  }
}

export function mensajeError(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) return 'No se pudo conectar con el servidor. Inténtalo de nuevo.';
    const message = error.error?.message;
    if (typeof message === 'string' && message.trim()) return message;
    if (error.status === 401) return 'El servidor rechazó la solicitud (401). Comprueba la conexión con la API de MediCita.';
  }
  return 'No se pudo completar la solicitud. Inténtalo de nuevo.';
}