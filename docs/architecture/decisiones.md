# 🧭 Decisiones del proyecto

Aquí dejo las decisiones generales que he tomado en el proyecto de gestión de personas y por qué. Las voy a ir actualizando a medida que avance. Las decisiones propias de cada historia están en `docs/stories/`.

## 1. Stack tecnológico

**Decisión:** Java 21, Spring Boot y Gradle. Desde la HU-04 también uso PostgreSQL, Spring Data JPA y Flyway.

**Por qué:** Java 21 es una versión LTS, o sea que tiene soporte a largo plazo, y es la que pide el plan de entrenamiento como mínima. Spring Boot me ahorra mucha configuración y es lo que se usa en el equipo. Empecé el proyecto con Maven, pero mi mentor me pidió migrarlo a Gradle, así que lo cambié. El plan dice que Maven es lo recomendado pero Gradle también es válido.

## 2. Arquitectura en capas

**Decisión:** organicé el código en capas: `controller`, `service`, `repository`, `domain` y `dto`.

**Por qué:** cada capa tiene una sola responsabilidad y así no se mezcla todo en una misma clase. El controller solo recibe la petición y le pasa el trabajo al servicio, el servicio tiene la lógica de negocio y el repositorio es el único que sabe cómo se guardan los datos.

| Capa | Paquete | Qué hace |
|------|---------|----------|
| Presentación | `controller` | Recibe las peticiones HTTP y devuelve la respuesta |
| Negocio | `service` y `service.impl` | Lógica de negocio |
| Datos | `repository` | Guarda y consulta los datos |
| Dominio | `domain` | Clases del negocio, como `Persona` |
| Contrato de la API | `dto` | Objetos que entran y salen por la API |

**Regla que sigo:** las dependencias van hacia abajo (controller → service → repository) y nunca hacia arriba. Si un repositorio necesitara saber algo del controller, sería señal de que algo está en el lugar equivocado.

**Alternativa que no usé:** meter todo en pocas clases. Es más rápido al principio, pero después es muy difícil de cambiar y de probar.

## 3. Interfaces para el servicio y el repositorio

**Decisión:** `PersonaService` y `PersonaRepository` son interfaces, y la lógica va en una clase aparte (`PersonaServiceImpl`).

**Por qué:** así cada capa depende de un contrato y no de una clase concreta. Si más adelante cambia cómo se guardan los datos, no tengo que tocar el servicio ni el controller. Además, el plan dice que las interfaces son la base para entender la arquitectura hexagonal del Mes 5.

**Cómo quedó en la HU-04:** en la HU-03 las dejé vacías y ahora tienen solo los métodos que pide esta historia. `PersonaRepository` extiende `JpaRepository` y agrega `existsByEmail`.

## 4. Inyección de dependencias por constructor

**Decisión:** todas las dependencias entran por el constructor, con campos `final`. No uso `@Autowired` en los campos.

**Por qué:**
- Se ve claro qué necesita cada clase para funcionar.
- Puedo usar `final`, así la dependencia no cambia después de crear el objeto.
- Puedo crear la clase en un test sin levantar Spring.

## 5. Records para los DTOs

**Decisión:** las respuestas de la API son `record` (por ejemplo `HealthResponse` y `BienvenidaResponse`) y no `Map`. Los DTOs de personas siguen la misma regla.

**Por qué:** un `Map` no tiene un contrato claro. Si escribo mal el nombre de una llave, compila igual y el error solo aparece cuando alguien prueba el endpoint. Con un `record` los campos están definidos, un error de escritura no compila y el orden del JSON es el mismo en que declaro los campos. Además son inmutables y se escriben en pocas líneas.

## 6. `Persona` es una clase y no un record

**Decisión:** `Persona` es una clase normal.

**Por qué:** JPA necesita una clase que pueda modificar para usarla como entidad. En la HU-03 la dejé como clase pensando en esto, y en la HU-04 ya la convertí en entidad. Los DTOs sí son records porque solo transportan datos.

## 7. Un controller por responsabilidad

**Decisión:** `HealthController` (¿está viva la API?) y `BienvenidaController` (el saludo) están separados, y `PersonaController` se encarga solo de las personas.

**Por qué:** uno es operativo y el otro es funcional. Separarlos hace que cada clase tenga un solo motivo para cambiar. Antes los tenía juntos en `InicioController`, pero ese nombre no describía ninguno de los dos.

## 8. Nombres de paquetes y de clases

**Decisión:** los paquetes van en minúsculas y sin guiones bajos (`co.ceiba.gestionpersonas`). Las clases van en PascalCase y los métodos en camelCase.

**Por qué:** es lo que dice la Google Java Style Guide. Spring Initializr había generado el paquete con guiones bajos, y preferí corregirlo temprano porque cada archivo nuevo hace el cambio más costoso.

