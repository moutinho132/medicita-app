package com.medicita.application.port.out;

import com.medicita.domain.Cita;
import java.util.Optional;
import java.util.UUID;

public interface CitaRepository {
    void guardarNueva(Cita cita);
    Optional<Cita> buscarPorId(UUID id);
    boolean cancelarSiProgramada(Cita cita);
}