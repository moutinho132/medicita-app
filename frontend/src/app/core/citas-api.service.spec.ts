import { provideHttpClient, HttpErrorResponse } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { CitasApiService, mensajeError } from './citas-api.service';
import { Cita } from './cita.model';

describe('CitasApiService', () => {
  let service: CitasApiService;
  let http: HttpTestingController;
  const cita: Cita = { id: '123', doctorId: 'doctor', pacienteId: 'paciente', fechaHora: '2030-01-01T10:00', estado: 'PROGRAMADA' };

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(CitasApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('agenda una cita enviando el contrato del backend', () => {
    const request = { doctorId: cita.doctorId, pacienteId: cita.pacienteId, fechaHora: cita.fechaHora };
    service.agendar(request).subscribe(result => expect(result).toEqual(cita));
    const pending = http.expectOne('/api/citas');
    expect(pending.request.method).toBe('POST');
    expect(pending.request.body).toEqual(request);
    pending.flush(cita);
  });

  it('consulta y cancela por identificador', () => {
    service.buscar('123').subscribe(result => expect(result).toEqual(cita));
    const get = http.expectOne('/api/citas/123');
    expect(get.request.method).toBe('GET');
    get.flush(cita);
    service.cancelar('123').subscribe(result => expect(result.estado).toBe('CANCELADA'));
    const patch = http.expectOne('/api/citas/123/cancelacion');
    expect(patch.request.method).toBe('PATCH');
    patch.flush({ ...cita, estado: 'CANCELADA' });
  });

  it('muestra el mensaje JSON del servidor y contempla errores de conexión', () => {
    expect(mensajeError(new HttpErrorResponse({ status: 409, error: { message: 'Horario ocupado' } }))).toBe('Horario ocupado');
    expect(mensajeError(new HttpErrorResponse({ status: 0 }))).toContain('conectar');
    expect(mensajeError(new HttpErrorResponse({ status: 401 }))).toContain('401');
    expect(mensajeError(new HttpErrorResponse({ status: 500 }))).toContain('No se pudo');
  });
});