package com.medicita.application;

import static com.medicita.domain.TipoRegistro.DOCTOR;
import static com.medicita.domain.TipoRegistro.PACIENTE;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.medicita.application.port.out.RegistroRepository;
import com.medicita.domain.ConflictoRegistroException;
import com.medicita.domain.Registro;
import com.medicita.domain.Registro.Datos;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class RegistroServiceTest {
    private final RegistroRepository repository = mock(RegistroRepository.class);
    private final RegistroService service = new RegistroService(repository);
    private final Datos datosPaciente = new Datos("Ana Perez", "ana@example.test", null);

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "con espacios", "carácter"})
    void rechazaClavesInvalidasSinGuardar(String clave) {
        assertThrows(IllegalArgumentException.class, () -> service.crear(PACIENTE, clave, datosPaciente));
        verifyNoInteractions(repository);
    }

    @Test
    void aceptaElLimiteDeLaClaveYRechazaUnaMasLarga() {
        String clave = "a".repeat(255);
        when(repository.guardarAlta(eq(clave), any())).thenAnswer(invocation -> invocation.getArgument(1));

        assertEquals(datosPaciente, service.crear(PACIENTE, clave, datosPaciente).datos());
        assertThrows(IllegalArgumentException.class, () -> service.crear(PACIENTE, clave + "a", datosPaciente));
        verify(repository).guardarAlta(eq(clave), any());
        verifyNoMoreInteractions(repository);
    }

    @Test
    void validaLaEspecialidadAntesDeGuardar() {
        Datos datosDoctor = new Datos("Ana Perez", "ana@example.test", "Pediatria");

        assertThrows(IllegalArgumentException.class, () -> service.crear(DOCTOR, "alta", datosPaciente));
        assertThrows(IllegalArgumentException.class, () -> service.crear(PACIENTE, "alta", datosDoctor));
        verifyNoInteractions(repository);
    }

    @Test
    void reintentaConDatosEquivalentesPeroRechazaUnCambioDeDatos() {
        Registro original = new Registro(UUID.randomUUID(), PACIENTE, datosPaciente);
        when(repository.guardarAlta(eq("alta"), any())).thenReturn(original);

        assertEquals(original, service.crear(PACIENTE, "alta", new Datos(" Ana Perez ", "ANA@example.test", null)));
        assertThrows(ConflictoRegistroException.class,
                () -> service.crear(PACIENTE, "alta", new Datos("Otro nombre", "ana@example.test", null)));
    }
}
