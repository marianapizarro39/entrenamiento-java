# HU-10: Listado paginado y filtrado

| | |
|---|---|
| Estado | ✅ Fusionada en `main` |
| Pull request | #36 |
| Rama | `feature/HU-10-listado-paginado-filtrado` |

Esta carpeta documenta la historia de listar personas con filtros y paginación. Los filtros y la paginación se resuelven en la base de datos, no en memoria. El tope del parámetro `size` se vuelve a tocar en la HU-16.

- [historia.md](historia.md): la historia y sus criterios de aceptación.
- [refinamiento.md](refinamiento.md): lo que necesito antes, las dudas y las decisiones.

## Qué piezas se tocaron

| Pieza | Qué se hizo |
|---|---|
| Repositorio | `PersonaRepository` también extiende `JpaSpecificationExecutor<Persona>` y los filtros viven en `PersonaSpecifications`. Se quitó `findAllByOrderByApellidoAsc`, porque el orden ahora lo manda el `Pageable`. |
| Excepciones | `FiltroInvalidoException` para filtros inválidos (edad negativa, edad mínima mayor que la máxima, `sort` no permitido), que responde 400. |
| DTO | `PersonaFiltro` con los filtros y `PaginaResponse` para la respuesta paginada (`content`, `totalElements`, `totalPages`, `number`, `size`). |
| Servicio | `listar` arma la `Specification` con los filtros que vengan, valida el `sort`, limita `size` a 100 y consulta con `Pageable`. Lleva `@Transactional(readOnly = true)` y un log INFO con la página y el tamaño, sin datos personales. |
| Controlador | `GET /api/personas` recibe los filtros y el `Pageable`, y devuelve 200 con la página. |
| `GlobalExceptionHandler` | Traduce la excepción nueva a un 400 con el mismo formato de las otras historias, y el handler de tipo inválido ahora indica el nombre del parámetro. |
| Migraciones | Ninguna, porque el esquema no cambia. Los índices se revisan cuando haya datos suficientes. |
| Tests | `PersonaServiceTest`: se reemplazaron los dos tests viejos de `listar` por los de esta historia. |

## Evidencia

Las capturas van en la descripción del PR (pendiente):
- Petición sin filtros (200 con los metadatos de paginación).
- Petición con filtros combinados (nombre parcial con otra capitalización y rango de edad).
- Página vacía.
- Petición con `size` por encima del máximo.
- Peticiones inválidas (400): edad negativa, rango invertido, `sort` no permitido y `edadMinima=abc`.
- Log de la terminal con el SQL generado (`WHERE`, `ORDER BY`, `LIMIT` y `OFFSET`).
- Resultado de los tests y el build en un clon limpio.
