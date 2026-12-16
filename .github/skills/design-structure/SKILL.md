---
name: design-structure
description: Diseña componentes, módulos, carpetas y contratos respetando la arquitectura hexagonal, Java 25 (records, inyección por constructor), MapStruct, manejo de errores HTTP, H2 opcional y Angular, manteniendo un formato consistente. Úsala al diseñar o estructurar nuevas funcionalidades.
---
# Diseño, Estructura y Formato

1. **Alineación con el documento base:** Apóyate en `docs/especificacion-proyecto.md` (y en `project-context`) antes de proponer estructuras o código.
2. **Arquitectura Hexagonal en Backend (`backend/`):**
   - Mantén `domain` libre de anotaciones de frameworks (Spring, Jackson, MapStruct).
   - Define puertos de entrada/salida y casos de uso en `application`.
   - Ubica controladores REST, DTOs/requests/responses (`record`), mappers de **MapStruct**, manejo global de errores HTTP y adaptadores de persistencia (**H2** configurable) en `infrastructure`.
3. **Formato y estilo de código:**
   - Usa `record` para DTOs, comandos, consultas o estructuras de datos inmutables cuando aplique.
   - Usa siempre inyección por constructor (evita inyección por campo).
   - Mantén convenciones de nombres, paquetes y respuestas de error JSON consistentes en todo el proyecto.
4. **Frontend (`frontend/`):**
   - Estructura modular y clara dentro del proyecto único de Angular, separando vistas/formularios/listados, servicios HTTP y manejo de errores provenientes del backend.
5. **Formato de respuesta al proponer diseño:**
   - Muestra primero la **estructura de carpetas/archivos** propuesta.
   - Resume las **responsabilidades y contratos** clave.
   - Entrega el código listo para integrar sin mezclar capas indebidamente.