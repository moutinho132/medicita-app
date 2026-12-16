package com.medicita.domain;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public record Cita(UUID id, String doctorId, String pacienteId, LocalDateTime fechaHora, EstadoCita estado) {
    public Cita {
        Objects.requireNonNull(id, "El id es obligatorio");
        if (doctorId == null || doctorId.isBlank() || pacienteId == null || pacienteId.isBlank()) {
            throw new IllegalArgumentException("El doctor y el paciente son obligatorios");
        }
        Objects.requireNonNull(fechaHora, "La fecha y hora son obligatorias");
        Objects.requireNonNull(estado, "El estado es obligatorio");
    }

    public Cita cancelar() {
        if (estado != EstadoCita.PROGRAMADA) {
            throw new ConflictoCitaException("Solo se pueden cancelar citas programadas");
        }
        return new Cita(id, doctorId, pacienteId, fechaHora, EstadoCita.CANCELADA);
    }
}