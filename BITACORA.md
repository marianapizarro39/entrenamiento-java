# 📔💗 Bitácora

## 📅 Semana 0 (22 septiembre - 25 septiembre)
- **Aprendí:** los conceptos base de Scrum leyendo el libro "Scrum: el arte de hacer el doble de trabajo en la mitad del tiempo", y cómo está organizado el plan de entrenamiento y la metodología de trabajo.
- **No entendí todavía:** hasta el momento todo está muy claro.
- **Busqué por mi cuenta:** videos sobre metodología; revisé la guía detallada y los planes de entrenamiento completos.
- **Hecho:** creé mi cuenta de GitHub con la cuenta de Ceiba y el repositorio del proyecto.

## 📅 Semana 1 (28 septiembre - 2 octubre)
- **Aprendí:** a diagnosticar el error de `psql` en PowerShell: revisar la carpeta de PostgreSQL desde la terminal con `dir` y ver por qué el comando no se reconocía.
- **No entendí todavía:** por qué `psql` no se reconocía aunque PostgreSQL estaba instalado. Ya lo entendí: la carpeta `bin` de PostgreSQL no estaba en el Path.
- **Busqué por mi cuenta:** dónde queda instalado PostgreSQL en Windows (`C:\Program Files\PostgreSQL\18\bin`).
- **IA:** Gemini me ayudó a saber qué hacer en la consola cuando apareció el error de `psql`, relacionado con el Path. Verifiqué la solución revisando la carpeta de instalación y probando el comando de nuevo.
- **Hecho:** HU-01 (configuración del entorno): PostgreSQL funcionando, proyecto Hola Mundo con Spring Boot y tablero de trabajo.

## 📅 Semana 2 (5 octubre - 9 octubre)
- **Aprendí:** a crear mis primeros endpoints con `@RestController`, `@GetMapping` y `@PathVariable`, y el flujo de trabajo del programa: una rama por historia, commits, Pull Request y revisión.
- **No entendí todavía:** cómo se completa la plantilla del PR y qué va en "Decisiones que tomé".
- **Busqué por mi cuenta:** la plantilla del PR, qué es un endpoint y cómo probar con `pruebas.http`.
- **IA:** Le pedí a la IA que me aclarara cuándo se usa `Map` y cuándo `record` en las respuestas de los endpoints, porque no tenía claro cuál convenía. Me sirvió para entender en qué casos se usa cada uno.
- **Hecho:** primera versión de la HU-02 (`/api/health` y `/api/welcome/{nombre}`) y apertura del Pull Request.

## 📅 Semana 3 (13 octubre - 16 octubre)
- **Aprendí:**
  - Por qué usar `record` en lugar de `Map` en las respuestas: el contrato queda tipado y un error en el nombre de un campo no compila.
  - Por qué separar el health (operativo) del welcome (funcional) en dos controllers.
  - Que los paquetes en Java van en minúsculas y sin guiones bajos (Google Java Style Guide).
  - Que la DoD se marca ítem por ítem en el PR y que el refinamiento se documenta (qué incluye, qué no, dudas, estimación).
  - Para la HU-03: qué hace cada paquete (`controller`, `service`, `repository`, `domain`, `dto`) y por qué la inyección va por constructor y no con `@Autowired`.
  - Con Git: separar el trabajo por historia en ramas distintas usando `git stash`, y subir cada rama por Pull Request, sin tocar `main`.
- **No entendí todavía:**
  - Qué significa la `U` junto al nombre de un archivo en VS Code (archivo nuevo que Git todavía no conoce).
  - La diferencia entre la carpeta del proyecto (`GestionPersonasBackend/`) y el paquete Java (`gestionpersonas`).
  - Por qué el editor marcaba en amarillo los campos `personaService` y `personaRepository`. Ya lo entendí: son campos privados que aún nadie usa y se usarán en la HU-04.
- **Busqué por mi cuenta:** la regla de nombres de paquetes en la Google Java Style Guide; comandos de Git (`git mv`, `git restore`, `git stash`, `git status`); cómo ver archivos y carpetas desde la terminal.
- **IA:** Seguí preguntándole a la IA cuál era mejor para mi proyecto, `Map` o `record`, y me ayudó a ver que con `record` el contrato queda tipado. También le pregunté cómo quitar los archivos `.log` que se habían subido al repositorio (`hs_err_pid` y `replay_pid`, que genera la JVM cuando se cae). Me explicó que primero había que borrarlos del repositorio y después crear reglas en el `.gitignore`, que es un archivo donde se escriben los nombres de los archivos que Git debe ignorar, para que no se vuelvan a subir. Verifiqué los endpoints en `pruebas.http` después de cambiar a `record` y revisé con Git que los `.log` ya no estuvieran en el repositorio.
- **Hecho:** recibí la revisión de la HU-02 con cambios solicitados. Corregí records, controllers, paquete, `pruebas.http` y la documentación; terminé la HU-03 y avancé en la HU-04.
  
