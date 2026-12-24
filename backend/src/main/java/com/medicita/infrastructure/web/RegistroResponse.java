package com.medicita.infrastructure.web;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RegistroResponse(UUID id, String nombreCompleto, String correo, String especialidad) { }
