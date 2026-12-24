# Backend MediCita

## Estructura

- `domain`: citas, registros, estados y excepciones de negocio, sin dependencias de frameworks.
- `application/port/in`: casos de uso de citas y catálogos; `application/port/out`: contratos de repositorios.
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

El repositorio garantiza la reserva atomica de un horario: mediante bloqueo en memoria o una restriccion de unicidad en H2. Los catalogos son independientes de las citas: `doctorId` y `pacienteId` en las citas se siguen validando como texto no vacio, sin verificar su existencia.

### Pacientes y doctores

Las rutas base son `/api/pacientes` y `/api/doctores`. Ejemplo de cuerpo para doctores:

```json
{"nombreCompleto":"Ana Perez","correo":"ana@example.com","especialidad":"Pediatria"}
```

Para pacientes, omite `especialidad`. El correo se guarda en minusculas y es unico dentro de cada catalogo. Las respuestas incluyen un `id` UUID.

| Metodo | Ruta | Resultado |
| --- | --- | --- |
| POST | Ruta base | `201`, cuerpo del alta y encabezado `Location`; requiere `Idempotency-Key`. |
| GET | Ruta base | `200`, arreglo de registros del catalogo. |
| GET | Ruta base + `/{id}` | `200` con el registro, o `404`. |
| PUT | Ruta base + `/{id}` | `200` con el registro reemplazado, o `404`. Repetir el mismo cuerpo no cambia el resultado. |
| DELETE | Ruta base + `/{id}` | `204`, incluso si el registro ya no existe. |

La clave admite de 1 a 255 letras o numeros ASCII o los caracteres `._:-`. Un reintento con la misma clave y datos normalizados devuelve el `201`, cuerpo y `Location` originales, incluso si el registro fue actualizado o eliminado. La misma clave con otros datos validos o un correo ocupado en el catalogo producen `409`. Los datos invalidos o la falta de clave producen `400`. Un alta fallida no consume su clave.

No hay caducidad automatica para el resultado del alta: incluye los datos originales aunque se elimine el registro del catalogo. En memoria se pierde al reiniciar el proceso; con H2 en archivo se conserva en la base de datos.