## 📅 Semana 4 (19 octubre - 23 octubre)
- **Aprendí:**
  - A guardar personas en PostgreSQL con Spring Data JPA y a crear la tabla con una migración de Flyway, en vez de dejar que Hibernate la cree (`ddl-auto: validate`).
  - A validar los datos de `POST /api/personas` y a devolver 400 cuando los datos no son válidos y 409 cuando el email ya existe, con un `@RestControllerAdvice`.
  - Que los datos de conexión a la base de datos van en variables de entorno y no escritos en el repositorio.
- **No entendí todavía:** qué significa la X roja de la terminal cuando un comando no muestra nada, como `git grep` sin resultados. Ya lo entendí: no es un error, el comando termina con un código distinto de cero cuando no encuentra nada.
- **IA:** Usé Gemini para que mis palabras quedaran más claras al redactar las historias de usuario. Le pedí que mejorara mi redacción, y después comprobé que el texto siguiera diciendo lo mismo que yo quería. Lo del código lo verifiqué yo: que Flyway creara la tabla con validate, que POST /api/personas devolviera 400 y 409 cuando tocaba, y que la conexión a la base usara variables de entorno.
- **Hecho:** HU-04 (registrar personas, PR #29). El código y la migración y casi toda la documentación los hice yo.

## 📅 Semana 5 (26 octubre - 30 octubre)
- **Aprendí:**
  - A listar personas con `GET /api/personas` devolviendo DTOs y no entidades, y a mapear de entidad a DTO con la API de Streams.
  - A ordenar en la base de datos y no en memoria: con `findAllByOrderByApellidoAsc()` el orden lo resuelve un `ORDER BY`, no un `sort()` en Java. Lo comprobé activando `show-sql` y viendo el SQL que genera Hibernate.
  - Que una lista vacía debe responder `200 OK` con `[]` y no un 404, porque que no haya registros no es un error.
- **No entendí todavía:** hasta el momento voy entendiendo todo lo visto en esta historia.
- **Busqué por mi cuenta:** cómo activar show-sql y format_sql en Spring Boot y cómo Spring Data JPA arma consultas a partir del nombre del método.
- **IA:** En esta HU-05 usé Gemini solo para redactar una parte de esta bitácora. Todo lo demás lo hice yo: el código y la documentación.
- **Hecho:** HU-05 (listar personas) con endpoint, DTO y ordenamiento en base de datos.

## 📅 Semana 6 (2 noviembre - 6 noviembre)
- **Aprendí:**
  - A buscar una persona con `Optional<Persona>` y `orElseThrow`, lanzando `PersonaNoEncontradaException` en vez de devolver `null` o llamar a `.get()` sin verificar.
  - Por qué `Optional` y no `null`: `null` no aparece en la firma del método, así que quien lo llama no sabe que debe comprobarlo y el compilador no avisa. `Optional<Persona>` lo dice en el tipo y obliga a manejar la ausencia.
  - Con Git: integrar varios Pull Request en `main` en orden, resolver conflictos en `README.md` y `decisiones.md` (con `--ours` y `--theirs`) y por qué la rama debe tener lo mismo que probé en mi computador.
  - A decidir y documentar lo que no estaba definido: el email se guarda en minúsculas, la fecha de nacimiento es obligatoria y el 409 de datos duplicados lleva un mensaje genérico.
- **No entendí todavía:** cómo dejar el `@RestControllerAdvice` para que traduzca bien el 400 cuando el id tiene formato inválido, y cómo probarlo en los tests.
- **Busqué por mi cuenta:** qué es `Optional` en Java y cómo se usa `orElseThrow`; qué excepción lanza Spring cuando el id no se puede convertir a número (`MethodArgumentTypeMismatchException`).
- **IA:** Gemini me guió con los ajustes de la revisión, me ayudó a redactar la documentación de las historias y a estructurar una parte de la bitácora de la HU-06. Lo que verifiqué yo: que no quedaran marcas de conflicto con `git grep`, que no hubiera `.log` en el repositorio, que `decisiones.md` tuviera sus 18 secciones, que compilara y pasara el test del servicio, que el `./gradlew build` completo pasara contra una base de prueba vacía en PostgreSQL y que el endpoint responda en los casos que ya implementé. Las decisiones del email, la fecha y el mensaje del 409 las tomé yo.
- **Hecho:** el viernes 6 integré los PR #23, #25, #29, #28 y #27 en `main`. En la rama `fix/pendientes-semanas-2-a-4` corregí los ajustes de la revisión: la configuración de `application.yml`, los mensajes, el `nombre` obligatorio, el test del email repetido, las peticiones de `pruebas.http`, la migración V2 y la documentación de las tres historias. También avancé en la HU-06 (buscar persona por id) con la excepción propia y el servicio con `orElseThrow`. **Pendiente:** terminar el manejador global (404 y 400) y los tests de caso encontrado y no encontrado. La HU-06 va en su propia rama, creada desde `main` actualizado, con su propio PR.

## 📅 Semana 7 (9 noviembre - 13 noviembre)
- **Aprendí:**
  - Que un test de mapeo tiene que comprobar todos los campos, y lo probé cambiando `aRespuesta` a propósito para que el test fallara.
  - Para qué sirve el formateador y la configuración de VS Code.
  - La diferencia entre una rama y un stash de Git: la rama guarda trabajo que dura y se sube a GitHub, y el stash es un cajón temporal sin commit.
- **No entendí todavía:** aún no me queda del todo claro por qué `show-sql` no va en el `application.yml` y cómo activarlo cuando lo necesito.
- **Busqué por mi cuenta:** cómo borrar los datos registrados en la base con `psql` para tomar la captura de la lista vacía.
- **IA:** Gemini me ayudó a saber en qué orden tomar las capturas de evidencia de la HU-05. Los tests los escribí yo. Lo que verifiqué: el ORDER BY en la consola de Hibernate, que la lista vacía respondiera 200 con `[]` y que el test del servicio pasara.
- **Hecho:** del martes al jueves corregí el caso límite de `pruebas.http` a exactamente 101 caracteres, escribí los tests unitarios del servicio, tomé la evidencia y terminé el PR #31 (HU-05). El viernes 13 fusioné el PR #31 y traje la HU-05 a la rama de la HU-06 con `git merge main`. Hice los 7 ajustes menores de la revisión del PR #31 en un primer commit: limpié el `application.yml`, corregí el enlace y el estado de los `index.md`, el `refinamiento.md` y el `api.md`, guardé `PersonaRepository` con salto de línea final y configuré el formateo de Java en `.vscode/settings.json`. Escribí los documentos de la HU-06 (historia, refinamiento e index) en un segundo commit.

## 📅 Semana 8 (16 noviembre - 20 noviembre)
- **Aprendí:**
  - Cómo un `@RestControllerAdvice` traduce `PersonaNoEncontradaException` en un 404 y `MethodArgumentTypeMismatchException` en un 400.
  - Que la configuración de VS Code solo quita espacios al final y agrega el salto final; la sangría la corrige el formateador (`Shift + Alt + F`).
  - Que apliqué lo del test de mapeo en el test de `buscarPorId`: compara todos los campos de la persona que devuelve.
  - Que dentro de un método `@Transactional`, Hibernate guarda los cambios de una entidad gestionada al cerrar la transacción sin llamar a `save()` (dirty checking). Prefiero dejar el `save()` explícito para que se vea qué se guarda y para que no dependa de que el `@Transactional` esté puesto.
  - Que al actualizar, el email solo choca si lo tiene otra persona. Para eso agregué `existsByEmailAndIdNot`; con `existsByEmail` el segundo PUT igual daría 409 y dejaría de ser idempotente.
  - Que el `id` del body se ignora porque `PersonaRequest` no lo trae, y el servicio usa siempre el del path.
- **No entendí todavía:** Hasta el momento voy entendiendo todo.
- **Busqué por mi cuenta:** En la HU-07 no busqué un recurso aparte.
- **IA:** No utilicé la IA en la HU-06. Lo que verifiqué yo: los tres casos en Insomnia (200, 404 y 400), que los tests pasaran, que el test del mapeo falle si cambio `apellido` por `email` y, en general, que el código no presentara errores. En la HU-07 tampoco utilicé IA. Lo que verifiqué yo: la documentación, el servicio y los tests, los 8 casos en Insomnia (200, el mismo PUT dos veces, 404, 409, el id del body ignorado y los tres 400), que pasaran los 10 tests del servicio y que el código no presentara errores, con `save()` explícito.
- **Hecho:**
  - **Lunes 16:** en la HU-06 agregué `GET /api/personas/{id}` con el manejador del 404 y del 400, en commits pequeños. Escribí los tests del caso encontrado y no encontrado, tomé las capturas y documenté el endpoint en `api.md`, el README, `decisiones.md` (decisión 20) y `pruebas.http`. Abrí el PR #32.
  - **Martes 17:** apliqué los ajustes de la revisión del PR #32 y se fusionó.
  - **Miércoles 18:** en la HU-07 agregué `PUT /api/personas/{id}` con `existsByEmailAndIdNot` en el repositorio, el método `actualizar` en el servicio y el endpoint en el controller. Escribí los tests de actualización exitosa, persona inexistente y email de otra persona, tomé las capturas, documenté el endpoint en `api.md`, `decisiones.md` (decisiones 21 y 22) y `pruebas.http`, y abrí el PR #33.
  - **Jueves 19 y viernes 20:** apliqué las correcciones de la revisión del PR #33: agregué logs al servicio con SLF4J, quité imports repetidos, reforcé el test de actualizar con `verify(save)` y actualicé la documentación y la descripción del PR. Empecé con la HU-08 en mi equipo, sin subirla todavía: escribí la historia, el refinamiento y el index.md, y agregué el enlace en el índice general del proyecto.
  
## 📅 Semana 9 (23 noviembre - 27 noviembre)
- **Aprendí:**
  - Que en REST Client la variable {{crearParaEliminar.response.body.$.id}} solo se llena cuando envío el POST en la sesión actual de VS Code. Si no lo envío primero, sale un aviso azul de información (no es un error). Si cierro o recargo VS Code, hay que volver a enviarlo.
  - Que si el POST de Elena responde 409 es porque PostgreSQL conserva los datos entre ejecuciones, y como el 409 no trae id, la variable queda vacía. Hay que cambiar el email.
  - Que el error "connection refused" del Send Request significa que la aplicación no estaba corriendo en el puerto 8080.
  - Que los avisos de nueva versión de Spring Boot en el archivo de build son informativos, y no conviene actualizar a mitad de una HU.
  - Qué es un code smell y cómo se nombra con el catálogo de Refactoring Guru. En mi código encontré Duplicate Code (el mismo `.trim().toLowerCase()` del email en `crear` y `actualizar`, y la misma búsqueda con `orElseThrow` y `warn` en `actualizar` y `eliminar`) y Comments (un comentario que explicaba lo que hacía un `if`).
  - Que el refactoring para esos smells es Extract Method: sacar el código repetido a un método con un nombre claro (`normalizarEmail`, `buscarPersonaOLanzarError`, `emailLoTieneOtraPersona` y `limpiarTexto`). El nombre del método puede reemplazar a un comentario.
  - Que una refactorización no cambia el comportamiento: los tests que ya existen tienen que pasar sin modificarlos. Si hay que tocar un test, ya no es una refactorización. Por eso hago un commit por refactoring y corro los tests después de cada uno.
  - Que no todo se cambia: dejé `buscarPorId` con su propio `findById` y lo documenté en la decisión 24.
- **No entendí todavía:** Nada pendiente.
- **Busqué por mi cuenta:** el catálogo de Refactoring Guru (Duplicate Code, Comments y Extract Method) para ponerle a cada code smell su nombre y su refactoring; y por qué en `pruebas.http` salían líneas azules onduladas debajo de las variables.
- **IA:** No utilicé la IA en la HU-08 ni en el código de la HU-09. Lo que verifiqué yo: respuestas 201, 204, 404 y 400 en pruebas.http, que los tests pasen y que el código no presente errores.
- **Hecho:**
  - **Lunes 23 y martes 24:** Implementé DELETE /api/personas/{id} (controller, servicio y PersonaServiceImpl) con hard delete provisional, 204 si existe y 404 si no, y agregué las peticiones de eliminar en pruebas.http (204, 404, 404 al repetir, 404 de id inexistente y 400 de id inválido). Documenté el endpoint en api.md y decisiones.md (decisión 23). También terminé los ajustes del PR #33 de la HU-07 y el martes se fusionó.
  - **Miércoles 25:** Subí los cambios en commits separados, corrí los tests y tomé las capturas iniciales de la HU-08.
  - **Jueves 26:** Hice las correcciones solicitadas en la HU-08, fusioné esta con la rama principal `main` y empecé con la HU-09, en esta hice la documentación inicial.
  - **Viernes 27:** Terminé en mi equipo los refactorings de la HU-09 en `PersonaServiceImpl` y `PersonaController`. Hice el commit de la sangría, pero no pude subir los cambios al repositorio porque tuve problemas de internet.

## 📅 Semana 10 (30 noviembre - 4 diciembre)
- **Aprendí:**
  - Que un code smell no es un error, es una señal de que el código se puede mantener mejor. Con Extract Method corregí la duplicación y un comentario innecesario en mi servicio sin cambiar el comportamiento.
  - Logging: los niveles info, warn y error y cómo se usa el Logger en Spring Boot, y en qué métodos conviene agregar logs (crear y buscarPorId).
  - Estimación ágil: cómo estimar una historia comparándola con una que ya hice, usando el Sistema de Estimación de mi plan.
  - Pageable, Page y Specification: el listado se entrega por páginas (Pageable y Page) y los filtros opcionales se arman como piezas pequeñas con Specification.
  - Que si algo se me va a correr, es mejor avisarle a Esteban antes de la hora y decirle exactamente qué temas quiero reforzar.
  - Que cada mes es un sprint, y que la HU-07 a la HU-10 son del Sprint 3.
- **No entendí todavía:** Me falta reforzar ProblemDetail y la depuración con breakpoints.
- **Busqué por mi cuenta:** Qué son los code smells en Refactoring Guru (https://refactoring.guru/refactoring/smells), logging en Spring Boot y la documentación de Pageable, Page y Specification.
- **IA:** No utilicé la IA en la HU-08 ni en el código de la HU-09. Lo que verifiqué yo: respuestas 201, 204, 404 y 400 en pruebas.http, que los tests pasen y que el código no presente errores.
- **Hecho:**
  - **Lunes 30:** Separé los refactorings en commits, uno por cada Extract Method, y los subí al repositorio junto con el commit de la sangría. Después actualicé la documentación de la HU-09: la tabla de code smells, el refinamiento, el README y los índices.
  - **Martes 1:** Corrí el último test, hice el push y las correcciones de la segunda revisión del PR #35. Estudié logging. No alcancé a fusionar el PR ni a ver depuración con breakpoints, y se lo avisé a Esteban.
  - **Miércoles 2:** Fusioné el PR #35 y la HU-09 quedó en Done (31 puntos). Repasé logging y estimación ágil y revisé por encima el código de la HU-01 a la HU-09. Esteban movió la sesión de cierre del Sprint 2 al jueves por su agenda.
  - **Jueves 3:** Le avisé a Esteban antes de la hora que no me sentía lista para la demo y le pedí pasarla al lunes. Aceptó y la ampliaron: demo de la HU-04 a la HU-10 más la retro. Estudié Pageable, Page y Specification y abrí la rama de la HU-10.
  - **Viernes 4:** Seguí estudiando Pageable, Page y Specification y preparé la HU-10.
  - **Sábado 5 y domingo 6:** Empecé la HU-10: escribí la historia, el refinamiento y el `index.md`, y creé `PersonaFiltro` y `PersonaSpecifications`.

## 📅 Semana 11 (7 - 11 diciembre)
- **Aprendí:**
  - Que `edadMinima` y `edadMaxima` se filtran con `fechaNacimiento`, convertidas en una fecha límite dentro del `WHERE`, porque `Persona` no guarda la edad (decisión 26).
  - Que los filtros opcionales se arman con `Specification`: cada filtro es una pieza pequeña y agregar otro no toca los demás (decisión 25).
  - Que Hibernate 6 con PostgreSQL no escribe `LIMIT` sino `offset ? rows fetch first ? rows only`, y que los `?` son parámetros enviados por separado.
- **No entendí todavía:** Nada pendiente de la HU-10. Sigo reforzando ProblemDetail y la depuración con breakpoints.
- **Busqué por mi cuenta:** Por qué Hibernate muestra `offset ? rows fetch first ? rows only` en lugar de `LIMIT`.
- **IA:** No utilicé la IA en la HU-10. Lo que verifiqué yo: peticiones, que los filtros funcionen en ambos sentidos, SQL en la terminal, clon limpio y que el código no presente errores.
- **Hecho:**
  - **Lunes 7:** Terminé todo el código de la HU-10. Me faltaban las pruebas y el push final.
  - **Martes 8:** Festivo.
  - **Miércoles 9:** Terminé la HU-10: corrí las pruebas, hice los commits finales (`application.yml`, documentación y README) y el push. Tomé las capturas en Insomnia y en la terminal (9 casos), hice el clon limpio, comprobé que el hash coincide, el `BUILD SUCCESSFUL` y los tests en el navegador. Completé la descripción del PR.
  - **Jueves 10:** Apliqué los ajustes de la revisión en el PR #36: desempate por `id` con sus tests, `show-sql` fuera del `application.yml`, capturas nuevas, clon limpio (`64770c8`) y correcciones de la documentación.

