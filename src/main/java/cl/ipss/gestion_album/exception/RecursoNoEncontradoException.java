package cl.ipss.gestion_album.exception;


/**
 * Se lanza cuando se busca un registro que no existe (ej: álbum o
 * lámina con id inexistente).
 * El ManejadorGlobalErrores la convierte en una respuesta 404 Not Found.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}