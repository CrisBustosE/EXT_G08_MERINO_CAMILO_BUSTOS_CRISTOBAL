package cl.ipss.gestion_album.dto;

import java.time.LocalDateTime;

import cl.ipss.gestion_album.model.AccionHistorial;
import cl.ipss.gestion_album.model.HistorialCambio;
import cl.ipss.gestion_album.model.TipoEntidad;

/** Respuesta que ve el cliente al consultar el historial de cambios. */
public record HistorialResponse(
        Long id,
        TipoEntidad entidad,
        Long entidadId,
        AccionHistorial accion,
        String detalle,
        LocalDateTime fecha) {

    /** Convierte un HistorialCambio (entidad) en su respuesta. */
    public static HistorialResponse desde(HistorialCambio cambio) {
        return new HistorialResponse(
                cambio.getId(),
                cambio.getEntidad(),
                cambio.getEntidadId(),
                cambio.getAccion(),
                cambio.getDetalle(),
                cambio.getFecha());
    }
}
