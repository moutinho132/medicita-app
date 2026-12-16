---
name: project-context
description: Carga y aplica automáticamente el contexto oficial del proyecto MediCita desde docs/especificacion-proyecto.md sin pedir contexto repetido al usuario. Úsala al iniciar cualquier tarea, diseño, implementación o consulta sobre el proyecto.
---
# Contexto Automático del Proyecto MediCita

1. **Fuente de verdad:** Siempre lee y toma como referencia principal `docs/especificacion-proyecto.md` antes de proponer o escribir código. No pidas al usuario que repita el stack, reglas de negocio o arquitectura si ya están documentados allí.
2. **Reglas y stack obligatorios (resumen de referencia):**
   - Dominio de citas médicas con las 3 reglas MVP (no solapamiento de citas activas del doctor, no agendar en el pasado, solo cancelar citas `PROGRAMADA`).
   - **Backend:** Monolito en **Java 25**, **Spring Boot**, **Maven**, **MapStruct**, **JSON**, manejo centralizado de errores HTTP y **H2** opcional/configurable.
   - **Frontend:** Proyecto único en **Angular**.
   - **Arquitectura:** Hexagonal (Ports & Adapters) en el backend, favoreciendo `record` e inyección por constructor.
3. **Si hay ambigüedad o falta algo en `docs/especificacion-proyecto.md`:** Revísalo primero; si el archivo aún no existe o necesita una actualización por una decisión nueva, indícalo claramente y propón cómo reflejarlo allí.