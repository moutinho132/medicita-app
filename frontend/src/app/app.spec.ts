import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { App } from './app';
import { CitaFormComponent } from './features/citas/cita-form.component';
import { Cita } from './core/cita.model';

describe('Agenda de citas', () => {
  let fixture: ComponentFixture<App>;
  let app: App;
  let http: HttpTestingController;
  const cita: Cita = { id: 'abc-123', doctorId: 'doctor', pacienteId: 'paciente', fechaHora: '2030-01-01T10:00:00', estado: 'PROGRAMADA' };

  function iniciar(): void {
    fixture = TestBed.createComponent(App);
    app = fixture.componentInstance;
    fixture.detectChanges();
  }

  function formulario(): CitaFormComponent {
    return fixture.debugElement.query(By.directive(CitaFormComponent)).componentInstance as CitaFormComponent;
  }

  beforeEach(async () => {
    localStorage.clear();
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('impide enviar campos vacíos o solo espacios', () => {
    iniciar();
    const form = formulario();
    form.submit();
    expect(form.form.invalid).toBe(true);
    expect(form.form.controls.doctorId.touched).toBe(true);
    form.form.setValue({ doctorId: '  ', pacienteId: 'paciente', fechaHora: '2030-01-01T10:00' });
    form.submit();
    http.expectNone('/api/citas');
  });

  it('agenda y cancela una cita', () => {
    iniciar();
    const form = formulario();
    form.form.setValue({ doctorId: ' doctor ', pacienteId: 'paciente', fechaHora: '2030-01-01T10:00' });
    form.submit();
    const post = http.expectOne('/api/citas');
    expect(post.request.body.doctorId).toBe('doctor');
    post.flush(cita);
    fixture.detectChanges();
    expect(app.citas()).toEqual([cita]);
    expect(JSON.parse(localStorage.getItem('medicita.citas.ids')!)).toEqual([cita.id]);
    expect(form.form.controls.doctorId.value).toBe('');
    app.cancelar(cita.id);
    http.expectOne('/api/citas/abc-123/cancelacion').flush({ ...cita, estado: 'CANCELADA' });
    fixture.detectChanges();
    expect(app.citas()[0].estado).toBe('CANCELADA');
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Cancelada');
  });

  it.each([
    [400, 'No se pueden agendar citas en el pasado'],
    [409, 'El doctor ya tiene una cita programada a esa hora'],
  ])('muestra el error %s del backend al agendar', (status, message) => {
    iniciar();
    formulario().form.setValue({ doctorId: 'doctor', pacienteId: 'paciente', fechaHora: '2030-01-01T10:00' });
    formulario().submit();
    http.expectOne('/api/citas').flush({ message }, { status, statusText: 'Error' });
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain(message);
    expect(app.saving()).toBe(false);
  });

  it('muestra el conflicto al cancelar una cita ya cancelada', () => {
    iniciar();
    app.cancelar(cita.id);
    http.expectOne('/api/citas/abc-123/cancelacion').flush(
      { message: 'Solo se pueden cancelar citas programadas' }, { status: 409, statusText: 'Conflict' },
    );
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Solo se pueden cancelar citas programadas');
  });

  it('recupera las citas conocidas al iniciar y permite buscar por ID', () => {
    localStorage.setItem('medicita.citas.ids', JSON.stringify([cita.id]));
    iniciar();
    http.expectOne('/api/citas/abc-123').flush(cita);
    expect(app.citas()).toEqual([cita]);
    app.idControl.setValue('otro-id');
    app.buscar();
    http.expectOne('/api/citas/otro-id').flush({ ...cita, id: 'otro-id' });
    expect(app.citas().length).toBe(2);
  });

  it('conserva IDs si falla la conexión al actualizar', () => {
    localStorage.setItem('medicita.citas.ids', JSON.stringify([cita.id]));
    iniciar();
    http.expectOne('/api/citas/abc-123').error(new ProgressEvent('error'));
    expect(app.ids()).toEqual([cita.id]);
    expect(app.listError()).toContain('conectar');
  });
});
