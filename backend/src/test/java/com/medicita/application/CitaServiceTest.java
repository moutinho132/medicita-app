package com.medicita.application;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.medicita.application.port.in.AgendarCita.Comando;
import com.medicita.application.port.out.CitaRepository;
import com.medicita.domain.Cita;
import com.medicita.domain.CitaNoEncontradaException;
import com.medicita.domain.ConflictoCitaException;
import com.medicita.domain.EstadoCita;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CitaServiceTest {
    private final CitaRepository repository = mock(CitaRepository.class);
    private final Clock clock = Clock.fixed(Instant.parse("2026-01-01T10:00:00Z"), ZoneOffset.UTC);
    private final CitaService service = new CitaService(repository, clock);
    private final LocalDateTime ahora = LocalDateTime.now(clock);
    private Cita cita;

    @BeforeEach
    void setUp() {
        cita = new Cita(UUID.randomUUID(), "doctor", "paciente", ahora.plusHours(1), EstadoCita.PROGRAMADA);
    }

    @Test
    void agendaUnaCita() {
        Cita resultado = service.agendar(new Comando("doctor", "paciente", ahora.plusHours(1)));
        assertEquals(EstadoCita.PROGRAMADA, resultado.estado());
        verify(repository).guardarNueva(resultado);
    }

    @Test
    void permiteLaHoraActual() {
        assertEquals(ahora, service.agendar(new Comando("doctor", "paciente", ahora)).fechaHora());
    }

    @Test
    void rechazaUnaFechaPasada() {
        assertThrows(IllegalArgumentException.class,
                () -> service.agendar(new Comando("doctor", "paciente", ahora.minusNanos(1))));
        verifyNoInteractions(repository);
    }

    @Test
    void rechazaDatosVacios() {
        assertThrows(IllegalArgumentException.class, () -> service.agendar(null));
        assertThrows(IllegalArgumentException.class, () -> service.agendar(new Comando("doctor", "paciente", null)));
        assertThrows(IllegalArgumentException.class, () -> service.agendar(new Comando(" ", "paciente", ahora)));
        assertThrows(IllegalArgumentException.class, () -> service.agendar(new Comando("doctor", "", ahora)));
        verifyNoInteractions(repository);
    }

    @Test
    void propagaElConflictoDeHorario() {
        doThrow(new ConflictoCitaException("Horario ocupado")).when(repository).guardarNueva(any());
        assertThrows(ConflictoCitaException.class,
                () -> service.agendar(new Comando("doctor", "paciente", ahora.plusHours(1))));
    }

    @Test
    void cancelaUnaCitaProgramada() {
        when(repository.buscarPorId(cita.id())).thenReturn(Optional.of(cita));
        when(repository.cancelarSiProgramada(any())).thenReturn(true);
        Cita resultado = service.cancelar(cita.id());
        assertEquals(EstadoCita.CANCELADA, resultado.estado());
        verify(repository).cancelarSiProgramada(resultado);
    }

    @Test
    void rechazaCancelarUnaCitaYaCancelada() {
        when(repository.buscarPorId(cita.id())).thenReturn(Optional.of(cita.cancelar()));
        assertThrows(ConflictoCitaException.class, () -> service.cancelar(cita.id()));
        verify(repository, never()).cancelarSiProgramada(any());
    }

    @Test
    void rechazaCancelacionConcurrente() {
        when(repository.buscarPorId(cita.id())).thenReturn(Optional.of(cita));
        when(repository.cancelarSiProgramada(any())).thenReturn(false);
        assertThrows(ConflictoCitaException.class, () -> service.cancelar(cita.id()));
    }

    @Test
    void rechazaUnaCitaInexistenteONull() {
        assertThrows(CitaNoEncontradaException.class, () -> service.cancelar(cita.id()));
        assertThrows(IllegalArgumentException.class, () -> service.cancelar(null));
    }
}