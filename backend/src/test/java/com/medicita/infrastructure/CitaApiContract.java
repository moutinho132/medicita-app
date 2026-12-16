package com.medicita.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
abstract class CitaApiContract {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @Test
    void agendaConsultaCancelaYLiberaElHorario() throws Exception {
        String doctor = UUID.randomUUID().toString();
        String body = body(doctor, "paciente", LocalDateTime.now().plusDays(1));
        String response = mvc.perform(post("/api/citas").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.estado").value("PROGRAMADA"))
                .andReturn().getResponse().getContentAsString();
        JsonNode json = mapper.readTree(response);
        String id = json.get("id").asText();
        mvc.perform(get("/api/citas/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.doctorId").value(doctor));
        mvc.perform(post("/api/citas").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.status").value(409));
        mvc.perform(patch("/api/citas/{id}/cancelacion", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADA"));
        mvc.perform(patch("/api/citas/{id}/cancelacion", id)).andExpect(status().isConflict());
        mvc.perform(post("/api/citas").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
    }

    @Test
    void devuelveErroresJsonParaDatosInvalidosYRecursosInexistentes() throws Exception {
        mvc.perform(post("/api/citas").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/citas"));
        mvc.perform(post("/api/citas").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        mvc.perform(post("/api/citas").contentType(MediaType.APPLICATION_JSON)
                        .content(body("doctor", "paciente", LocalDateTime.now().minusDays(1))))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        mvc.perform(get("/api/citas/{id}", "invalido"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        mvc.perform(patch("/api/citas/{id}/cancelacion", UUID.randomUUID()))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
        mvc.perform(get("/api/ruta-inexistente"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
        mvc.perform(put("/api/citas"))
                .andExpect(status().isMethodNotAllowed()).andExpect(jsonPath("$.status").value(405));
    }

    @Test
    void soloUnaReservaConcurrenteObtieneElHorario() throws Exception {
        String body = body(UUID.randomUUID().toString(), "paciente", LocalDateTime.now().plusDays(1));
        Callable<Integer> reserva = () -> mvc.perform(post("/api/citas").contentType(MediaType.APPLICATION_JSON)
                .content(body)).andReturn().getResponse().getStatus();
        try (var executor = Executors.newFixedThreadPool(2)) {
            var results = executor.invokeAll(java.util.List.of(reserva, reserva));
            var statuses = java.util.List.of(results.get(0).get(), results.get(1).get());
            assertEquals(1, statuses.stream().filter(status -> status == 201).count());
            assertEquals(1, statuses.stream().filter(status -> status == 409).count());
        }
    }

    private String body(String doctor, String paciente, LocalDateTime fechaHora) throws Exception {
        return mapper.writeValueAsString(java.util.Map.of("doctorId", doctor, "pacienteId", paciente,
                "fechaHora", fechaHora.toString()));
    }
}