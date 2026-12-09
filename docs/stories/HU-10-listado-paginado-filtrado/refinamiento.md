# Refinamiento HU-10: Listado paginado y filtrado

**Estado:** 🚧 En progreso

## Qué se va a hacer

Que `GET /api/personas` deje de traer toda la tabla y devuelva una página de resultados. Acepta los parámetros opcionales `nombre`, `apellido`, `edadMinima`, `edadMaxima`, `page`, `size` y `sort`, que se pueden combinar. Responde 200 con la lista y los metadatos de paginación, y 400 si algún parámetro no es válido.

## Decisiones

1. **Cómo combinar filtros opcionales.** Comparé tres caminos: un `@Query` con `(:param IS NULL OR ...)`, una `Specification` y consultas derivadas separadas. Me quedo con `Specification` porque cada filtro es una pieza independiente que solo se agrega si el parámetro viene, y agregar un filtro nuevo no obliga a escribir más métodos. El `@Query` con condiciones nulas se vuelve difícil de leer y, según la base de datos, puede fallar con parámetros nulos. Las consultas derivadas separadas se multiplican con cada combinación. Esto lo justifico en el PR y lo dejo en decisiones.md.
2. **Búsqueda por texto.** `nombre` y `apellido` buscan coincidencia parcial sin distinguir mayúsculas, con `lower(campo) like %valor%`. Escapo los comodines `%` y `_` que escriba el cliente para que se busquen como texto normal.
3. **Rango de edad.** `edadMinima` y `edadMaxima` son inclusivos y cada uno funciona solo o juntos. Si vienen los dos y la mínima es mayor que la máxima, responde 400.
4. **Paginación.** `page` empieza en 0, `size` por defecto es 20 y el máximo es 100, para que el cliente no pueda pedir una cantidad que sobrecargue el servidor. Si piden más de 100, se recorta a 100 (con `spring.data.web.pageable.max-page-size`). Este recorte lo registro en decisiones.md y se retoma en la HU-16.
5. **Orden.** `sort` solo acepta campos de una lista permitida. Si piden uno que no está, responde 400 en lugar de dejar que explote con un 500. Por defecto ordena por `apellido` y siempre agrego `id` como desempate para que el orden no cambie entre páginas.
6. **Respuesta.** El controller devuelve un DTO propio con `content`, `totalElements`, `totalPages`, `number` y `size`, en lugar de exponer el `Page` de Spring directamente.
7. **Transaccionalidad.** El método listar del service va con `@Transactional(readOnly = true)`.
8. **Log.** Un log INFO con la página y el tamaño pedidos. No se registran los valores de nombre ni apellido, porque son datos personales.
9. **Errores.** Los 400 usan el mismo formato (`status`, `mensaje` y `errores`) que ya devuelve el `GlobalExceptionHandler`.

## Fuera de alcance

- Búsqueda por otros campos distintos de los listados
- Búsqueda de texto completo o por coincidencia aproximada
- Autenticación o roles del administrador
- Cambiar el borrado a lógico (HU-17)

## Riesgos

- Un `size` muy grande podría hacer que el servidor cargue demasiados registros. Se controla con el máximo de 100.
- Un `LIKE` con comodín al inicio no aprovecha los índices normales. Con el volumen actual no es problema, pero lo dejo anotado como límite conocido.
- Si el orden no es único, una persona puede aparecer repetida o saltarse entre páginas. Se evita con el desempate por `id`.
- Un `sort` con un campo que no existe provoca un error interno. Se evita con la lista permitida.

## Plan de tareas

1. Crear la rama desde `main`
2. Hacer que `PersonaRepository` extienda `JpaSpecificationExecutor<Persona>`
3. Crear las especificaciones de nombre, apellido y rango de edad
4. Crear el DTO de filtros y el de respuesta paginada, con sus validaciones
5. Agregar `listar(filtros, pageable)` en el service con `@Transactional(readOnly = true)` y el log
6. Actualizar el endpoint `GET /api/personas` en el controller
7. Configurar el máximo de `size` y la lista permitida de `sort`
8. Agregar el 400 en el `GlobalExceptionHandler`
9. Tests en `PersonaServiceTest`: sin filtros, con filtro, página vacía, `size` por encima del máximo y rango inválido
10. Pruebas manuales en Insomnia y captura del SQL en el log
11. Actualizar api.md, decisiones.md, pruebas.http, índice general y bitácora
12. Marcar la DoD sobre la rama subida

## Casos de prueba

| Caso | Entrada | Resultado esperado |
|---|---|---|
| Sin filtros | GET /api/personas | 200, primera página con 20 como máximo y metadatos correctos |
| Con filtro | GET /api/personas?nombre=ana | 200, solo personas cuyo nombre contiene "ana", sin importar mayúsculas |
| Filtros combinados | ?nombre=ana&edadMinima=20&edadMaxima=30 | 200, solo las que cumplen todo |
| Página vacía | ?page=999 | 200, `content` vacío y metadatos coherentes |
| `size` por encima del máximo | ?size=500 | 200, se aplica el máximo de 100 |
| Rango inválido | ?edadMinima=40&edadMaxima=20 | 400 con el formato de error de siempre |
| `sort` no permitido | ?sort=campoInexistente | 400 |

## Preguntas abiertas

- ¿La entidad guarda `edad` directamente o una fecha de nacimiento? Si es fecha, el rango de edad se traduce a un rango de fechas.
- ¿Prefiero recortar `size` a 100 o responder 400? Elegí recortar por simple, pero el test de ese caso necesita una prueba de la capa web, no solo del servicio.