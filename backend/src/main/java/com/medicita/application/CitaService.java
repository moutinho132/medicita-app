package com.medicita.application;

import com.medicita.application.port.in.AgendarCita;
import com.medicita.application.port.in.BuscarCita;
import com.medicita.application.port.in.CancelarCita;
import com.medicita.application.port.out.CitaRepository;
import com.medicita.domain.Cita;
import com.medicita.domain.CitaNoEncontradaException;
import com.medicita.domain.ConflictoCitaException;
import com.medicita.domain.EstadoCita;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;

public class CitaService implements AgendarCita, BuscarCita, CancelarCita {
    private final CitaRepository repository;
    private final Clock clock;

    public CitaService(CitaRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public Cita agendar(Comando comando) {
        if (comando == null || comando.fechaHora() == null) {
            throw new IllegalArgumentException("La fecha y hora son obligatorias");
        }
        if (comando.fechaHora().isBefore(LocalDateTime.now(clock))) {
            throw new IllegalArgumentException("No se pueden agendar citas en el pasado");
        }
        Cita cita = new Cita(UUID.randomUUID(), comando.doctorId(), comando.pacienteId(),
                comando.fechaHora(), EstadoCita.PROGRAMADA);
        repository.guardarNueva(cita);
        return cita;
    }

    @Override
    public Cita buscar(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("El id es obligatorio");
        }
        return repository.buscarPorId(id).orElseThrow(() -> new CitaNoEncontradaException(id));
    }

    @Override
    public Cita cancelar(UUID id) {
        Cita cita = buscar(id);
        Cita cancelada = cita.cancelar();
        if (!repository.cancelarSiProgramada(cancelada)) {
            throw new ConflictoCitaException("Solo se pueden cancelar citas programadas");
        }
        return cancelada;
    }
}