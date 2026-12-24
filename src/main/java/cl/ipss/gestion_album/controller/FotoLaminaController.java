package cl.ipss.gestion_album.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import cl.ipss.gestion_album.dto.FotoArchivo;
import cl.ipss.gestion_album.service.FotoLaminaService;

/**
 * Endpoints de la foto opcional de una lámina. Las reglas están en FotoLaminaService.
 */
@RestController
@RequestMapping("/api/albumes/{albumId}/laminas/{id}/foto")
public class FotoLaminaController {

    private final FotoLaminaService fotoLaminaService;

    public FotoLaminaController(FotoLaminaService fotoLaminaService) {
        this.fotoLaminaService = fotoLaminaService;
    }

    /** PUT: guarda o reemplaza la foto. Recibe un form-data con el archivo en el campo "foto" y responde 204. */
    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> guardar(@PathVariable Long albumId, @PathVariable Long id,
                                        @RequestParam("foto") MultipartFile foto) {
        fotoLaminaService.guardar(albumId, id, foto);
        return ResponseEntity.noContent().build();
    }

    /** GET: devuelve la imagen, con su tipo en el header Content-Type. */
    @GetMapping
    public ResponseEntity<byte[]> obtener(@PathVariable Long albumId, @PathVariable Long id) {
        FotoArchivo foto = fotoLaminaService.obtener(albumId, id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(foto.tipoContenido()))
                .body(foto.contenido());
    }
}
