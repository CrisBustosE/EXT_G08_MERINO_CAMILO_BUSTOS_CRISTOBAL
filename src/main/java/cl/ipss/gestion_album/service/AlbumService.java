package cl.ipss.gestion_album.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.ipss.gestion_album.dto.AlbumRequest;
import cl.ipss.gestion_album.dto.AlbumResponse;
import cl.ipss.gestion_album.exception.ConflictoException;
import cl.ipss.gestion_album.exception.RecursoNoEncontradoException;
import cl.ipss.gestion_album.model.AccionHistorial;
import cl.ipss.gestion_album.model.Album;
import cl.ipss.gestion_album.model.Lamina;
import cl.ipss.gestion_album.model.TipoEntidad;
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
    private final HistorialService historialService;

    public AlbumService(AlbumRepository albumRepository, LaminaRepository laminaRepository,
                        FotoLaminaRepository fotoLaminaRepository, HistorialService historialService) {
        this.albumRepository = albumRepository;
        this.laminaRepository = laminaRepository;
        this.fotoLaminaRepository = fotoLaminaRepository;
        this.historialService = historialService;
    }

    /** Crea un álbum. Responde 409 si ya existe otro con el mismo nombre. */
    @Transactional
    public AlbumResponse crear(AlbumRequest request) {
        if (albumRepository.existsByNombreIgnoreCase(request.nombre())) {
            throw nombreRepetido(request.nombre());
        }

        Album album = new Album();
        copiarDatos(request, album);
        albumRepository.save(album);
        historialService.registrar(TipoEntidad.ALBUM, album.getId(), AccionHistorial.CREAR, describir(album));
        return AlbumResponse.desde(album);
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

        // Se comparan antes de copiar, porque después se pierden los valores anteriores
        List<String> cambios = compararDatos(album, request);
        copiarDatos(request, album);
        // saveAndFlush ejecuta el UPDATE de inmediato, así la respuesta trae el modificadoEn nuevo
        albumRepository.saveAndFlush(album);

        if (!cambios.isEmpty()) {
            historialService.registrar(TipoEntidad.ALBUM, id, AccionHistorial.MODIFICAR, String.join("; ", cambios));
        }
        return AlbumResponse.desde(album);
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

        // También se registran antes las láminas, mientras todavía se pueden leer sus datos
        laminaRepository.findByAlbumIdOrderByNumeroAsc(id).forEach(this::registrarLaminaEliminada);

        // El orden respeta las claves foráneas: la lámina apunta a su álbum y a su foto
        laminaRepository.deleteByAlbumId(id);
        fotoLaminaRepository.deleteAllByIdInBatch(fotoIds);
        albumRepository.delete(album);
        historialService.registrar(TipoEntidad.ALBUM, id, AccionHistorial.ELIMINAR, describir(album));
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

    /** Registra en el historial una lámina que se elimina junto con su álbum. */
    private void registrarLaminaEliminada(Lamina lamina) {
        historialService.registrar(TipoEntidad.LAMINA, lamina.getId(), AccionHistorial.ELIMINAR,
                "eliminada junto con su álbum; numero: " + lamina.getNumero()
                        + "; nombre: " + lamina.getNombre()
                        + "; cantidad: " + lamina.getCantidad());
    }

    /** Datos del álbum en una línea, para el historial. */
    private String describir(Album album) {
        return "nombre: " + album.getNombre()
                + "; imagen: " + album.getImagen()
                + "; fechaLanzamiento: " + album.getFechaLanzamiento()
                + "; tipoLaminas: " + album.getTipoLaminas()
                + "; totalLaminas: " + album.getTotalLaminas();
    }

    /** Campos que cambian, con su valor anterior y el nuevo (ej: "totalLaminas: 20 -> 30"). */
    private List<String> compararDatos(Album album, AlbumRequest request) {
        List<String> cambios = new ArrayList<>();
        agregarCambio(cambios, "nombre", album.getNombre(), request.nombre());
        agregarCambio(cambios, "imagen", album.getImagen(), request.imagen());
        agregarCambio(cambios, "fechaLanzamiento", album.getFechaLanzamiento(), request.fechaLanzamiento());
        agregarCambio(cambios, "tipoLaminas", album.getTipoLaminas(), request.tipoLaminas());
        agregarCambio(cambios, "totalLaminas", album.getTotalLaminas(), request.totalLaminas());
        return cambios;
    }

    private void agregarCambio(List<String> cambios, String campo, Object anterior, Object nuevo) {
        if (!Objects.equals(anterior, nuevo)) {
            cambios.add(campo + ": " + anterior + " -> " + nuevo);
        }
    }

    private ConflictoException nombreRepetido(String nombre) {
        return new ConflictoException("Ya existe un álbum con el nombre '" + nombre + "'");
    }
}
