package com.medicita.domain;

import java.util.UUID;

public class CitaNoEncontradaException extends RuntimeException {
    public CitaNoEncontradaException(UUID id) {
        super("Cita no encontrada: " + id);
    }
}