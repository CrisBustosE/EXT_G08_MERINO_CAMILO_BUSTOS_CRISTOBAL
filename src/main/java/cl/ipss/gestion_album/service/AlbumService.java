package cl.ipss.gestion_album.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.ipss.gestion_album.dto.AlbumRequest;
import cl.ipss.gestion_album.dto.AlbumResponse;
import cl.ipss.gestion_album.exception.ConflictoException;
import cl.ipss.gestion_album.exception.RecursoNoEncontradoException;
import cl.ipss.gestion_album.model.Album;
import cl.ipss.gestion_album.repository.AlbumRepository;
import cl.ipss.gestion_album.repository.FotoLaminaRepository;
import cl.ipss.gestion_album.repository.LaminaRepository;

/**
 * Lógica de negocio de los álbumes: crear, listar, consultar, actualizar y eliminar.
 * Los errores se informan con las excepciones del paquete exception.
 */
@Service
public class AlbumService {

    private final AlbumRepository albumRepository;
    private final LaminaRepository laminaRepository;
    private final FotoLaminaRepository fotoLaminaRepository;

    public AlbumService(AlbumRepository albumRepository, LaminaRepository laminaRepository,
                        FotoLaminaRepository fotoLaminaRepository) {
        this.albumRepository = albumRepository;
        this.laminaRepository = laminaRepository;
        this.fotoLaminaRepository = fotoLaminaRepository;
    }

    /** Crea un álbum. Responde 409 si ya existe otro con el mismo nombre. */
    @Transactional
    public AlbumResponse crear(AlbumRequest request) {
        if (albumRepository.existsByNombreIgnoreCase(request.nombre())) {
            throw nombreRepetido(request.nombre());
        }

        Album album = new Album();
        copiarDatos(request, album);
        return AlbumResponse.desde(albumRepository.save(album));
    }

    /** Lista todos los álbumes, ordenados por id. */
    @Transactional(readOnly = true)
    public List<AlbumResponse> listar() {
        return albumRepository.findAll(Sort.by("id"))
                .stream()
                .map(AlbumResponse::desde)
                .toList();
    }

    /** Devuelve un álbum por id. */
    @Transactional(readOnly = true)
    public AlbumResponse obtenerPorId(Long id) {
        return AlbumResponse.desde(buscarAlbum(id));
    }

    /**
     * Reemplaza los datos de un álbum. Responde 409 si el nombre lo usa otro álbum o si el
     * nuevo total dejaría fuera de rango a láminas ya registradas.
     */
    @Transactional
    public AlbumResponse actualizar(Long id, AlbumRequest request) {
        Album album = buscarAlbum(id);

        if (albumRepository.existsByNombreIgnoreCaseAndIdNot(request.nombre(), id)) {
            throw nombreRepetido(request.nombre());
        }
        if (laminaRepository.existsByAlbumIdAndNumeroGreaterThan(id, request.totalLaminas())) {
            throw new ConflictoException("No se puede dejar el total en " + request.totalLaminas()
                    + ": el álbum tiene láminas registradas con un número mayor");
        }

        copiarDatos(request, album);
        // saveAndFlush ejecuta el UPDATE de inmediato, así la respuesta trae el modificadoEn nuevo
        return AlbumResponse.desde(albumRepository.saveAndFlush(album));
    }

    /**
     * Elimina un álbum junto con sus láminas y fotos. Todo ocurre en la misma transacción:
     * si algo falla, no se borra nada. Se borra por consulta para no cargar las imágenes en memoria.
     */
    @Transactional
    public void eliminar(Long id) {
        Album album = buscarAlbum(id);
        // Los ids se leen antes, porque al borrar las láminas se pierde qué fotos eran del álbum
        List<Long> fotoIds = laminaRepository.findFotoIdsByAlbumId(id);

        // El orden respeta las claves foráneas: la lámina apunta a su álbum y a su foto
        laminaRepository.deleteByAlbumId(id);
        fotoLaminaRepository.deleteAllByIdInBatch(fotoIds);
        albumRepository.delete(album);
    }

    // ---------- Métodos auxiliares ----------

    /** Busca la entidad o lanza un 404 si no existe. */
    private Album buscarAlbum(Long id) {
        return albumRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un álbum con id " + id));
    }

    /** Copia los datos recibidos a la entidad (sirve para crear y para actualizar). */
    private void copiarDatos(AlbumRequest request, Album album) {
        album.setNombre(request.nombre());
        album.setImagen(request.imagen());
        album.setFechaLanzamiento(request.fechaLanzamiento());
        album.setTipoLaminas(request.tipoLaminas());
        album.setTotalLaminas(request.totalLaminas());
    }

    private ConflictoException nombreRepetido(String nombre) {
        return new ConflictoException("Ya existe un álbum con el nombre '" + nombre + "'");
    }
}
