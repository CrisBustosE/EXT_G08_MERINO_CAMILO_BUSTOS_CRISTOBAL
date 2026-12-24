package cl.ipss.gestion_album.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Un cambio hecho sobre un álbum o una lámina: qué se hizo, sobre qué registro y cuándo.
 * Sus columnas no se actualizan (updatable = false), porque el historial no se modifica.
 * No tiene clave foránea al registro, para conservar el historial aunque este se elimine.
 */
@Entity
@Table(name = "historial_cambio")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
public class HistorialCambio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tipo de registro que cambió: ALBUM o LAMINA
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private TipoEntidad entidad;

    // Id del registro que cambió
    @Column(name = "entidad_id", nullable = false, updatable = false)
    private Long entidadId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private AccionHistorial accion;

    // Datos del cambio. Ej: "totalLaminas: 20 -> 30"
    @Column(nullable = false, updatable = false, length = 2000)
    private String detalle;

    // Fecha y hora del cambio. La asigna Spring al guardar.
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime fecha;
}
