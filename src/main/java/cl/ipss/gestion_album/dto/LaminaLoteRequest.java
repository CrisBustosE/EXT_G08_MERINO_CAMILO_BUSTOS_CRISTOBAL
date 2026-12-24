package cl.ipss.gestion_album.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Lista de láminas para cargar de una sola vez (entre 1 y 100). */
public record LaminaLoteRequest(
    @NotEmpty(message = "Debes enviar al menos una lámina.")
    @Size(max = 100, message = "No se pueden enviar más de 100 láminas por carga.")
    List<@NotNull (message = "La lista no puede tener elementos vacíos.") @Valid LaminaRequest> laminas
) {

}
