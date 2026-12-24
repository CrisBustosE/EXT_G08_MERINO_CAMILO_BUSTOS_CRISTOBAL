package cl.ipss.gestion_album.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.ipss.gestion_album.model.HistorialCambio;

/** Repositorio del historial: acceso a la tabla historial_cambio. */
@Repository
public interface HistorialCambioRepository extends JpaRepository<HistorialCambio, Long> {
}
