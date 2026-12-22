package cl.ipss.gestion_album.exception;

/**
 * Se lanza cuando los datos recibidos no cumplen una regla de negocio
 * (ej: número de lámina fuera del rango del álbum).
 * El ManejadorGlobalErrores la convierte en una respuesta 400 Bad Request.
 */
public class DatosInvalidosException extends RuntimeException {

    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }
}