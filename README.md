# Gestión de álbumes y láminas

API REST para coleccionistas: registra álbumes y sus láminas, e informa cuáles faltan y cuáles están repetidas.

Examen Transversal – Desarrollo de Software Web II (IPSS)
Grupo 08: Camilo Meriño · Cristóbal Bustos

## Requisitos
- Java 21 o superior
- MySQL 8 en ejecución

## Ejecución
En PowerShell:

    .\mvnw.cmd spring-boot:run

En Git Bash, Linux o Mac:

    ./mvnw spring-boot:run

La API queda en `http://localhost:8080`. La base `gestion_album` y sus tablas se crean solas. Si está vacía, se cargan 2 álbumes de prueba.

Por defecto se conecta con `root` / `root` a `localhost:3306`. Para cambiarlo, define `DB_USERNAME`, `DB_PASSWORD`, `DB_HOST` o `DB_PORT`.

## Endpoints

| Método | Ruta | Descripción |
| --- | --- | --- |
| POST, GET | `/api/albumes` | Crear y listar álbumes |
| GET, PUT, DELETE | `/api/albumes/{id}` | Consultar, actualizar y eliminar un álbum |
| POST, GET | `/api/albumes/{albumId}/laminas` | Crear y listar láminas |
| GET, PUT, DELETE | `/api/albumes/{albumId}/laminas/{id}` | Consultar, actualizar y eliminar una lámina |
| POST | `/api/albumes/{albumId}/laminas/lote` | Cargar una lista de láminas |
| GET | `/api/albumes/{albumId}/laminas/faltantes` | Láminas faltantes |
| GET | `/api/albumes/{albumId}/laminas/repetidas` | Láminas repetidas y cuántas sobran |
| PUT, GET | `/api/albumes/{albumId}/laminas/{id}/foto` | Subir y ver la foto (JPG o PNG, hasta 5 MB) |
| GET | `/api/historial` | Historial de cambios (filtros: `entidad` y `entidadId`) |

## Request y Response

Ejemplos con `http://localhost:8080` como base. Los `id` y las fechas cambian en cada ejecución.

### Datos que se envían

| Recurso | Campo | Regla |
| --- | --- | --- |
| Álbum | `nombre` | Obligatorio, hasta 100 caracteres, no se puede repetir |
| Álbum | `imagen` | Opcional, URL `http://` o `https://`, hasta 500 caracteres |
| Álbum | `fechaLanzamiento` | Obligatoria, formato `AAAA-MM-DD` |
| Álbum | `tipoLaminas` | `AUTOADHESIVA`, `CARTA` u `HOLOGRAFICA` |
| Álbum | `totalLaminas` | Entero de 1 a 1000 |
| Lámina | `numero` | Entero de 1 a `totalLaminas`, único en el álbum |
| Lámina | `nombre` | Obligatorio, hasta 100 caracteres |
| Lámina | `cantidad` | Entero desde 0 |

### Álbumes

#### Crear álbum

```http
POST /api/albumes
Content-Type: application/json

{
  "nombre": "Mundial 2026",
  "imagen": "https://ejemplo.com/mundial.jpg",
  "fechaLanzamiento": "2026-04-01",
  "tipoLaminas": "AUTOADHESIVA",
  "totalLaminas": 5
}
```

Respuesta `HTTP 201`, con el header `Location: http://localhost:8080/api/albumes/3`:

```json
{
  "id": 3,
  "nombre": "Mundial 2026",
  "imagen": "https://ejemplo.com/mundial.jpg",
  "fechaLanzamiento": "2026-04-01",
  "tipoLaminas": "AUTOADHESIVA",
  "totalLaminas": 5,
  "creadoEn": "2026-12-24T20:33:53.6422869",
  "modificadoEn": "2026-12-24T20:33:53.6422869"
}
```

#### Listar álbumes

```http
GET /api/albumes
```

Respuesta `HTTP 200` (se muestra 1 de 3 elementos):

```json
[
  {
    "id": 1,
    "nombre": "Fauna de Chile",
    "imagen": null,
    "fechaLanzamiento": "2026-03-02",
    "tipoLaminas": "AUTOADHESIVA",
    "totalLaminas": 10,
    "creadoEn": "2026-12-24T20:33:53.371988",
    "modificadoEn": "2026-12-24T20:33:53.371988"
  }
]
```

#### Consultar álbum

```http
GET /api/albumes/3
```

Respuesta `HTTP 200`:

