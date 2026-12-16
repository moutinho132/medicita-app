export type EstadoCita = 'PROGRAMADA' | 'CANCELADA';

export interface Cita {
  id: string;
  doctorId: string;
  pacienteId: string;
  fechaHora: string;
  estado: EstadoCita;
}

export interface AgendarCita {
  doctorId: string;
  pacienteId: string;
  fechaHora: string;
}