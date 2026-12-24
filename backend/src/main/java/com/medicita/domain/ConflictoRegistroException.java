package com.medicita.domain;

public class ConflictoRegistroException extends RuntimeException {
    private ConflictoRegistroException(String mensaje) {
        super(mensaje);
    }

    public static ConflictoRegistroException correoOcupado() {
        return new ConflictoRegistroException("El correo ya esta registrado en este catalogo");
    }

    public static ConflictoRegistroException claveReutilizada() {
        return new ConflictoRegistroException("La Idempotency-Key ya se uso con otros datos");
    }
}
