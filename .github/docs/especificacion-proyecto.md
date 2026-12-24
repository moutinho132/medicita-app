# Especificación del Proyecto: MediCita

## 1. Visión y Alcance de la Práctica
Aplicación de gestión de citas médicas diseñada como práctica guiada con GitHub Copilot, pruebas unitarias y flujo de Pull Requests hacia `develop`.

### Organización del repositorio
- **Backend (`backend/`):** Monolito modular con Arquitectura Hexagonal (Ports & Adapters).
- **Frontend (`frontend/`):** Proyecto único en Angular.

### Reglas de negocio principales (MVP)
1. Un doctor no puede tener dos citas activas (`PROGRAMADA`) en la misma fecha y hora.
2. No se permiten citas en fechas u horas pasadas.
3. Solo se puede cancelar una cita si su estado actual es `PROGRAMADA`.

### Catálogos de pacientes y doctores
- El backend permite registrar, listar, consultar, actualizar y eliminar pacientes y doctores.
- Ambos registros tienen nombre completo y correo obligatorio, único dentro de su catálogo sin distinguir mayúsculas. Los doctores también requieren especialidad.
- Las altas requieren `Idempotency-Key` por catálogo: los reintentos equivalentes devuelven el alta original y reutilizar la clave con otros datos devuelve `409`.
- Los catálogos no cambian los contratos ni las validaciones de la API de citas.

---

## 2. Stack Tecnológico — Backend (Monolito)
- **Lenguaje:** Java 25.
- **Framework:** Spring Boot (Web REST y validación).
- **Gestión de dependencias y build:** Apache Maven (`pom.xml`).
- **Mapeo de objetos:** MapStruct (entre DTOs/records de API y modelos/entidades de dominio o persistencia).
- **Formato de intercambio:** JSON (serialización y deserialización estándar con Jackson).
- **Manejo de errores HTTP:** Respuestas de error consistentes y centralizadas (ej. `@ControllerAdvice` / `@RestControllerAdvice` con `ProblemDetail` o DTO de error `record`), mapeando errores de validación, conflictos de horario o estados inválidos a códigos HTTP adecuados (`400`, `404`, `409`, etc.).
- **Persistencia:** Base de datos relacional embebida **H2** (opcional/configurable vía perfiles de Spring, por ejemplo `h2` en memoria o archivo, desacoplada mediante puertos de salida).
- **Estilo de código y diseño:**
  - Uso preferente de `record` para DTOs, comandos, consultas o objetos de valor inmutables cuando aplique.
  - Inyección de dependencias por constructor.
  - Pruebas unitarias enfocadas en reglas de negocio y casos de uso sin depender de levantar todo el contexto HTTP innecesariamente.

---

## 3. Arquitectura Hexagonal en el Backend (`backend/`)
La lógica de negocio debe permanecer aislada de Spring Web, JSON y H2:

- **`domain` (Núcleo / Dominio):**
  - Entidades, objetos de valor (`record` cuando corresponda), reglas de negocio y excepciones de dominio.
  - Sin dependencias de frameworks (ni anotaciones de Spring, Jackson o MapStruct).
- **`application` (Casos de Uso / Puertos):**
  - Puertos de entrada (interfaces/casos de uso como agendar o cancelar cita).
  - Puertos de salida (interfaces de repositorio de citas, doctores, pacientes o reloj/tiempo).
  - Orquestación de las reglas de negocio.
- **`infrastructure` (Adaptadores):**
  - **Adaptador de entrada (REST):** Controladores HTTP, DTOs de entrada/salida (`record`), mappers de MapStruct y manejo global de errores HTTP.
  - **Adaptador de salida (Persistencia):** Implementación de repositorio con H2 / JPA o almacenamiento ligero configurable.

---

## 4. Stack Tecnológico — Frontend (`frontend/`)
- **Framework:** Angular (proyecto único).
- **Responsabilidades:**
  - Formulario para agendar citas.
  - Listado/tabla de citas con acción para cancelar.
  - Consumo de la API REST JSON del backend.
  - Visualización clara de errores de validación o reglas de negocio devueltos por el backend.
  - Pruebas unitarias de componentes y servicios.

---

## 5. Flujo de Trabajo con Copilot y GitHub
- Trabajar siempre en ramas derivadas de `develop` y abrir Pull Requests hacia `develop`.
- Respetar las *skills* en `.github/skills/` (`unit-testing` y `git-workflow`).
- Todo cambio de lógica de negocio debe venir acompañado de pruebas unitarias ejecutadas y aprobadas.