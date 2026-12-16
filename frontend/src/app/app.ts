import { Component, OnInit, ViewChild, computed, inject, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { catchError, forkJoin, map, of } from 'rxjs';
import { AgendarCita, Cita } from './core/cita.model';
import { CitasApiService, mensajeError } from './core/citas-api.service';
import { CitaFormComponent } from './features/citas/cita-form.component';
import { CitaListComponent } from './features/citas/cita-list.component';

const STORAGE_KEY = 'medicita.citas.ids';

@Component({
  selector: 'app-root',
  imports: [ReactiveFormsModule, CitaFormComponent, CitaListComponent],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App implements OnInit {
  private readonly api = inject(CitasApiService);
  @ViewChild(CitaFormComponent) private citaForm?: CitaFormComponent;

  readonly citas = signal<Cita[]>([]);
  readonly ids = signal<string[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly searching = signal(false);
  readonly cancelling = signal<string[]>([]);
  readonly formError = signal('');
  readonly listError = signal('');
  readonly success = signal('');
  readonly idControl = new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.pattern(/\S/)] });
  readonly programadas = computed(() => this.citas().filter(cita => cita.estado === 'PROGRAMADA').length);

  ngOnInit(): void {
    try {
      const saved: unknown = JSON.parse(localStorage.getItem(STORAGE_KEY) ?? '[]');
      if (Array.isArray(saved)) this.ids.set([...new Set(saved.filter((id): id is string => typeof id === 'string'))]);
    } catch {
      this.listError.set('No se pudieron leer las citas guardadas en este navegador.');
    }
    this.refresh();
  }

  agendar(request: AgendarCita): void {
    if (this.saving() || this.loading()) return;
    this.saving.set(true);
    this.formError.set('');
    this.success.set('');
    this.api.agendar(request).subscribe({
      next: cita => {
        this.remember(cita);
        this.citaForm?.reset();
        this.success.set('Cita agendada correctamente.');
        this.saving.set(false);
      },
      error: error => {
        this.formError.set(mensajeError(error));
        this.saving.set(false);
      },
    });
  }

  buscar(): void {
    if (this.idControl.invalid || this.searching() || this.loading()) {
      this.idControl.markAsTouched();
      return;
    }
    this.searching.set(true);
    this.listError.set('');
    this.success.set('');
    this.api.buscar(this.idControl.value.trim()).subscribe({
      next: cita => {
        this.remember(cita);
        this.idControl.reset();
        this.success.set('Cita añadida a la lista.');
        this.searching.set(false);
      },
      error: error => {
        this.listError.set(mensajeError(error));
        this.searching.set(false);
      },
    });
  }

  cancelar(id: string): void {
    if (this.cancelling().includes(id)) return;
    this.cancelling.update(ids => [...ids, id]);
    this.listError.set('');
    this.success.set('');
    this.api.cancelar(id).subscribe({
      next: cita => {
        this.remember(cita);
        this.success.set('Cita cancelada.');
        this.cancelling.update(ids => ids.filter(item => item !== id));
      },
      error: error => {
        this.listError.set(mensajeError(error));
        this.cancelling.update(ids => ids.filter(item => item !== id));
      },
    });
  }

  refresh(): void {
    if (this.loading() || this.saving() || this.searching() || this.cancelling().length) return;
    const ids = this.ids();
    if (!ids.length) return;
    this.loading.set(true);
    this.listError.set('');
    forkJoin(ids.map(id => this.api.buscar(id).pipe(
      map(cita => ({ id, cita, error: null as unknown })),
      catchError((error: unknown) => of({ id, cita: null, error })),
    ))).subscribe(results => {
      const missing = results.filter(result => result.error instanceof HttpErrorResponse && result.error.status === 404).map(result => result.id);
      this.ids.update(current => current.filter(id => !missing.includes(id)));
      this.persist();
      this.citas.set(results.flatMap(result => result.cita ? [result.cita] : []));
      const failure = results.find(result => result.error && !(result.error instanceof HttpErrorResponse && result.error.status === 404));
      if (failure) this.listError.set(mensajeError(failure.error));
      else if (missing.length) this.listError.set('Algunas citas guardadas ya no existen en el servidor.');
      this.loading.set(false);
    });
  }

  private remember(cita: Cita): void {
    this.citas.update(current => [cita, ...current.filter(item => item.id !== cita.id)]);
    this.ids.update(current => [cita.id, ...current.filter(id => id !== cita.id)]);
    this.persist();
  }

  private persist(): void {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(this.ids()));
    } catch {
      this.listError.set('No se pudieron guardar los identificadores en este navegador.');
    }
  }
}
