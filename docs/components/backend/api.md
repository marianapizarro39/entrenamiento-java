# API

Base: `http://localhost:8080`. Todas las respuestas son JSON.

## GET /api/health

Comprueba que la API está viva.

**200**

```json
{ "status": "OK", "message": "API funcionando" }
```

## GET /api/welcome/{nombre}

Devuelve un saludo personalizado.

**200**

```json
{ "message": "Hola, Ana. Te damos la bienvenida a la API de gestión de personas." }
```

## POST /api/personas

Registra una persona.

### Petición

```json
{
  "nombre": "Ana",
  "apellido": "Gómez",
  "email": "ana.gomez@correo.com",
  "fechaNacimiento": "1998-05-14"
}
```

| Campo | Tipo | Reglas |
|-------|------|--------|
| `nombre` | texto | Obligatorio, no puede estar vacío ni tener solo espacios. Máximo 100 caracteres |
| `apellido` | texto | Obligatorio, no puede estar vacío ni tener solo espacios. Máximo 100 caracteres |
| `email` | texto | Obligatorio, con formato válido y único en el sistema. Máximo 150 caracteres |
| `fechaNacimiento` | fecha `AAAA-MM-DD` | Obligatoria, no puede ser futura |

Antes de guardar se quitan los espacios de los extremos. El email se guarda en minúsculas, así que `Ana@x.com` y `ana@x.com` son la misma persona.

### Respuestas

**201 Created**: la persona creada, con su `id`.

```json
{
  "id": 1,
  "nombre": "Ana",
  "apellido": "Gómez",
  "email": "ana.gomez@correo.com",
  "fechaNacimiento": "1998-05-14"
}
```

**400 Bad Request**: algún dato no es válido. `errores` trae un mensaje por cada campo, con el formato `campo: mensaje`.

```json
{
  "status": 400,
  "mensaje": "Los datos enviados no son válidos",
  "errores": [
    "nombre: El nombre es obligatorio",
    "fechaNacimiento: La fecha de nacimiento no puede ser futura"
  ]
}
```

Mensajes posibles:

| Campo | Mensaje |
|-------|---------|
| `nombre` | El nombre es obligatorio / El nombre no puede tener más de 100 caracteres|
| `apellido` | El apellido es obligatorio / El apellido no puede tener más de 100 caracteres |
| `email` | El correo es obligatorio / El correo no es válido / El correo no puede tener más de 150 caracteres |
| `fechaNacimiento` | La fecha de nacimiento es obligatoria / La fecha de nacimiento no puede ser futura |

**409 Conflict**: el email ya está registrado.

```json
{
  "status": 409,
  "mensaje": "Ya existe una persona registrada con el correo ana.gomez@correo.com",
  "errores": []
}
```

**409 Conflict** (genérico): la base de datos rechazó el registro por una restricción de datos duplicados, por ejemplo cuando dos peticiones con el mismo email llegan casi al mismo tiempo.

```json
{
  "status": 409,
  "mensaje": "Ya existe un registro con esos datos",
  "errores": []
}
```

## GET /api/personas

Lista las personas registradas con filtros opcionales y paginación. Los filtros, el orden y la paginación se resuelven en la base de datos.

### Parámetros

Todos son opcionales y se pueden combinar.

| Parámetro | Tipo | Descripción |
|-----------|------|-------------|
| `nombre` | texto | Búsqueda parcial, sin importar mayúsculas ni minúsculas |
| `apellido` | texto | Búsqueda parcial, sin importar mayúsculas ni minúsculas |
| `edadMinima` | número | Edad mínima, incluida. No puede ser negativa |
| `edadMaxima` | número | Edad máxima, incluida. No puede ser negativa |
| `page` | número | Página, empieza en 0. Por defecto 0 |
| `size` | número | Cantidad de personas por página. Por defecto 10, máximo 100 |
| `sort` | texto | Campo y dirección, por ejemplo `sort=apellido,desc`. Por defecto `apellido` |

Campos permitidos para `sort`: `id`, `nombre`, `apellido`, `email` y `fechaNacimiento`. La edad no se guarda como columna, así que para ordenar por edad se usa `fechaNacimiento` (ascendente va del más viejo al más joven).

### Respuestas

**200**: la página pedida. `content` trae las personas, que tienen los mismos campos que la respuesta de `POST /api/personas`.

```json
{
  "content": [
    {
      "id": 2,
      "nombre": "Santiago",
      "apellido": "Cano",
      "email": "cano@correo.com",
      "fechaNacimiento": "2006-08-18"
    },
    {
      "id": 1,
      "nombre": "Ana",
      "apellido": "Gómez",
      "email": "ana.gomez@correo.com",
      "fechaNacimiento": "1998-05-14"
    }
  ],
  "totalElements": 2,
  "totalPages": 1,
  "number": 0,
  "size": 10
}
```

