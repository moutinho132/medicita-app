package com.medicita.application.port.in;

import com.medicita.domain.Cita;
import java.time.LocalDateTime;

public interface AgendarCita {
    Cita agendar(Comando comando);

    record Comando(String doctorId, String pacienteId, LocalDateTime fechaHora) { }
}