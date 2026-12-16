package com.medicita.infrastructure.persistence;

import com.medicita.application.port.out.CitaRepository;
import com.medicita.domain.Cita;
import com.medicita.domain.ConflictoCitaException;
import com.medicita.domain.EstadoCita;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("!h2")
public class InMemoryCitaRepository implements CitaRepository {
    private final Map<UUID, Cita> citas = new HashMap<>();

    @Override
    public synchronized void guardarNueva(Cita cita) {
        boolean ocupado = citas.values().stream().anyMatch(actual -> actual.estado() == EstadoCita.PROGRAMADA
                && actual.doctorId().equals(cita.doctorId()) && actual.fechaHora().equals(cita.fechaHora()));
        if (ocupado) {
            throw new ConflictoCitaException("El doctor ya tiene una cita programada a esa hora");
        }
        citas.put(cita.id(), cita);
    }

    @Override
    public synchronized Optional<Cita> buscarPorId(UUID id) {
        return Optional.ofNullable(citas.get(id));
    }

    @Override
    public synchronized boolean cancelarSiProgramada(Cita cita) {
        Cita actual = citas.get(cita.id());
        if (actual == null || actual.estado() != EstadoCita.PROGRAMADA) {
            return false;
        }
        citas.put(cita.id(), cita);
        return true;
    }
}