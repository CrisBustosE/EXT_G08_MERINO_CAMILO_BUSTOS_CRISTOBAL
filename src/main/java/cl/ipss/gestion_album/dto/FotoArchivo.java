package cl.ipss.gestion_album.dto;

/**
 * Foto lista para enviarla al cliente: los bytes de la imagen y su tipo (image/jpeg o image/png).
 */
public record FotoArchivo(byte[] contenido, String tipoContenido) {
}
