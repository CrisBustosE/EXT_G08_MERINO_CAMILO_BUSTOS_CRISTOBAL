package cl.ipss.gestion_album.controller;

import java.net.URI;
import java.util.List;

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

import cl.ipss.gestion_album.dto.AlbumRequest;
import cl.ipss.gestion_album.dto.AlbumResponse;
import cl.ipss.gestion_album.service.AlbumService;
import jakarta.validation.Valid;

/**
 * Endpoints CRUD de álbumes. Solo recibe la petición y arma la respuesta HTTP;
 * las reglas de negocio están en AlbumService.
 */
@RestController
@RequestMapping("/api/albumes")
public class AlbumController {

    private final AlbumService albumService;

    public AlbumController(AlbumService albumService) {
        this.albumService = albumService;
    }

    /** POST /api/albumes: crea un álbum y responde 201 con su URL en el header Location. */
    @PostMapping
    public ResponseEntity<AlbumResponse> crear(@Valid @RequestBody AlbumRequest request) {
        AlbumResponse creado = albumService.crear(request);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creado.id())
                .toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    /** GET /api/albumes: lista todos los álbumes. */
    @GetMapping
    public ResponseEntity<List<AlbumResponse>> listar() {
        return ResponseEntity.ok(albumService.listar());
    }

    /** GET /api/albumes/{id}: devuelve un álbum. */
    @GetMapping("/{id}")
    public ResponseEntity<AlbumResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(albumService.obtenerPorId(id));
    }

    /** PUT /api/albumes/{id}: reemplaza los datos de un álbum. */
    @PutMapping("/{id}")
    public ResponseEntity<AlbumResponse> actualizar(@PathVariable Long id,
                                                    @Valid @RequestBody AlbumRequest request) {
        return ResponseEntity.ok(albumService.actualizar(id, request));
    }

    /** DELETE /api/albumes/{id}: elimina un álbum con sus láminas y responde 204 sin cuerpo. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        albumService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
