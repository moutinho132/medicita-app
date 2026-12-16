---
name: git-workflow
description: Prepara commits limpios, revisa cambios con git diff y redacta descripciones de Pull Request para GitHub.
---
# Flujo de Git y GitHub
1. Ejecuta `git status` y revisa `git diff` antes de preparar el commit.
2. Verifica que no existan secretos, archivos temporales ni código comentado innecesario.
3. Redacta mensajes de commit en español siguiendo Conventional Commits (`feat:`, `fix:`, `test:`, `chore:`).
4. Si se solicita descripción de PR, incluye: resumen del cambio, reglas validadas y cómo ejecutar las pruebas localmente.