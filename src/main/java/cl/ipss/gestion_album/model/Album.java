package cl.ipss.gestion_album.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Álbum de la colección: sus datos generales y cuántas láminas lo componen.
 * Extiende Auditable, por lo que guarda la fecha de creación y de última modificación.
 */
@Entity
@Table(name = "album")
@Getter
@Setter
@NoArgsConstructor
public class Album extends Auditable{

    // Identificador único. Lo asigna la base de datos (autoincremental), no el usuario.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Las anotaciones de validación (@NotBlank, @Size, @Min, etc.) se revisan al recibir los datos
    // con @Valid y también antes de guardar. Si no se cumplen, la API responde 400 (datos inválidos).
    // @Column define cómo queda la columna en la base de datos; unique evita duplicados.
    @NotBlank(message = "El nombre del álbum es obligatorio.")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres.")
    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    // Opcional: URL de la imagen del álbum.
    @Size(max = 500, message = "La URL de la imagen no puede superar 500 caracteres.")
    @Column(length = 500)
    private String imagen;

    @NotNull(message = "La fecha de lanzamiento es obligatoria.")
    @Column(name = "fecha_lanzamiento", nullable = false)
    private LocalDate fechaLanzamiento;

    // EnumType.STRING guarda el nombre (ej: "CARTA"), así no se rompe si cambia el orden del enum.
    @NotNull(message = "El tipo de láminas es obligatorio.")
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_laminas", nullable = false, length = 20)
    private TipoLaminas tipoLaminas;

    // Cantidad de láminas que tiene el álbum completo (entre 1 y 1000).
    @NotNull(message = "El total de láminas es obligatorio.")
    @Min(value = 1, message = "El álbum debe tener al menos 1 lámina.")
    @Max(value = 1000, message = "El álbum no puede tener más de 1000 láminas.")
    @Column(name = "total_laminas", nullable = false)
    private Integer totalLaminas;

    
}
