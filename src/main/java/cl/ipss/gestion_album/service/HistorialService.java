package cl.ipss.gestion_album.service;

import java.util.List;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import cl.ipss.gestion_album.dto.HistorialResponse;
import cl.ipss.gestion_album.model.AccionHistorial;
import cl.ipss.gestion_album.model.HistorialCambio;
import cl.ipss.gestion_album.model.TipoEntidad;
import cl.ipss.gestion_album.repository.HistorialCambioRepository;

/**
 * Registra y consulta el historial de cambios. Los demás servicios llaman a registrar()
 * cada vez que crean, modifican o eliminan un registro.
 */
@Service
public class HistorialService {

    private final HistorialCambioRepository historialRepository;

    public HistorialService(HistorialCambioRepository historialRepository) {
        this.historialRepository = historialRepository;
    }

    /**
     * Guarda un cambio en el historial. MANDATORY exige estar dentro de la transacción del
     * servicio que llama: el cambio y su registro se guardan juntos, o no se guarda ninguno.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void registrar(TipoEntidad entidad, Long entidadId, AccionHistorial accion, String detalle) {
        HistorialCambio cambio = new HistorialCambio();
        cambio.setEntidad(entidad);
        cambio.setEntidadId(entidadId);
        cambio.setAccion(accion);
        cambio.setDetalle(detalle);
        historialRepository.save(cambio);
    }

    /**
     * Lista los cambios, del más reciente al más antiguo. Los filtros son opcionales:
     * Example busca solo por los campos que tienen valor e ignora los que están en null.
     */
    @Transactional(readOnly = true)
    public List<HistorialResponse> listar(TipoEntidad entidad, Long entidadId) {
        HistorialCambio filtro = new HistorialCambio();
        filtro.setEntidad(entidad);
        filtro.setEntidadId(entidadId);

        return historialRepository.findAll(Example.of(filtro), Sort.by("id").descending())
                .stream()
                .map(HistorialResponse::desde)
                .toList();
    }
}