## 9. Forma de trabajar

**Decisión:** una rama por historia (`feature/HU-XX-descripcion`), commits descriptivos y Pull Request con la plantilla del equipo.

**Por qué:** así cada historia se revisa por separado y queda escrito por qué se hizo cada cosa. Antes de pedir revisión marco la Definition of Done ítem por ítem en el PR.

## 10. Cómo pruebo la API

**Decisión:** uso un archivo `pruebas.http` dentro de `GestionPersonasBackend/`, con la variable `@baseUrl`. También se puede probar con Postman o curl.

**Por qué:** queda guardado en el repositorio y cualquiera puede probar los mismos endpoints. Con la variable no repito la URL en cada petición.

## 11. Base de datos con PostgreSQL y Spring Data JPA

**Decisión:** guardo las personas en PostgreSQL y accedo a los datos con Spring Data JPA.

**Por qué:** es la base de datos que usa el proyecto y JPA me evita escribir las consultas básicas a mano. El repositorio solo declara lo que necesita (como `existsByEmail`) y Spring hace el resto.

## 12. Esquema con migraciones de Flyway

**Decisión:** la tabla se crea con una migración de Flyway versionada (`V1`) y dejé `ddl-auto` en `validate`, no en `update`.

**Por qué:** así el esquema queda escrito en el repositorio y no depende de lo que Hibernate decida crear. Si algún día la entidad no coincide con la tabla, la aplicación avisa al arrancar en vez de cambiar la base de datos sin que me dé cuenta.

## 13. Email único en el servicio y en la base de datos

**Decisión:** reviso que el email no exista con `existsByEmail` en el servicio y además la tabla tiene una restricción `UNIQUE`.

**Por qué:** el servicio permite devolver un mensaje claro (409), pero si dos peticiones con el mismo email llegan al mismo tiempo, las dos podrían pasar esa revisión. La restricción de la base de datos cubre ese caso.

## 14. Validación de los datos de entrada

**Decisión:** valido los datos que llegan por el DTO: nombre y apellido no vacíos, email con formato válido y fecha de nacimiento que no sea futura.

**Por qué:** así los datos incorrectos se rechazan antes de llegar al servicio y la lógica de negocio solo se ocupa de lo que depende de la base de datos, como el email repetido.

## 15. Manejo de errores en un solo lugar

**Decisión:** un manejador global de excepciones (`@RestControllerAdvice`) que responde `400` cuando falla una validación y `409` cuando el email ya existe.

**Por qué:** si cada controller manejara sus errores, el formato de las respuestas sería distinto en cada uno. Con el manejador global todos los errores salen igual y el controller no se llena de `try/catch`.

## 16. Configuración sin secretos

**Decisión:** la conexión a PostgreSQL se define en `application.yml` con variables de entorno.

**Por qué:** el usuario y la contraseña no deben quedar en GitHub. Cada persona define los suyos en su computador.

## 17. Tests del servicio

**Decisión:** hice tests unitarios del servicio: el camino feliz y los casos de error.

**Por qué:** el servicio es donde está la lógica, y al inyectar por constructor puedo probarlo sin levantar Spring ni la base de datos.

## 18. Archivo .env.example sin contraseña

**Decisión:** el `.env.example` que se sube al repositorio lleva `tu_contraseña` y no una contraseña de prueba, aunque la que usaba era de un usuario que solo existe en mi computador. El `.env` con mis datos reales está en el `.gitignore`.

**Por qué:** la DoD Nivel 2 pide que no haya credenciales ni secretos en el código versionado. Prefiero no dejar ninguna contraseña en el repositorio para no depender de que alguien juzgue si es real o no. Quien clone el proyecto crea su propio `.env` copiando el ejemplo y poniendo sus datos. **Lo que pasó:** el commit `0fcf998` sí subió una contraseña de prueba. Aunque la quité del archivo, sigue en el historial de Git y cualquiera que clone el repositorio puede verla con `git log -p`. Por eso cambié la contraseña de ese usuario en mi PostgreSQL. Borrar del archivo no borra del historial, así que lo que se hace en estos casos es rotar la contraseña y dejarlo registrado.

## 19. Ordenar por apellido en la base de datos

**Decisión:** el listado sale ordenado por apellido desde una consulta del repositorio (`findAllByOrderByApellidoAsc`), así que el orden lo hace la base de datos con un `ORDER BY` y no Java. Para comprobarlo activé `show-sql` y miré el SQL que genera Hibernate en la consola.

**Por qué:** la base de datos ya sabe ordenar, entonces no veo para qué traer todo y ordenarlo yo con un `sort()`. Sin `show-sql` no podía estar segura de dónde se hacía el orden, porque el resultado se ve igual en los dos casos.

