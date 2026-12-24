package cl.ipss.gestion_album.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import cl.ipss.gestion_album.model.Album;
import cl.ipss.gestion_album.model.TipoLaminas;

/**
 * Respuesta que ve el cliente al consultar un álbum.
 * Incluye las fechas de auditoría (creadoEn y modificadoEn).
 */
public record AlbumResponse(
        Long id,
        String nombre,
        String imagen,
        LocalDate fechaLanzamiento,
        TipoLaminas tipoLaminas,
        Integer totalLaminas,
        LocalDateTime creadoEn,
        LocalDateTime modificadoEn) {

    /** Convierte un Album (entidad) en su respuesta. */
    public static AlbumResponse desde(Album album) {
        return new AlbumResponse(
                album.getId(),
                album.getNombre(),
                album.getImagen(),
                album.getFechaLanzamiento(),
                album.getTipoLaminas(),
                album.getTotalLaminas(),
                album.getCreadoEn(),
                album.getModificadoEn());
    }
}
