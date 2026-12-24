package com.medicita.infrastructure.web;

import jakarta.validation.constraints.Email;

public record RegistroRequest(String nombreCompleto, @Email String correo, String especialidad) { }
