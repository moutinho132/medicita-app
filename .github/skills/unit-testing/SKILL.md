---
name: unit-testing
description: Genera y ejecuta pruebas unitarias para backend y frontend. Úsala al crear o modificar lógica de negocio o componentes.
---
# Instrucciones para Pruebas Unitarias
1. Identifica la función, caso de uso o componente modificado.
2. Escribe pruebas unitarias cubriendo:
   - Caso exitoso (camino feliz).
   - Datos inválidos o vacíos.
   - Reglas límite del negocio (choque de horario del doctor, fecha pasada, cancelar cita ya cancelada).
3. Ejecuta el comando de tests en la terminal y verifica que todos pasen.
4. Si un test falla por un error en el código productivo, corrige el código real; nunca debilites el test para forzar que pase.