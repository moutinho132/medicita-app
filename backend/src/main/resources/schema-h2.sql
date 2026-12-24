CREATE TABLE IF NOT EXISTS citas (
    id UUID PRIMARY KEY,
    doctor_id VARCHAR(255) NOT NULL,
    paciente_id VARCHAR(255) NOT NULL,
    fecha_hora TIMESTAMP(9) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    activa BOOLEAN,
    CONSTRAINT uq_cita_activa UNIQUE (doctor_id, fecha_hora, activa),
    CONSTRAINT ck_cita_estado CHECK ((estado = 'PROGRAMADA' AND activa = TRUE) OR (estado = 'CANCELADA' AND activa IS NULL))
);

CREATE TABLE IF NOT EXISTS registros (
    id UUID PRIMARY KEY,
    tipo VARCHAR(10) NOT NULL,
    nombre_completo VARCHAR(255) NOT NULL,
    correo VARCHAR(254) NOT NULL,
    especialidad VARCHAR(255),
    CONSTRAINT uq_registro_correo UNIQUE (tipo, correo)
);

CREATE TABLE IF NOT EXISTS altas_registro (
    tipo VARCHAR(10) NOT NULL,
    clave VARCHAR(255) NOT NULL,
    id UUID NOT NULL,
    nombre_completo VARCHAR(255) NOT NULL,
    correo VARCHAR(254) NOT NULL,
    especialidad VARCHAR(255),
    PRIMARY KEY (tipo, clave)
);