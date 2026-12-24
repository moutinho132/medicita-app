package com.medicita.infrastructure.web;

import com.medicita.application.port.in.GestionarRegistros;
import com.medicita.domain.TipoRegistro;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/{catalogo:pacientes|doctores}")
public class RegistroController {
    private final GestionarRegistros registros;
    private final RegistroMapper mapper;

    public RegistroController(GestionarRegistros registros, RegistroMapper mapper) {
        this.registros = registros;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<RegistroResponse> crear(
            @PathVariable String catalogo, @RequestHeader(name = "Idempotency-Key", required = false) String clave,
            @Valid @RequestBody RegistroRequest request) {
        RegistroResponse response = mapper.toResponse(registros.crear(tipo(catalogo), clave, mapper.toDatos(request)));
        return ResponseEntity.created(URI.create("/api/" + catalogo + "/" + response.id())).body(response);
    }

    @GetMapping
    public List<RegistroResponse> listar(@PathVariable String catalogo) {
        return registros.listar(tipo(catalogo)).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public RegistroResponse buscar(@PathVariable String catalogo, @PathVariable UUID id) {
        return mapper.toResponse(registros.buscar(tipo(catalogo), id));
    }

    @PutMapping("/{id}")
    public RegistroResponse actualizar(@PathVariable String catalogo, @PathVariable UUID id,
                                       @Valid @RequestBody RegistroRequest request) {
        return mapper.toResponse(registros.actualizar(tipo(catalogo), id, mapper.toDatos(request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable String catalogo, @PathVariable UUID id) {
        registros.eliminar(tipo(catalogo), id);
        return ResponseEntity.noContent().build();
    }

    private static TipoRegistro tipo(String catalogo) {
        return switch (catalogo) {
            case "pacientes" -> TipoRegistro.PACIENTE;
            case "doctores" -> TipoRegistro.DOCTOR;
            default -> throw new IllegalArgumentException("Catalogo invalido");
        };
    }
}
