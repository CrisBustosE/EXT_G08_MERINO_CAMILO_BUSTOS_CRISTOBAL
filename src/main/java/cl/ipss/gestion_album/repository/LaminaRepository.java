package cl.ipss.gestion_album.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import cl.ipss.gestion_album.model.Lamina;

/**
 * Repositorio de láminas: acceso a la tabla lamina.
 * JpaRepository ya trae findAll, findById, save y deleteById listos, sin escribir SQL.
 * No contiene reglas de negocio (eso va en el Service), solo acceso a datos.
 */
@Repository
public interface LaminaRepository extends JpaRepository <Lamina, Long> {

    /** Láminas de un álbum, ordenadas por número. */
    List<Lamina> findByAlbumIdOrderByNumeroAsc(Long albumId);

    /** Busca una lámina por id dentro de un álbum. Devuelve Optional vacío si no existe o es de otro álbum. */
    Optional<Lamina> findByIdAndAlbumId(Long id, Long albumId);

    /** Indica si el álbum ya tiene una lámina con ese número (para evitar duplicados). */
    boolean existsByAlbumIdAndNumero(Long albumId, Integer numero);

    /** Indica si el álbum tiene láminas con número mayor al total indicado (quedarían fuera de rango). */
    boolean existsByAlbumIdAndNumeroGreaterThan(Long albumId, Integer totalLaminas);

    /** Láminas de un álbum con más copias que la cantidad indicada (con 1 entrega las repetidas). */
    List<Lamina> findByAlbumIdAndCantidadGreaterThanOrderByNumeroAsc (Long albumId, Integer cantidad);

    /** Ids de las fotos de un álbum, sin cargar las imágenes. */
    @Query("select l.foto.id from Lamina l where l.album.id = :albumId and l.foto is not null")
    List<Long> findFotoIdsByAlbumId(Long albumId);

    /**
     * Elimina todas las láminas de un álbum con una sola consulta, sin cargarlas en memoria.
     * No borra sus fotos (no aplica el cascade). Debe llamarse dentro de una transacción.
     * clearAutomatically hace que Hibernate olvide las láminas leídas antes, porque ya no existen.
     */
    @Modifying(clearAutomatically = true)
    @Query("delete from Lamina l where l.album.id = :albumId")
    void deleteByAlbumId(Long albumId);
}
