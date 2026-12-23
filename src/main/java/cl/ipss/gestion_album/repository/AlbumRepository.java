package cl.ipss.gestion_album.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.ipss.gestion_album.model.Album;

/**
 * Repositorio de álbumes: acceso a la tabla album.
 * JpaRepository ya trae findAll, findById, save y deleteById listos, sin escribir SQL.
 * No contiene reglas de negocio (eso va en el Service), solo acceso a datos.
 */
@Repository
public interface AlbumRepository extends JpaRepository<Album, Long> {

    /** Indica si ya existe un álbum con ese nombre, sin distinguir mayúsculas (para evitar duplicados). */
    boolean existsByNombreIgnoreCase(String nombreAlbum);

    /** Igual que el anterior, pero sin contar el álbum indicado (para poder actualizarlo sin cambiar su nombre). */
    boolean existsByNombreIgnoreCaseAndIdNot(String nombreAlbum, Long id);
}
