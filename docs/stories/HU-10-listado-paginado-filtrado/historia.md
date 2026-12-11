# HU-10: Listado Paginado y Filtrado

**Puntos:** 3

## Historia de usuario

**COMO** administrador del sistema
**QUIERO** poder buscar personas por diferentes criterios y paginar el resultado
**PARA** encontrar registros específicos sin traer toda la tabla

## Criterios de aceptación

- [x] `GET /api/personas` admite los parámetros de consulta: `?nombre=&apellido=&edadMinima=&edadMaxima=&page=&size=&sort=`
- [x] Búsqueda por nombre y apellido: parcial e insensible a mayúsculas
- [x] Búsqueda por rango de edad
- [x] Todos los filtros son opcionales y combinables
- [x] `size` tiene un máximo de 100 para proteger el servidor: si piden más, se aplica el máximo
- [x] Retorna metadatos: `totalElements`, `totalPages`, `number`, `size`
- [x] Los filtros inválidos (edad negativa, edad mínima mayor que la máxima, `sort` no permitido) responden 400
- [x] Los filtros y la paginación se ejecutan **en la base de datos** (se muestra el SQL con `WHERE`, `ORDER BY`, `LIMIT` y `OFFSET`)
- [x] Tests: sin filtros, con filtro, página vacía, `size` por encima del máximo y filtros inválidos

## Notas de implementación

- Con `Pageable` y `Page<T>` de Spring Data la paginación es casi gratuita. La parte que exige criterio es combinar filtros opcionales.
- Hay tres caminos válidos: un `@Query` con condiciones `(:param IS NULL OR ...)`, una `Specification`, o consultas derivadas separadas. Elegir uno y justificarlo en el PR es el ejercicio real de esta historia.
- El máximo de `size` es una lección de seguridad temprana: un parámetro controlado por el cliente que determina cuánto trabajo hace el servidor es una vulnerabilidad de denegación de servicio. Se conecta con la HU-16.