```json
{
  "id": 3,
  "nombre": "Mundial 2026",
  "imagen": "https://ejemplo.com/mundial.jpg",
  "fechaLanzamiento": "2026-04-01",
  "tipoLaminas": "AUTOADHESIVA",
  "totalLaminas": 5,
  "creadoEn": "2026-12-24T20:33:53.642287",
  "modificadoEn": "2026-12-24T20:33:53.642287"
}
```

#### Actualizar álbum

```http
PUT /api/albumes/3
Content-Type: application/json

{
  "nombre": "Mundial FIFA 2026",
  "imagen": "https://ejemplo.com/mundial.jpg",
  "fechaLanzamiento": "2026-04-01",
  "tipoLaminas": "AUTOADHESIVA",
  "totalLaminas": 5
}
```

Respuesta `HTTP 200`:

```json
{
  "id": 3,
  "nombre": "Mundial FIFA 2026",
  "imagen": "https://ejemplo.com/mundial.jpg",
  "fechaLanzamiento": "2026-04-01",
  "tipoLaminas": "AUTOADHESIVA",
  "totalLaminas": 5,
  "creadoEn": "2026-12-24T20:33:53.642287",
  "modificadoEn": "2026-12-24T20:33:53.6895945"
}
```

### Láminas

#### Crear lámina

```http
POST /api/albumes/3/laminas
Content-Type: application/json

{
  "numero": 1,
  "nombre": "Escudo",
  "cantidad": 1
}
```

Respuesta `HTTP 201`, con el header `Location: http://localhost:8080/api/albumes/3/laminas/12`:

```json
{
  "id": 12,
  "numero": 1,
  "nombre": "Escudo",
  "cantidad": 1,
  "albumId": 3,
  "tieneFoto": false,
  "creadoEn": "2026-12-24T20:33:53.7123548",
  "modificadoEn": "2026-12-24T20:33:53.7123548"
}
```

#### Cargar una lista de láminas

```http
POST /api/albumes/3/laminas/lote
Content-Type: application/json

{
  "laminas": [
    {
      "numero": 2,
      "nombre": "Arquero",
      "cantidad": 3
    },
    {
      "numero": 3,
      "nombre": "Defensa",
      "cantidad": 0
    }
  ]
}
```

Respuesta `HTTP 201`:

```json
[
  {
    "id": 13,
    "numero": 2,
    "nombre": "Arquero",
    "cantidad": 3,
    "albumId": 3,
    "tieneFoto": false,
    "creadoEn": "2026-12-24T20:33:53.7322273",
    "modificadoEn": "2026-12-24T20:33:53.7322273"
  },
  {
    "id": 14,
    "numero": 3,
    "nombre": "Defensa",
    "cantidad": 0,
    "albumId": 3,
    "tieneFoto": false,
    "creadoEn": "2026-12-24T20:33:53.7332259",
    "modificadoEn": "2026-12-24T20:33:53.7332259"
  }
]
```

La carga admite de 1 a 100 láminas. Si una falla, no se guarda ninguna.

#### Listar láminas

```http
GET /api/albumes/3/laminas
```

Respuesta `HTTP 200` (se muestran 2 de 3 elementos):

```json
[
  {
    "id": 12,
    "numero": 1,
    "nombre": "Escudo",
    "cantidad": 1,
    "albumId": 3,
    "tieneFoto": false,
    "creadoEn": "2026-12-24T20:33:53.712355",
    "modificadoEn": "2026-12-24T20:33:53.712355"
  },
  {
    "id": 13,
    "numero": 2,
    "nombre": "Arquero",
    "cantidad": 3,
    "albumId": 3,
    "tieneFoto": false,
    "creadoEn": "2026-12-24T20:33:53.732227",
    "modificadoEn": "2026-12-24T20:33:53.732227"
  }
]
```

#### Consultar lámina

```http
GET /api/albumes/3/laminas/12
```

Respuesta `HTTP 200`:

```json
{
  "id": 12,
  "numero": 1,
  "nombre": "Escudo",
  "cantidad": 1,
  "albumId": 3,
  "tieneFoto": false,
  "creadoEn": "2026-12-24T20:33:53.712355",
  "modificadoEn": "2026-12-24T20:33:53.712355"
}
```

#### Actualizar lámina

```http
PUT /api/albumes/3/laminas/12
Content-Type: application/json

{
  "numero": 1,
  "nombre": "Escudo",
  "cantidad": 2
}
```

Respuesta `HTTP 200`:

```json
{
  "id": 12,
  "numero": 1,
  "nombre": "Escudo",
  "cantidad": 2,
  "albumId": 3,
  "tieneFoto": false,
  "creadoEn": "2026-12-24T20:33:53.712355",
  "modificadoEn": "2026-12-24T20:33:53.7633083"
}
```

