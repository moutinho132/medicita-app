package com.medicita.domain;

import java.util.Locale;
import java.util.UUID;

public record Registro(UUID id, TipoRegistro tipo, Datos datos) {
    public Registro {
        if (id == null || tipo == null || datos == null) {
            throw new IllegalArgumentException("El id, el tipo y los datos son obligatorios");
        }
        if (tipo == TipoRegistro.DOCTOR && datos.especialidad() == null) {
            throw new IllegalArgumentException("La especialidad es obligatoria para doctores");
        }
        if (tipo == TipoRegistro.PACIENTE && datos.especialidad() != null) {
            throw new IllegalArgumentException("Los pacientes no tienen especialidad");
        }
    }

    public record Datos(String nombreCompleto, String correo, String especialidad) {
        public Datos {
            nombreCompleto = obligatorio(nombreCompleto, "El nombre completo", 255);
            correo = obligatorio(correo == null ? null : correo.toLowerCase(Locale.ROOT), "El correo", 254);
            if (especialidad != null) {
                especialidad = obligatorio(especialidad, "La especialidad", 255);
            }
        }

        private static String obligatorio(String valor, String campo, int maximo) {
            if (valor == null || valor.isBlank()) {
                throw new IllegalArgumentException(campo + " es obligatorio");
            }
            String normalizado = valor.strip();
            if (normalizado.length() > maximo) {
                throw new IllegalArgumentException(campo + " supera " + maximo + " caracteres");
            }
            return normalizado;
        }
    }
}
