package cl.ipss.gestion_album.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

/**
 * Clase base de auditoría: agrega a cada tabla hija la fecha de creación y de
 * última modificación. Spring Data JPA las completa solo (@EnableJpaAuditing).
 * No es una tabla propia (@MappedSuperclass): sus columnas van en cada entidad hija.
 */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
public abstract class Auditable {

    // Fecha y hora en que se creó el registro. Se asigna una vez y no se actualiza.
    @CreatedDate
    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    // Fecha y hora de la última modificación. Se actualiza en cada cambio.
    @LastModifiedDate
    @Column(name = "modificado_en")
    private LocalDateTime modificadoEn;
}