#### Láminas faltantes

```http
GET /api/albumes/3/laminas/faltantes
```

Respuesta `HTTP 200`:

```json
{
  "albumId": 3,
  "totalFaltantes": 3,
  "numeros": [
    3,
    4,
    5
  ]
}
```

Falta una lámina si no está registrada o tiene `cantidad` 0.

#### Láminas repetidas

```http
GET /api/albumes/3/laminas/repetidas
```

Respuesta `HTTP 200`:

```json
{
  "albumId": 3,
  "totalRepetidas": 3,
  "laminas": [
    {
      "numero": 1,
      "nombre": "Escudo",
      "repeticiones": 1
    },
    {
      "numero": 2,
      "nombre": "Arquero",
      "repeticiones": 2
    }
  ]
}
```

`repeticiones` son las copias que sobran (`cantidad` - 1).

### Foto de una lámina

#### Subir o reemplazar la foto

```http
PUT /api/albumes/3/laminas/12/foto
Content-Type: multipart/form-data

foto: lamina.png (archivo JPG o PNG, hasta 5 MB)
```

Respuesta `HTTP 204`, sin cuerpo.

#### Ver la foto

```http
GET /api/albumes/3/laminas/12/foto
```

Respuesta `HTTP 200`, con `Content-Type: image/png` y la imagen como cuerpo.

### Historial

#### Consultar el historial de una lámina

```http
GET /api/historial?entidad=LAMINA&entidadId=12
```

Respuesta `HTTP 200`:

```json
[
  {
    "id": 7,
    "entidad": "LAMINA",
    "entidadId": 12,
    "accion": "MODIFICAR",
    "detalle": "foto: agregada (image/png)",
    "fecha": "2026-12-24T20:33:53.81192"
  },
  {
    "id": 6,
    "entidad": "LAMINA",
    "entidadId": 12,
    "accion": "MODIFICAR",
    "detalle": "cantidad: 1 -> 2",
    "fecha": "2026-12-24T20:33:53.764306"
  },
  {
    "id": 3,
    "entidad": "LAMINA",
    "entidadId": 12,
    "accion": "CREAR",
    "detalle": "albumId: 3; numero: 1; nombre: Escudo; cantidad: 1",
    "fecha": "2026-12-24T20:33:53.712355"
  }
]
```

Los dos filtros son opcionales. `entidad` acepta `ALBUM` o `LAMINA`.

### Errores

Todos los errores usan el mismo formato.

#### Datos inválidos

```http
POST /api/albumes/3/laminas
Content-Type: application/json

{
  "numero": 0,
  "nombre": "",
  "cantidad": -1
}
```

Respuesta `HTTP 400`:

```json
{
  "fecha": "2026-12-24T20:33:53.8429989",
  "estado": 400,
  "error": "Bad Request",
  "mensaje": "Hay campos con datos inválidos",
  "ruta": "/api/albumes/3/laminas",
  "detalles": {
    "numero": "El número debe ser mayor a 0",
    "cantidad": "La cantidad no puede ser negativa",
    "nombre": "El nombre de la lámina es obligatorio"
  }
}
```

#### Recurso inexistente

```http
GET /api/albumes/999
```

Respuesta `HTTP 404`:

```json
{
  "fecha": "2026-12-24T20:33:53.8522355",
  "estado": 404,
  "error": "Not Found",
  "mensaje": "No existe un álbum con id 999",
  "ruta": "/api/albumes/999",
  "detalles": {}
}
```

#### Número de lámina repetido

```http
POST /api/albumes/3/laminas
Content-Type: application/json

{
  "numero": 1,
  "nombre": "Escudo",
  "cantidad": 1
}
```

Respuesta `HTTP 409`:

```json
{
  "fecha": "2026-12-24T20:33:53.8582416",
  "estado": 409,
  "error": "Conflict",
  "mensaje": "El álbum ya tiene una lámina con el número 1",
  "ruta": "/api/albumes/3/laminas",
  "detalles": {}
}
```

### Eliminar

#### Eliminar lámina

```http
DELETE /api/albumes/3/laminas/12
```

Respuesta `HTTP 204`, sin cuerpo.

#### Eliminar álbum

```http
DELETE /api/albumes/3
```

Respuesta `HTTP 204`, sin cuerpo.

También elimina sus láminas y fotos.

## Pruebas
Importar en Postman las colecciones de la carpeta `postman` y ejecutarlas con **Run collection**. Para la de fotos, copiar antes `postman/archivos` a la carpeta de archivos de Postman (`Postman/files`, en la carpeta del usuario).
