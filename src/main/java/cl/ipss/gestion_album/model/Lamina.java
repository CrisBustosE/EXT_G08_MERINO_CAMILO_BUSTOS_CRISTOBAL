package cl.ipss.gestion_album.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Lámina de un álbum: su número, nombre, cuántas copias se tienen y una foto opcional.
 * El número no se repite dentro del mismo álbum (restricción uk_lamina_album_numero).
 * Extiende Auditable, por lo que guarda la fecha de creación y de última modificación.
 */
@Entity
@Table(name = "lamina", uniqueConstraints = @UniqueConstraint(
        name = "uk_lamina_album_numero", columnNames = {"album_id", "numero"}))
@Getter
@Setter
@NoArgsConstructor
public class Lamina extends Auditable {

    // Identificador único. Lo asigna la base de datos (autoincremental), no el usuario.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Posición de la lámina dentro del álbum (desde 1).
    @NotNull (message = "El número es obligatorio.")
    @Min(value = 1, message = "El número debe ser mayor a 0.")
    @Column(nullable = false)
    private Integer numero;

    @NotBlank(message = "El nombre de la lámina es obligatorio.")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres.")
    @Column(nullable = false, length = 100)
    private String nombre;

    // Copias que se tienen: 0 = faltante, 1 = en el álbum, más de 1 = repetida (cantidad - 1).
    @NotNull(message = "La cantidad es obligatoria.")
    @Min(value = 0, message = "La cantidad no puede ser negativa.")
    @Column(nullable = false)
    private Integer cantidad;

    // Muchas láminas pertenecen a un álbum. LAZY: el álbum se consulta solo cuando se usa.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "album_id", nullable = false, foreignKey = @ForeignKey(name = "fk_lamina_album"))
    private Album album;

    // Foto opcional. Se guarda, actualiza y elimina junto con la lámina (cascade y orphanRemoval).
    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "foto_id")
    private FotoLamina foto;
}
