package cl.ipss.gestion_album.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import cl.ipss.gestion_album.dto.FaltantesResponse;
import cl.ipss.gestion_album.dto.LaminaLoteRequest;
import cl.ipss.gestion_album.dto.LaminaRequest;
import cl.ipss.gestion_album.dto.LaminaResponse;
import cl.ipss.gestion_album.dto.RepetidasResponse;
import cl.ipss.gestion_album.service.LaminaService;
import jakarta.validation.Valid;

/**
 * Endpoints CRUD de las láminas de un álbum. Solo recibe la petición y arma la respuesta HTTP;
 * las reglas de negocio están en LaminaService.
 */
@RestController
@RequestMapping("/api/albumes/{albumId}/laminas")
public class LaminaController {

    private final LaminaService laminaService;

    public LaminaController(LaminaService laminaService) {
        this.laminaService = laminaService;
    }

    /** POST /api/albumes/{albumId}/laminas: crea una lámina y responde 201 con su URL en el header Location. */
    @PostMapping
    public ResponseEntity<LaminaResponse> crear(@PathVariable Long albumId, 
                                    @Valid @RequestBody LaminaRequest datos) {
        LaminaResponse creada = laminaService.crear(albumId, datos);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creada.id())
                .toUri();
        return ResponseEntity.created(ubicacion).body(creada);
    }
    /** POST .../laminas/lote: carga una lista de láminas (todo o nada) y responde 201. */
    @PostMapping("/lote")
    public ResponseEntity<List<LaminaResponse>> crearLote(@PathVariable Long albumId,
                                    @Valid @RequestBody LaminaLoteRequest datos){
        List<LaminaResponse> creadas = laminaService.crearLote(albumId,datos.laminas());
        return ResponseEntity.status(HttpStatus.CREATED).body(creadas);                                        
    }
    /** GET .../laminas/faltantes: números que faltan para completar el álbum. */
    @GetMapping("/faltantes")
    public FaltantesResponse faltantes (@PathVariable Long albumId){
        return laminaService.faltantes(albumId);
    }
    /** GET .../laminas/repetidas: láminas repetidas y cuántas sobran de cada una. */
    @GetMapping("/repetidas")
    public RepetidasResponse repetidas (@PathVariable Long albumId){
        return laminaService.repetidas(albumId);
    }
    

    /** GET /api/albumes/{albumId}/laminas: lista las láminas del álbum. */
    @GetMapping
    public List<LaminaResponse> listar(@PathVariable Long albumId) {
        return laminaService.listar(albumId);
    }

    /** GET /api/albumes/{albumId}/laminas/{id}: devuelve una lámina. */
    @GetMapping("/{id}")
    public LaminaResponse obtener(@PathVariable Long albumId, @PathVariable Long id) {
        return laminaService.obtener(albumId, id);
    }

    /** PUT /api/albumes/{albumId}/laminas/{id}: reemplaza los datos de una lámina. */
    @PutMapping("/{id}")
    public LaminaResponse actualizar(@PathVariable Long albumId, @PathVariable Long id,
            @Valid @RequestBody LaminaRequest datos) {
        return laminaService.actualizar(albumId, id, datos);
    }

    /** DELETE /api/albumes/{albumId}/laminas/{id}: elimina una lámina y responde 204 sin cuerpo. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long albumId, @PathVariable Long id) {
        laminaService.eliminar(albumId, id);
        return ResponseEntity.noContent().build();
    }

}
