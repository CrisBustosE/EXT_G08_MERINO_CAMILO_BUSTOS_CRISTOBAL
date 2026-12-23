package cl.ipss.gestion_album.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Archivo de la foto de una lámina. Está en una tabla aparte (foto_lamina) para que
 * los bytes de la imagen no viajen en cada consulta de láminas.
 * Extiende Auditable, por lo que guarda la fecha de creación y de última modificación.
 */
@Entity
@Table(name = "foto_lamina")
@Getter
@Setter
@NoArgsConstructor
public class FotoLamina extends Auditable {

    // Identificador único. Lo asigna la base de datos (autoincremental), no el usuario.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Bytes de la imagen. @Lob la guarda como binario grande; length permite hasta 5 MB,
    // el mismo límite de spring.servlet.multipart.max-file-size.
    @NotNull(message = "El contenido de la foto es obligatorio.")
    @Lob
    @Column(nullable = false, length = 5 * 1024 * 1024)
    private byte[] contenido;

    @NotBlank(message = "El tipo de contenido es obligatorio.")
    @Column(name = "tipo_contenido", nullable = false, length = 50)
    private String tipoContenido; // image/jpeg o image/png
}
