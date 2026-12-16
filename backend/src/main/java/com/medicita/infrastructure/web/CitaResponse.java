package com.medicita.infrastructure.web;

import com.medicita.domain.EstadoCita;
import java.time.LocalDateTime;
import java.util.UUID;

public record CitaResponse(UUID id, String doctorId, String pacienteId, LocalDateTime fechaHora, EstadoCita estado) { }