package cl.ipss.gestion_album.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cl.ipss.gestion_album.dto.HistorialResponse;
import cl.ipss.gestion_album.model.TipoEntidad;
import cl.ipss.gestion_album.service.HistorialService;

/**
 * Consulta del historial de cambios. Es solo de lectura: los registros los crea el sistema.
 */
@RestController
@RequestMapping("/api/historial")
public class HistorialController {

    private final HistorialService historialService;

    public HistorialController(HistorialService historialService) {
        this.historialService = historialService;
    }

    /** GET /api/historial: lista los cambios. Filtros opcionales: ?entidad=ALBUM&entidadId=1 */
    @GetMapping
    public ResponseEntity<List<HistorialResponse>> listar(
            @RequestParam(required = false) TipoEntidad entidad,
            @RequestParam(required = false) Long entidadId) {
        return ResponseEntity.ok(historialService.listar(entidad, entidadId));
    }
}
