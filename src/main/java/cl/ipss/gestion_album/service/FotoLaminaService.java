package cl.ipss.gestion_album.service;

import java.io.IOException;
import java.util.Arrays;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import cl.ipss.gestion_album.dto.FotoArchivo;
import cl.ipss.gestion_album.exception.DatosInvalidosException;
import cl.ipss.gestion_album.exception.RecursoNoEncontradoException;
import cl.ipss.gestion_album.model.AccionHistorial;
import cl.ipss.gestion_album.model.FotoLamina;
import cl.ipss.gestion_album.model.Lamina;
import cl.ipss.gestion_album.model.TipoEntidad;
import cl.ipss.gestion_album.repository.AlbumRepository;
import cl.ipss.gestion_album.repository.LaminaRepository;

/**
 * Lógica de negocio de la foto opcional de una lámina: guardarla (o reemplazarla) y consultarla.
 * El tamaño máximo lo controla spring.servlet.multipart.max-file-size (5 MB).
 */
@Service
public class FotoLaminaService {

    // Primeros bytes que identifican a cada formato de imagen
    private static final byte[] FIRMA_JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] FIRMA_PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};

    private final AlbumRepository albumRepository;
    private final LaminaRepository laminaRepository;
    private final HistorialService historialService;

    public FotoLaminaService(AlbumRepository albumRepository, LaminaRepository laminaRepository,
                             HistorialService historialService) {
        this.albumRepository = albumRepository;
        this.laminaRepository = laminaRepository;
        this.historialService = historialService;
    }

    /** Guarda la foto de una lámina. Si ya tenía una, la reemplaza. */
    @Transactional
    public void guardar(Long albumId, Long laminaId, MultipartFile archivo) {
        Lamina lamina = buscarLamina(albumId, laminaId);
        byte[] contenido = leer(archivo);
        String tipoContenido = detectarTipo(contenido);

        FotoLamina foto = lamina.getFoto();
        String detalle = "foto: reemplazada";
        if (foto == null) {
            foto = new FotoLamina();
            detalle = "foto: agregada";
        }
        foto.setContenido(contenido);
        foto.setTipoContenido(tipoContenido);

        // La foto se guarda junto con la lámina (cascade)
        lamina.setFoto(foto);
        laminaRepository.save(lamina);
        historialService.registrar(TipoEntidad.LAMINA, laminaId, AccionHistorial.MODIFICAR,
                detalle + " (" + tipoContenido + ")");
    }

    /** Devuelve la foto de una lámina. Responde 404 si la lámina no tiene. */
    @Transactional(readOnly = true)
    public FotoArchivo obtener(Long albumId, Long laminaId) {
        FotoLamina foto = buscarLamina(albumId, laminaId).getFoto();
        if (foto == null) {
            throw new RecursoNoEncontradoException("La lámina con id " + laminaId + " no tiene foto");
        }
        return new FotoArchivo(foto.getContenido(), foto.getTipoContenido());
    }

    // ---------- Métodos auxiliares ----------

    /** Busca la lámina dentro del álbum o lanza un 404 que indica cuál de los dos no existe. */
    private Lamina buscarLamina(Long albumId, Long laminaId) {
        if (!albumRepository.existsById(albumId)) {
            throw new RecursoNoEncontradoException("No existe un álbum con id " + albumId);
        }
        return laminaRepository.findByIdAndAlbumId(laminaId, albumId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una lámina con id " + laminaId + " en el álbum " + albumId));
    }

    private byte[] leer(MultipartFile archivo) {
        try {
            return archivo.getBytes();
        } catch (IOException ex) {
            throw new DatosInvalidosException("No se pudo leer la foto. Intente subirla nuevamente");
        }
    }

    /**
     * Reconoce el formato por los primeros bytes del archivo. No se usa la extensión ni el
     * Content-Type, porque los define el cliente (ej: un .txt renombrado a .jpg).
     */
    private String detectarTipo(byte[] contenido) {
        if (empiezaCon(contenido, FIRMA_JPG)) {
            return "image/jpeg";
        }
        if (empiezaCon(contenido, FIRMA_PNG)) {
            return "image/png";
        }
        throw new DatosInvalidosException("La foto debe ser JPG o PNG de hasta 5 MB");
    }

    private boolean empiezaCon(byte[] contenido, byte[] firma) {
        return contenido.length >= firma.length
                && Arrays.equals(contenido, 0, firma.length, firma, 0, firma.length);
    }
}
