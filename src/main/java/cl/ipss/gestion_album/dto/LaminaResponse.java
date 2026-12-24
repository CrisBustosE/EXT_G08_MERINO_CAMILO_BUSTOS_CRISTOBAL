package cl.ipss.gestion_album.dto;

import java.time.LocalDateTime;

import cl.ipss.gestion_album.model.Lamina;

/**
 * Respuesta que ve el cliente al consultar una lámina.
 * tieneFoto indica si hay una foto guardada, sin enviar sus bytes.
 * Incluye las fechas de auditoría (creadoEn y modificadoEn).
 */
public record LaminaResponse(
    Long id,
    Integer numero,
    String nombre,
    Integer cantidad,
    Long albumId,
    boolean tieneFoto,
    LocalDateTime creadoEn,
    LocalDateTime modificadoEn
) {
    /** Convierte una Lamina (entidad) en su respuesta. */
    public static LaminaResponse desde (Lamina lamina){
        return new LaminaResponse(
                lamina.getId(),
                lamina.getNumero(),
                lamina.getNombre(),
                lamina.getCantidad(),
                lamina.getAlbum().getId(),
                lamina.getFoto() != null,
                lamina.getCreadoEn(),
                lamina.getModificadoEn());
    }
}
