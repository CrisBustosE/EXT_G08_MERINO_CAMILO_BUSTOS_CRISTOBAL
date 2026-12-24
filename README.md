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

## Pruebas
Importar en Postman las colecciones de la carpeta `postman` y ejecutarlas con **Run collection**. Para la de fotos, copiar antes `postman/archivos` a la carpeta de archivos de Postman (`Postman/files`, en la carpeta del usuario).
