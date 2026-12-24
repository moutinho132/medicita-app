package com.medicita.domain;

import java.util.UUID;

public class RegistroNoEncontradoException extends RuntimeException {
    public RegistroNoEncontradoException(UUID id) {
        super("No se encontro el registro " + id);
    }
}
