package com.medicita.infrastructure.persistence;

import com.medicita.application.port.out.CitaRepository;
import com.medicita.domain.Cita;
import com.medicita.domain.ConflictoCitaException;
import com.medicita.domain.EstadoCita;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@Profile("h2")
public class H2CitaRepository implements CitaRepository {
    private final JdbcTemplate jdbc;

    public H2CitaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void guardarNueva(Cita cita) {
        try {
            jdbc.update("INSERT INTO citas (id, doctor_id, paciente_id, fecha_hora, estado, activa) VALUES (?, ?, ?, ?, ?, ?)",
                    cita.id(), cita.doctorId(), cita.pacienteId(), cita.fechaHora(), cita.estado().name(), true);
        } catch (DuplicateKeyException exception) {
            throw new ConflictoCitaException("El doctor ya tiene una cita programada a esa hora");
        }
    }

    @Override
    public Optional<Cita> buscarPorId(UUID id) {
        return jdbc.query("SELECT id, doctor_id, paciente_id, fecha_hora, estado FROM citas WHERE id = ?",
                (result, row) -> new Cita(result.getObject("id", UUID.class), result.getString("doctor_id"),
                        result.getString("paciente_id"), result.getObject("fecha_hora", LocalDateTime.class),
                        EstadoCita.valueOf(result.getString("estado"))), id).stream().findFirst();
    }

    @Override
    public boolean cancelarSiProgramada(Cita cita) {
        return jdbc.update("UPDATE citas SET estado = ?, activa = NULL WHERE id = ? AND estado = ?",
                EstadoCita.CANCELADA.name(), cita.id(), EstadoCita.PROGRAMADA.name()) == 1;
    }
}