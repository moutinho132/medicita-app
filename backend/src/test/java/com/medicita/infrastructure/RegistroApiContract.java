package com.medicita.infrastructure;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
abstract class RegistroApiContract {
    private static final String PACIENTES = "/api/pacientes";
    private static final String DOCTORES = "/api/doctores";
    private static final String CLAVE = "Idempotency-Key";

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @ParameterizedTest
    @ValueSource(strings = {PACIENTES, DOCTORES})
    void completaElCrudYRepiteElAltaOriginalSinRecrearElRegistro(String ruta) throws Exception {
        String correo = UUID.randomUUID() + "@example.test";
        String clave = UUID.randomUUID().toString();
        String especialidad = ruta.equals(DOCTORES) ? "Pediatria" : null;
        String alta = body("Ana Perez", correo, especialidad);
        var respuesta = postRegistro(ruta, clave, alta).andExpect(status().isCreated())
                .andExpect(jsonPath("$.correo").value(correo)).andReturn().getResponse();
        String id = mapper.readTree(respuesta.getContentAsString()).get("id").asText();
        String location = ruta + "/" + id;
        assertEquals(location, respuesta.getHeader("Location"));
        if (especialidad == null) {
            assertFalse(mapper.readTree(respuesta.getContentAsString()).has("especialidad"));
        } else {
            assertEquals(especialidad, mapper.readTree(respuesta.getContentAsString()).get("especialidad").asText());
        }

        String otroCatalogo = ruta.equals(DOCTORES) ? PACIENTES : DOCTORES;
        mvc.perform(get(otroCatalogo + "/" + id)).andExpect(status().isNotFound());
        mvc.perform(get(ruta)).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == '%s')].nombreCompleto", id).value(contains("Ana Perez")));
        String actualizado = body("Ana Maria Perez", correo, especialidad);
        for (int intento = 0; intento < 2; intento++) {
            mvc.perform(put(location).contentType(MediaType.APPLICATION_JSON).content(actualizado))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.nombreCompleto").value("Ana Maria Perez"));
        }
        mvc.perform(get(location)).andExpect(status().isOk()).andExpect(jsonPath("$.nombreCompleto").value("Ana Maria Perez"));
        for (int intento = 0; intento < 2; intento++) {
            mvc.perform(delete(location)).andExpect(status().isNoContent());
        }
        var reintento = postRegistro(ruta, clave, alta).andExpect(status().isCreated())
                .andExpect(header().string("Location", location)).andReturn().getResponse();
        assertEquals(respuesta.getContentAsString(), reintento.getContentAsString());
        mvc.perform(get(location)).andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
        mvc.perform(put(location).contentType(MediaType.APPLICATION_JSON).content(actualizado))
                .andExpect(status().isNotFound());
    }

    @Test
    void rechazaDatosInvalidosYLaFaltaDeClave() throws Exception {
        String alta = body("Ana Perez", "ana@example.test", null);
        mvc.perform(post(PACIENTES).contentType(MediaType.APPLICATION_JSON).content(alta))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        postRegistro(PACIENTES, "clave", body("Ana Perez", "correo-invalido", null))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").exists());
        postRegistro(PACIENTES, "clave", body(" ", "ana@example.test", null)).andExpect(status().isBadRequest());
        postRegistro(DOCTORES, "clave", alta).andExpect(status().isBadRequest());
        postRegistro(PACIENTES, "clave", body("Ana Perez", "ana@example.test", "Pediatria"))
                .andExpect(status().isBadRequest());
        mvc.perform(get(DOCTORES + "/invalido")).andExpect(status().isBadRequest());
    }

    @Test
    void separaCatalogosYNoConsumeLaClaveDeUnAltaFallidaPorCorreoDuplicado() throws Exception {
        String clave = UUID.randomUUID().toString();
        String otraClave = UUID.randomUUID().toString();
        String correo = UUID.randomUUID() + "@example.test";
        String alta = body("Ana Perez", correo, null);
        postRegistro(PACIENTES, clave, alta).andExpect(status().isCreated());
        postRegistro(PACIENTES, clave, body("Otro nombre", correo, null))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.message").value("La Idempotency-Key ya se uso con otros datos"));
        postRegistro(DOCTORES, clave, body("Ana Perez", correo, "Pediatria")).andExpect(status().isCreated());
        postRegistro(PACIENTES, otraClave, body("Otro nombre", correo.toUpperCase(Locale.ROOT), null))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.status").value(409));

        String segundaAlta = body("Otro nombre", UUID.randomUUID() + "@example.test", null);
        var segunda = postRegistro(PACIENTES, otraClave, segundaAlta)
                .andExpect(status().isCreated()).andReturn().getResponse();
        String location = segunda.getHeader("Location");
        mvc.perform(put(location).contentType(MediaType.APPLICATION_JSON).content(alta))
                .andExpect(status().isConflict());
        mvc.perform(get(location)).andExpect(status().isOk()).andExpect(jsonPath("$.nombreCompleto").value("Otro nombre"));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void noDuplicaAltasConcurrentes(boolean mismaClave) throws Exception {
        String clave = UUID.randomUUID().toString();
        String correo = UUID.randomUUID() + "@example.test";
        String alta = body("Ana Perez", correo, "Pediatria");
        var barrera = new CyclicBarrier(2);
        Callable<MockHttpServletResponse> primera = () -> {
            barrera.await(5, TimeUnit.SECONDS);
            return postRegistro(DOCTORES, clave, alta).andReturn().getResponse();
        };
        Callable<MockHttpServletResponse> segunda = () -> {
            barrera.await(5, TimeUnit.SECONDS);
            String claveSegunda = mismaClave ? clave : UUID.randomUUID().toString();
            return postRegistro(DOCTORES, claveSegunda, alta).andReturn().getResponse();
        };
        try (var executor = Executors.newFixedThreadPool(2)) {
            var resultados = executor.invokeAll(List.of(primera, segunda));
            var primero = resultados.get(0).get();
            var segundo = resultados.get(1).get();
            if (mismaClave) {
                assertEquals(201, primero.getStatus());
                assertEquals(primero.getStatus(), segundo.getStatus());
                assertEquals(primero.getHeader("Location"), segundo.getHeader("Location"));
                assertEquals(primero.getContentAsString(), segundo.getContentAsString());
            } else {
                assertEquals(List.of(201, 409), List.of(primero.getStatus(), segundo.getStatus()).stream().sorted().toList());
            }
        }
        mvc.perform(get(DOCTORES)).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.correo == '%s')]", correo).value(hasSize(1)));
    }

    private ResultActions postRegistro(String ruta, String clave, String cuerpo) throws Exception {
        return mvc.perform(post(ruta).header(CLAVE, clave).contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    private String body(String nombre, String correo, String especialidad) throws Exception {
        return mapper.writeValueAsString(especialidad == null ? Map.of("nombreCompleto", nombre, "correo", correo)
                : Map.of("nombreCompleto", nombre, "correo", correo, "especialidad", especialidad));
    }
}
