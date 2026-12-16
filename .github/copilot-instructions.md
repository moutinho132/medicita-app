# Proyecto MediCita
App sencilla de gestión de citas médicas dividida en `backend/` y `frontend/`.
- Reglas de negocio principales:
  1. Un doctor no puede tener dos citas activas (PROGRAMADA) a la misma fecha y hora.
  2. No se permiten citas en fechas/horas pasadas.
  3. Solo se puede cancelar una cita en estado PROGRAMADA.
- Mantén las reglas de negocio en la capa de dominio/aplicación, independientes del framework web.