| Campo | Qué es |
|-------|--------|
| `totalElements` | Total de personas que cumplen los filtros, sin contar la paginación |
| `totalPages` | Total de páginas con ese `size` |
| `number` | Número de la página devuelta (empieza en 0) |
| `size` | Tamaño de página que se usó |

Si ninguna persona cumple los filtros, o la página pedida no existe, la respuesta sigue siendo **200** con `content` vacío. No es un error.

```json
{
  "content": [],
  "totalElements": 0,
  "totalPages": 0,
  "number": 0,
  "size": 10
}
```

Si `size` es mayor que 100 no hay error: el servidor lo baja a 100 y el campo `size` de la respuesta lo muestra.

**400 Bad Request**: la edad es negativa, la edad mínima es mayor que la máxima o el campo de `sort` no existe.

```json
{
  "status": 400,
  "mensaje": "La edad mínima no puede ser mayor que la edad máxima",
  "errores": []
}
```

Mensajes posibles:

| Cuándo | Mensaje |
|--------|---------|
| Edad negativa | La edad no puede ser negativa |
| `edadMinima` mayor que `edadMaxima` | La edad mínima no puede ser mayor que la edad máxima |
| `sort` con un campo que no existe | El campo para ordenar no es válido: xyz |

**400 Bad Request**: un parámetro tiene un tipo inválido, por ejemplo `?edadMinima=abc`.

```json
{
  "status": 400,
  "mensaje": "El parámetro 'edadMinima' tiene un valor no válido",
  "errores": []
}
```

### Ejemplos

```
GET /api/personas
GET /api/personas?nombre=cam&apellido=OSSA
GET /api/personas?edadMinima=18&edadMaxima=30
GET /api/personas?nombre=cam&edadMinima=18&page=0&size=5&sort=fechaNacimiento,desc
```

## GET /api/personas/{id}

Busca una persona por su identificador.

**Respuesta 200 OK**, cuando la persona existe:

```json
{
  "id": 1,
  "nombre": "Ana",
  "apellido": "Arias",
  "email": "ana@correo.com",
  "fechaNacimiento": "2000-07-15"
}
```

**Respuesta 404 Not Found**, cuando no existe una persona con ese id:

```json
{
  "status": 404,
  "mensaje": "No existe una persona con el id 99999",
  "errores": []
}
```

**Respuesta 400 Bad Request**, cuando el id no es un número, por ejemplo `/api/personas/abc`:

```json
{
  "status": 400,
  "mensaje": "El parámetro 'id' tiene un valor no válido",
  "errores": []
}
```

## PUT /api/personas/{id}

Actualiza los datos de una persona que ya existe.

### Petición

```json
{
  "nombre": "Laura Maria",
  "apellido": "Ríos Pérez",
  "email": "laura.maria@correo.com",
  "fechaNacimiento": "1997-03-10"
}
```

Los campos y las reglas son los mismos de `POST /api/personas`. El id sale siempre de la URL: si el body trae un `id`, se ignora. Antes de guardar se quitan los espacios de los extremos y el email se guarda en minúsculas. Si el email es el que ya tiene la misma persona, no es un conflicto, así que enviar dos veces la misma petición deja el mismo resultado.

### Respuestas

**Respuesta 200 OK**: la persona con los datos nuevos.

```json
{
  "id": 13,
  "nombre": "Laura Maria",
  "apellido": "Ríos Pérez",
  "email": "laura.maria@correo.com",
  "fechaNacimiento": "1997-03-10"
}
```

**Respuesta 400 Bad Request**: algún dato no es válido (mismo formato y mensajes que en `POST /api/personas`), o el id de la URL no es un número, por ejemplo `/api/personas/abc`.

```json
{
  "status": 400,
  "mensaje": "El parámetro 'id' tiene un valor no válido",
  "errores": []
}
```

**Respuesta 404 Not Found**: no existe una persona con ese id.

```json
{
  "status": 404,
  "mensaje": "No existe una persona con el id 99999",
  "errores": []
}
```

**Respuesta 409 Conflict**: el email ya lo tiene otra persona.

```json
{
  "status": 409,
  "mensaje": "Ya existe una persona registrada con el correo carlos.mora@correo.com",
  "errores": []
}
```

## DELETE /api/personas/{id}

Elimina una persona. La eliminación es definitiva: la persona se borra de la base de datos.

**Respuesta 204 No Content**: la persona existía y se eliminó. No trae body.

**Respuesta 404 Not Found**: no existe una persona con ese id. Esto también pasa si se repite el DELETE sobre una persona que ya se eliminó.

```json
{
  "status": 404,
  "mensaje": "No existe una persona con el id 99999",
  "errores": []
}
```

**Respuesta 400 Bad Request**: el id no es un número, por ejemplo `/api/personas/abc`.

```json
{
  "status": 400,
  "mensaje": "El parámetro 'id' tiene un valor no válido",
  "errores": []
}
```
