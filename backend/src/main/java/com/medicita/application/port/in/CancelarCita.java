package com.medicita.application.port.in;

import com.medicita.domain.Cita;
import java.util.UUID;

public interface CancelarCita {
    Cita cancelar(UUID id);
}