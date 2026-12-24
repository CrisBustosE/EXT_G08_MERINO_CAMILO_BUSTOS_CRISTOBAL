package cl.ipss.gestion_album.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Datos que envía el cliente para crear o actualizar una lámina.
 * No incluye id, álbum ni fechas de auditoría: el álbum va en la URL y el resto lo asigna el sistema.
 */
public record LaminaRequest (
    @NotNull(message = "El número es obligatorio.")
    @Min(value = 1, message = "El número debe ser mayor a 0.")
    Integer numero,

    @NotBlank(message = "El nombre de la lámina es obligatorio.")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres.")
    String nombre,

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 0, message = "La cantidad no puede ser negativa")
    Integer cantidad
) {
    
}
