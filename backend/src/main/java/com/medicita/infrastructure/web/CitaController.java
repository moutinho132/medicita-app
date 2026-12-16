package com.medicita.infrastructure.web;

import com.medicita.application.port.in.AgendarCita;
import com.medicita.application.port.in.BuscarCita;
import com.medicita.application.port.in.CancelarCita;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/citas")
public class CitaController {
    private final AgendarCita agendar;
    private final BuscarCita buscar;
    private final CancelarCita cancelar;
    private final CitaMapper mapper;

    public CitaController(AgendarCita agendar, BuscarCita buscar, CancelarCita cancelar, CitaMapper mapper) {
        this.agendar = agendar;
        this.buscar = buscar;
        this.cancelar = cancelar;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<CitaResponse> agendar(@Valid @RequestBody AgendarCitaRequest request) {
        CitaResponse response = mapper.toResponse(agendar.agendar(mapper.toComando(request)));
        return ResponseEntity.created(URI.create("/api/citas/" + response.id())).body(response);
    }

    @GetMapping("/{id}")
    public CitaResponse buscar(@PathVariable UUID id) {
        return mapper.toResponse(buscar.buscar(id));
    }

    @PatchMapping("/{id}/cancelacion")
    public CitaResponse cancelar(@PathVariable UUID id) {
        return mapper.toResponse(cancelar.cancelar(id));
    }
}