**Cómo activarlo:** `show-sql` ya no está en el `application.yml` porque es una herramienta para depurar y en un servidor real imprimiría cada consulta en los logs. Cuando quiera volver a ver el SQL, lo enciendo solo al arrancar:

```
./gradlew bootRun --args='--spring.jpa.show-sql=true'
```

## 20. Optional y no null al buscar por id

**Decisión:** `findById` del repositorio devuelve `Optional<Persona>` y el servicio usa `orElseThrow` para lanzar `PersonaNoEncontradaException`. El `GlobalExceptionHandler` la convierte en un 404, y un id que no es un número (por ejemplo `/api/personas/abc`) lo convierte en un 400.

**Por qué:** con `null` la firma del método no avisa que puede no haber resultado, y el compilador tampoco. Entonces quien lo llama puede olvidarse de comprobarlo y el error aparece más adelante como un `NullPointerException`. Con `Optional<Persona>` el tipo lo dice y obliga a decidir qué hacer si no hay valor. Tampoco llamo `.get()` sin verificar.

## 21. `save()` explícito al actualizar

**Decisión:** en `actualizar` llamo a `personaRepository.save(persona)` aunque el método sea `@Transactional`.

**Por qué:** dentro de una transacción, Hibernate guarda los cambios de una entidad gestionada al cerrarla, sin necesidad de `save()` (dirty checking). Funciona, pero el guardado pasa por detrás y si alguien le quita el `@Transactional` al método, deja de guardar sin que salga ningún error. Con `save()` se ve en el código qué se guarda y no depende de la anotación. Dejé un comentario en el método explicando esto.

## 22. El email único al actualizar ignora a la misma persona

**Decisión:** al actualizar uso `existsByEmailAndIdNot` y no `existsByEmail`, y normalizo el email igual que al crear (sin espacios en los extremos y en minúsculas).

**Por qué:** con `existsByEmail`, una persona que reenvía su mismo email recibiría un 409, porque su propio registro ya lo tiene. Eso rompería la idempotencia del PUT (dos peticiones iguales tienen que dejar el mismo estado). Con `existsByEmailAndIdNot` solo hay conflicto cuando el email es de otra persona. La restricción `UNIQUE` de la base de datos sigue cubriendo el caso de dos peticiones al mismo tiempo (decisión 13).

## 23. Eliminación física (hard delete) y verificar que exista

**Decisión:** `eliminar` borra la persona de la base de datos con `delete` y no tiene marca de "eliminada". Antes de borrar busco la persona con `findById` y, si no existe, lanzo `PersonaNoEncontradaException` (404).

**Por qué:** la HU-08 pide borrado físico. Es una decisión provisional: la HU-17 la cambia por un requisito nuevo del negocio. Busqué primero la persona porque `deleteById` en las versiones nuevas de Spring Data no avisa si el id no existe, y así no podría devolver el 404. Es el mismo patrón de buscar y actualizar.

**Log:** al eliminar dejo un `INFO` solo con el id. No guardo el nombre ni el correo para no dejar datos personales en los logs.

## 24. Refactorizar sin cambiar el comportamiento

**Decisión:** en la HU-09 limpié `PersonaServiceImpl` y `PersonaController` con refactorings pequeños (Extract Method) y sin modificar ningún test. Saqué `normalizarEmail`, `buscarPersonaOLanzarError`, `emailLoTieneOtraPersona` y `limpiarTexto`, y cambié el import con `*` del controller por imports explícitos.

**Por qué:** si un test se tiene que cambiar, ya no es una refactorización sino un cambio de comportamiento. Por eso los 12 tests del servicio (13 con el del contexto) tenían que seguir pasando tal cual, sin tocarlos, y así comprobé que el comportamiento no cambió. El comentario "Solo hay conflicto si el email lo tiene OTRA persona" lo reemplacé por el nombre del método, y el comentario del dirty checking lo dejé porque explica por qué llamo a `save()`, no qué hace el código.

**Lo que no cambié:** `buscarPorId` sigue con su propio `findById` y `orElseThrow`, sin usar `buscarPersonaOLanzarError`. Ese método solo lee y no escribe log, y si lo usaba iba a agregar un log que antes no existía. Lo único que cambió fue el texto del log cuando no existe la persona: ahora es el mismo para actualizar y eliminar.

## 25. Specification para los filtros opcionales

**Decisión:** en la HU-10 combino los filtros con `Specification`. Para eso `PersonaRepository` también extiende `JpaSpecificationExecutor<Persona>`, y cada filtro es una pieza pequeña en `PersonaSpecifications`.

**Por qué:** vi tres caminos: consultas derivadas, un `@Query` con `(:param IS NULL OR ...)` o `Specification`. Con consultas derivadas habría que hacer un método por cada combinación, y con 4 filtros opcionales son demasiados. El `@Query` funciona, pero queda largo y difícil de leer con el `lower` y el `like`. Con `Specification` el servicio solo suma las piezas de los filtros que llegan con valor, y si aparece otro filtro se agrega una pieza más sin tocar las demás. El detalle está en `docs/stories/`.

