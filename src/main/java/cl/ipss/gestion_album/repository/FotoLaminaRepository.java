package cl.ipss.gestion_album.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.ipss.gestion_album.model.FotoLamina;

/**
 * Repositorio de fotos: acceso a la tabla foto_lamina.
 * Se usa para borrar varias fotos por id sin cargar las imágenes en memoria.
 */
@Repository
public interface FotoLaminaRepository extends JpaRepository<FotoLamina, Long> {
}
