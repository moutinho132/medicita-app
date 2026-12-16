import { DatePipe } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Cita } from '../../core/cita.model';

@Component({
  selector: 'app-cita-list',
  imports: [DatePipe],
  templateUrl: './cita-list.component.html',
})
export class CitaListComponent {
  @Input() citas: Cita[] = [];
  @Input() loading = false;
  @Input() cancelling: string[] = [];
  @Output() readonly cancel = new EventEmitter<string>();
}