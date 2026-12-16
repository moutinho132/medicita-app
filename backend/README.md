# Backend MediCita

## Estructura

- `domain`: citas, estados y excepciones de negocio, sin dependencias de frameworks.
- `application/port/in`: contratos de agendar, consultar y cancelar; `application/port/out`: repositorio. `CitaService` coordina las reglas.
- `infrastructure/web`: REST, DTOs, MapStruct y errores JSON.
- `infrastructure/persistence` y `infrastructure/config`: adaptadores de almacenamiento y composicion de dependencias.

## Ejecucion

Requiere JDK 25 y Maven. Configura `JAVA_HOME` para que apunte al JDK 25.

```shell
mvn test
mvn spring-boot:run
```

Por defecto se usa almacenamiento en memoria, que se pierde al reiniciar. Para activar H2:

```shell
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

H2 usa por defecto una base en memoria. `MEDICITA_H2_URL`, `MEDICITA_H2_USERNAME` y `MEDICITA_H2_PASSWORD` permiten configurarla; por ejemplo, `jdbc:h2:file:./data/medicita` habilita almacenamiento en archivo. El esquema se crea al iniciar si no existe; no sustituye un sistema de migraciones.

## API

- `POST /api/citas`: recibe `{"doctorId":"doctor-1","pacienteId":"paciente-1","fechaHora":"2027-01-01T10:00:00"}` y devuelve `201` con la cita y su `Location`.
- `GET /api/citas/{id}`: consulta una cita.
- `PATCH /api/citas/{id}/cancelacion`: cancela una cita programada.

La fecha y hora no incluyen zona horaria y se comparan con el reloj y la zona del servidor. Se permite exactamente la hora actual. Las respuestas de error contienen `timestamp`, `status`, `error`, `message` y `path`. Datos invalidos producen `400`, citas inexistentes `404` y conflictos `409`.

El repositorio garantiza la reserva atomica de un horario: mediante bloqueo en memoria o una restriccion de unicidad en H2. La memoria es local a cada proceso. La especificacion no define catalogos de doctores ni pacientes; sus identificadores se validan como texto no vacio, sin verificar su existencia.