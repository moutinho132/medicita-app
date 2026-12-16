import { Component, EventEmitter, Input, Output, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AgendarCita } from '../../core/cita.model';

@Component({
  selector: 'app-cita-form',
  imports: [ReactiveFormsModule],
  templateUrl: './cita-form.component.html',
})
export class CitaFormComponent {
  private readonly builder = inject(FormBuilder);
  @Input() saving = false;
  @Input() error = '';
  @Output() readonly save = new EventEmitter<AgendarCita>();

  readonly form = this.builder.nonNullable.group({
    doctorId: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(255)]],
    pacienteId: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(255)]],
    fechaHora: ['', Validators.required],
  });

  submit(): void {
    if (this.saving) return;
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.form.getRawValue();
    this.save.emit({ ...value, doctorId: value.doctorId.trim(), pacienteId: value.pacienteId.trim() });
  }

  reset(): void {
    this.form.reset();
  }
}