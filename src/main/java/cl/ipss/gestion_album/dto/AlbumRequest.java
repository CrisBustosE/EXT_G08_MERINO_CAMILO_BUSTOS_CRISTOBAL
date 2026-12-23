package cl.ipss.gestion_album.dto;

import java.time.LocalDate;

import cl.ipss.gestion_album.model.TipoLaminas;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos que envía el cliente para crear o actualizar un álbum.
 * No incluye id ni fechas de auditoría, porque esos valores los asigna el sistema.
 */
public record AlbumRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String nombre,

        @Size(max = 500, message = "La URL de la imagen no puede superar 500 caracteres")
        @Pattern(regexp = "https?://\\S+", message = "La imagen debe ser una URL que comience con http:// o https://")
        String imagen,

        @NotNull(message = "La fecha de lanzamiento es obligatoria")
        LocalDate fechaLanzamiento,

        @NotNull(message = "El tipo de láminas es obligatorio")
        TipoLaminas tipoLaminas,

        @NotNull(message = "El total de láminas es obligatorio")
        @Min(value = 1, message = "El total de láminas debe ser mayor o igual a 1")
        @Max(value = 1000, message = "El total de láminas debe ser menor o igual a 1000")
        Integer totalLaminas) {

    /**
     * Limpia los textos al recibirlos, antes de que se revisen las validaciones.
     * La imagen es opcional: si llega vacía, se guarda como null.
     */
    public AlbumRequest {
        nombre = (nombre == null) ? null : nombre.strip();
        imagen = (imagen == null || imagen.isBlank()) ? null : imagen.strip();
    }
}
