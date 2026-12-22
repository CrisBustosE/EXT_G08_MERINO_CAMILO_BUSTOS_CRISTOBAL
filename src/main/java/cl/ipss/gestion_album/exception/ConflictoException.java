package cl.ipss.gestion_album.exception;

/**
 * Se lanza cuando la operación choca con el estado actual de los datos
 * (ej: lámina con un número
 * ya registrado en el mismo álbum).
 * El ManejadorGlobalErrores la convierte en una respuesta 409 Conflict.
 */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}