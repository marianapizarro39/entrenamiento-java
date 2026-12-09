# HU-10: Listado paginado y filtrado

| | |
|---|---|
| Estado | 🚧 En progreso |
| Pull request | -|
| Rama | `feature/HU-10-listado-paginado-filtrado` |

Esta carpeta documenta la historia de listar personas con filtros y paginación. Los filtros y la paginación se resuelven en la base de datos, no en memoria. El tope del parámetro `size` se vuelve a tocar en la HU-16.

- [historia.md](historia.md): la historia y sus criterios de aceptación.
- [refinamiento.md](refinamiento.md): lo que necesito antes, las dudas y las decisiones.

## Qué piezas se van a tocar

| Pieza | Qué se hace |
|---|---|
| Repositorio | `PersonaRepository` también extiende `JpaSpecificationExecutor<Persona>`, para poder combinar filtros opcionales. |
| Excepciones | Una excepción nueva para filtros inválidos (por ejemplo edad mínima mayor que la máxima) que responde 400. |
| DTO | Un DTO con los filtros y otro para la respuesta paginada (`content`, `totalElements`, `totalPages`, `number`, `size`). |
| Servicio | `listar` arma la `Specification` con los filtros que vengan y consulta con `Pageable`. Lleva `@Transactional(readOnly = true)` y un log INFO con la página y el tamaño, sin datos personales. |
| Controlador | `GET /api/personas` recibe los filtros y el `Pageable`, y devuelve 200 con la página. |
| `GlobalExceptionHandler` | Agrego la traducción de la excepción nueva a un 400 con el mismo formato de las otras historias. |
| Migraciones | Por ahora ninguna, porque el esquema no cambia. Reviso si hace falta un índice. |
| Test del servicio | Sin filtros, con filtro, página vacía, `size` por encima del máximo y rango de edad inválido. |

## Evidencia

Las capturas van en la descripción del PR (pendiente):
- Petición sin filtros (200 con los metadatos de paginación).
- Petición con filtros combinados (nombre parcial con otra capitalización y rango de edad).
- Página vacía.
- Petición con `size` por encima del máximo.
- Log de la terminal con el SQL generado (`WHERE`, `ORDER BY`, `LIMIT` y `OFFSET`).
- Resultado de los tests y el build.