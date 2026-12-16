package com.medicita.application.port.in;

import com.medicita.domain.Cita;
import java.util.UUID;

public interface BuscarCita {
    Cita buscar(UUID id);
}