## 26. La edad se filtra con la fecha de nacimiento

**Decisión:** `Persona` no guarda la edad sino `fechaNacimiento`, así que `edadMinima` y `edadMaxima` las convierto en una fecha límite y filtro con eso en la base de datos.

**Por qué:** si calculara la edad en Java tendría que traer todas las personas a memoria, que es justo lo que la historia quiere evitar. Tampoco quise guardar la edad como columna, porque habría que mantenerla actualizada cada cumpleaños. Con la fecha el filtro va en el `WHERE`.

## 27. Tope para el tamaño de página

**Decisión:** `size` tiene un máximo de 100. Si el cliente pide más, el servicio lo baja a 100 sin devolver error. Por defecto son 10 registros por página, ordenados por apellido.

**Por qué:** el cliente controla el `size`, y de eso depende cuánto trabajo hace el servidor. Sin tope, alguien podría pedir una página enorme y tumbar el servicio (denegación de servicio). Esto se vuelve a revisar en la HU-16.

## 28. Filtros y orden inválidos responden 400

**Decisión:** creé `FiltroInvalidoException`, que el `GlobalExceptionHandler` convierte en un 400 con el mismo formato de las otras historias. Se lanza cuando la edad es negativa, cuando la edad mínima es mayor que la máxima y cuando el campo de `sort` no está en la lista permitida (`id`, `nombre`, `apellido`, `email`, `fechaNacimiento`). Además el handler de tipo inválido ahora dice el nombre del parámetro, para que sirva también con `?edadMinima=abc`.

**Por qué:** con un `sort` que no existe Spring lanza un error que sale como 500, y un 500 le dice al cliente que el fallo es del servidor cuando es suyo. Primero intenté capturar `PropertyReferenceException` en el handler, pero esa clase no se resolvía con mi versión de Spring Boot. Validar el campo contra una lista permitida en el servicio es más claro y funciona en cualquier versión.

## 29. El orden pasa de una consulta fija al Pageable

**Decisión:** en la HU-10 quité `findAllByOrderByApellidoAsc` del repositorio. Ahora el orden lo manda el `Pageable` (el parámetro `sort` de la petición) y, si no viene, el listado sigue ordenado por apellido. Al final del orden siempre agrego `id` como desempate con `Sort.and`, también cuando el cliente manda su propio `sort`; si ya pidió `sort=id`, no lo repito. Así corrijo lo que decidí en la 19.

**Por qué:** la decisión 19 resolvía el orden con una consulta fija, que sirve cuando siempre se ordena por apellido. Con filtros y paginación, el cliente puede pedir otro orden, y una consulta fija no lo permite. Lo que se mantiene de la 19 es la idea de fondo: el orden lo hace la base de datos con un `ORDER BY` y no Java, y lo verifico con `show-sql` como antes. El desempate por `id` es porque, si dos personas tienen el mismo apellido y quedan en el límite entre dos páginas, la base de datos no garantiza en qué orden las devuelve: una podría salir repetida en las dos páginas y la otra no salir en ninguna.

**Lo que cambió en los tests:** los dos tests viejos de `listar` (con datos y sin datos), que usaban `findAllByOrderByApellidoAsc`, los reemplacé por los de la HU-10. Agregué un test con `ArgumentCaptor` que comprueba que el `Sort` que llega al repositorio termina en `id`. Es un cambio de comportamiento y no una refactorización, así que no contradice la decisión 24.

## ⏳ Decisiones pendientes

Estas todavía no las he tomado porque no llegan hasta las próximas historias:

- Más tests: tests del controller (@WebMvcTest y MockMvc) en la HU-12: casos de la HU-06, la HU-07 y el 204/404 del DELETE, y el orden por defecto (por apellido) y el tamaño por defecto de 10 del listado. Hoy ningún test los ve, porque están en el `@PageableDefault` del controller y los tests del servicio le pasan un `PageRequest` directamente.

- Índices en la base de datos para las columnas filtradas (nombre, apellido y fecha de nacimiento): la HU-10 no cambia el esquema, así que lo reviso cuando haya datos suficientes para ver la diferencia.

- Comodines `%` y `_` en los filtros de nombre y apellido: hoy se interpretan como comodines de `LIKE` y no se escapan. No lo implementé en la HU-10.

- Logs en `crear` y `buscarPorId`: hoy no tienen log y falta decidir si conviene agregarlo (duda de la HU-09).

- `Persona.java` importa `jakarta.persistence.*` con asterisco: falta cambiarlo por imports explícitos, como hice en el controller (duda de la HU-09).
