# HU-09: Refactorización Clean Code

| | |
|---|---|
| Estado | ✅ Fusionada en `main` |
| Pull request | #35 |
| Rama | `feature/HU-09-refactorizacion-clean-code` |

Esta carpeta documenta la refactorización de la capa de servicio y los controladores aplicando Clean Code, sin cambiar el comportamiento.

## Qué piezas se tocaron

| Pieza | Qué se hizo |
|---|---|
| Servicio | `PersonaServiceImpl`: extraje `normalizarEmail`, `buscarPersonaOLanzarError`, `emailLoTieneOtraPersona` y `limpiarTexto` (Extract Method), un commit por cada uno. El comportamiento no cambió; lo único visible es el texto del `warn` cuando no se encuentra la persona. |
| Controlador | `PersonaController`: cambié `import ...annotation.*` por imports explícitos. |
| Limpieza adicional | Corregí la sangría (commit `3a73163`). |
| Tests | No cambiaron: los 13 tests (12 del servicio y 1 de contexto) pasan sin modificarlos. |
| Repositorio | No cambió. |
| `GlobalExceptionHandler` | No cambió. |
| Migraciones | No hubo migración de Flyway porque el esquema no cambió. |

## Evidencia

Las capturas están en la descripción del PR #35:
- Final de `./gradlew build` en un clon limpio del commit `<546cc7c>`, con `BUILD SUCCESSFUL` y los 13 tests (12 del servicio y 1 de contexto) sin modificarlos.
- Resultado de `git diff main -- GestionPersonasBackend/src/test`, que no muestra nada.
- Log de la terminal de la aplicación con el `warn` "No se encontró la persona con id N", generado con un PUT o un DELETE de un id que no existe.

- [historia.md](historia.md): la historia y sus criterios de aceptación.
- [refinamiento.md](refinamiento.md): los code smells encontrados, el refactoring de cada uno y las decisiones.