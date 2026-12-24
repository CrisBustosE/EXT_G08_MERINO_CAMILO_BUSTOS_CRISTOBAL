package cl.ipss.gestion_album.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.ipss.gestion_album.dto.FaltantesResponse;
import cl.ipss.gestion_album.dto.LaminaRequest;
import cl.ipss.gestion_album.dto.LaminaResponse;
import cl.ipss.gestion_album.dto.RepetidasResponse;
import cl.ipss.gestion_album.exception.ConflictoException;
import cl.ipss.gestion_album.exception.DatosInvalidosException;
import cl.ipss.gestion_album.exception.RecursoNoEncontradoException;
import cl.ipss.gestion_album.model.AccionHistorial;
import cl.ipss.gestion_album.model.Album;
import cl.ipss.gestion_album.model.Lamina;
import cl.ipss.gestion_album.model.TipoEntidad;
import cl.ipss.gestion_album.repository.AlbumRepository;
import cl.ipss.gestion_album.repository.LaminaRepository;

/**
 * Lógica de negocio de las láminas de un álbum: crear, listar, consultar, actualizar y eliminar.
 * Los errores se informan con las excepciones del paquete exception.
 */
@Service
public class LaminaService {

    private final LaminaRepository laminaRepository;
    private final AlbumRepository albumRepository;
    private final HistorialService historialService;

    public LaminaService(LaminaRepository laminaRepository, AlbumRepository albumRepository,
                         HistorialService historialService){
        this.laminaRepository = laminaRepository;
        this.albumRepository = albumRepository;
        this.historialService = historialService;
    }

    /**
     * Agrega una lámina al álbum. Responde 404 si el álbum no existe, 400 si el número supera
     * el total del álbum y 409 si el número ya está usado.
     */
    @Transactional
    public LaminaResponse crear (Long albumId, LaminaRequest datos){
        Album album = buscarAlbum(albumId);
        validarRango(album, datos.numero());
        validarNumeroLibre(albumId, datos.numero());

        Lamina lamina = new Lamina();
        lamina.setAlbum(album);
        copiarDatos(datos,lamina);
        laminaRepository.save(lamina);
        historialService.registrar(TipoEntidad.LAMINA, lamina.getId(), AccionHistorial.CREAR, describir(lamina));
        return LaminaResponse.desde(lamina);
    }

    /** Lista las láminas de un álbum, ordenadas por número. */
    @Transactional(readOnly = true)
    public List<LaminaResponse> listar (Long albumId){
        buscarAlbum(albumId);
        return laminaRepository.findByAlbumIdOrderByNumeroAsc(albumId).stream()
                               .map(LaminaResponse::desde)
                               .toList();
    }

    /** Devuelve una lámina del álbum por id. */
    @Transactional(readOnly = true)
    public LaminaResponse obtener(Long albumId, Long id){
        buscarAlbum(albumId);
        return LaminaResponse.desde(buscarLamina(albumId,id));
    }

    /**
     * Reemplaza los datos de una lámina. Responde 400 si el número supera el total del álbum
     * y 409 si el nuevo número lo usa otra lámina.
     */
    @Transactional
    public LaminaResponse actualizar(Long albumId, Long id, LaminaRequest datos){
        Album album = buscarAlbum(albumId);
        Lamina lamina = buscarLamina(albumId,id);
        validarRango(album,datos.numero());
        if (!lamina.getNumero().equals(datos.numero())){
            validarNumeroLibre(albumId,datos.numero());
        }
        // Se comparan antes de copiar, porque después se pierden los valores anteriores
        List<String> cambios = compararDatos(lamina, datos);
        copiarDatos(datos,lamina);
        // saveAndflush: así la respuesta ya trae la nueva fecha de modificación.
        laminaRepository.saveAndFlush(lamina);

        if (!cambios.isEmpty()){
            historialService.registrar(TipoEntidad.LAMINA, id, AccionHistorial.MODIFICAR, String.join("; ", cambios));
        }
        return LaminaResponse.desde(lamina);
    }

    /** Elimina una lámina del álbum junto con su foto, si tiene. */
    @Transactional
    public void eliminar (Long albumId, Long id){
        buscarAlbum(albumId);
        Lamina lamina = buscarLamina(albumId, id);
        laminaRepository.delete(lamina);
        historialService.registrar(TipoEntidad.LAMINA, id, AccionHistorial.ELIMINAR, describir(lamina));
    }

    /**
     * Agrega una lista de láminas. Es todo o nada: si una falla (número fuera de rango,
     * repetido en la lista o ya registrado), no se guarda ninguna.
     */    
    @Transactional
    public List<LaminaResponse> crearLote(Long albumId, List<LaminaRequest> lista){
        Album album = buscarAlbum(albumId);
        Set<Integer> numerosDelLote = new HashSet<>();

        List<Lamina> nuevas = lista.stream().map(datos ->{
            validarRango(album, datos.numero());
            // add devuelve false si el número ya venía en la lista
            if (!numerosDelLote.add(datos.numero())){
                throw new ConflictoException("La lista repite el número: " + datos.numero() + ".");
            }
            validarNumeroLibre(albumId, datos.numero());

            Lamina lamina = new Lamina();
            lamina.setAlbum(album);
            copiarDatos(datos, lamina);
            return lamina;
        }).toList();

        List<Lamina> guardadas = laminaRepository.saveAll(nuevas);
        guardadas.forEach(lamina -> historialService.registrar(
                TipoEntidad.LAMINA, lamina.getId(), AccionHistorial.CREAR, describir(lamina)));
        return guardadas.stream()
                        .map(LaminaResponse::desde)
                        .toList();
    }
    /**
     * Calcula qué láminas faltan para completar el álbum. Una lámina falta si su número
     * (entre 1 y el total del álbum) no está registrado o está registrado con cantidad 0.
     *
     * <p>Como las no registradas no existen en la base de datos, no se pueden consultar
     * directamente. Se hace al revés: se obtienen las que sí se tienen y se descartan.
     *
     * <p>Ejemplo: álbum de 5 láminas, con la 1 (cantidad 1), la 3 (cantidad 2) y la 4
     * (cantidad 0). Las presentes son {1, 3} y las faltantes [2, 4, 5].
     *
     * @param albumId id del álbum
     * @return números faltantes en orden ascendente y cuántos son
     * @throws RecursoNoEncontradoException si el álbum no existe
     */
    @Transactional(readOnly = true)
    public FaltantesResponse faltantes (Long albumId){
        Album album = buscarAlbum(albumId);
        // Números que sí se tienen (cantidad > 0). Es un Set porque preguntar si contiene
        // un número es inmediato, sin recorrer toda la colección.
        Set<Integer> presentes = laminaRepository
                .findByAlbumIdAndCantidadGreaterThanOrderByNumeroAsc(albumId, 0).stream()
                .map(Lamina::getNumero)
                .collect(Collectors.toSet());
        // Recorre del 1 al total y deja los que no están en el Set.
        // boxed() convierte cada int en Integer, necesario para armar la List.
        List<Integer> faltantes = IntStream.rangeClosed(1,album.getTotalLaminas())
                .filter(numero -> !presentes.contains(numero))
                .boxed()
                .toList();
        return new FaltantesResponse(albumId, faltantes.size(), faltantes);
    }

    /**
     * Lista las láminas repetidas (cantidad mayor a 1) y cuántas copias sobran de cada una.
     * La primera copia va en el álbum, por lo que las repeticiones son cantidad - 1.
     *
     * <p>totalRepetidas es la suma de las copias sobrantes, no la cantidad de láminas distintas.
     * Ejemplo: la lámina 3 con cantidad 2 y la 7 con cantidad 4 dan repeticiones 1 y 3,
     * es decir, totalRepetidas = 4.
     *
     * @param albumId id del álbum
     * @return láminas repetidas ordenadas por número y el total de copias sobrantes
     * @throws RecursoNoEncontradoException si el álbum no existe
     */
    @Transactional(readOnly = true)
    public RepetidasResponse repetidas (Long albumId){
        buscarAlbum(albumId);
        // Trae solo las de cantidad > 1 y convierte cada entidad en un Repetida
        // (número, nombre y copias sobrantes).
        List<RepetidasResponse.Repetida> repetidas = laminaRepository
                .findByAlbumIdAndCantidadGreaterThanOrderByNumeroAsc(albumId,1).stream()
                .map(l -> new RepetidasResponse.Repetida(l.getNumero(), l.getNombre(), l.getCantidad() - 1))
                .toList();
        // Suma las repeticiones de todos los elementos de la lista.
        int total = repetidas.stream().mapToInt(RepetidasResponse.Repetida::repeticiones).sum();
        return new RepetidasResponse(albumId, total, repetidas);
    }

    // ---------- Métodos auxiliares ----------

    /** Busca el álbum o lanza un 404 si no existe. */
    private Album buscarAlbum(Long albumId){
        return albumRepository.findById(albumId)
                              .orElseThrow(()-> new RecursoNoEncontradoException("No existe un álbum con id: " + albumId));
    }

    /** Busca la lámina dentro del álbum o lanza un 404 si no existe o es de otro álbum. */
    private Lamina buscarLamina(Long albumId, Long id){
        return laminaRepository.findByIdAndAlbumId(id, albumId)
                               .orElseThrow(()-> new RecursoNoEncontradoException("No existe una lámina con id: " + id + " en el álbum con id: " + albumId));
    }

    /** Lanza un 400 si el número supera el total de láminas del álbum. */
    private void validarRango(Album album, Integer numero){
        if (numero > album.getTotalLaminas()){
            throw new DatosInvalidosException("El número de lámina debe estar entre 1 y " + album.getTotalLaminas() + ".");
        }
    }

    /** Lanza un 409 si el álbum ya tiene una lámina con ese número. */
    private void validarNumeroLibre(Long albumId, Integer numero){
        if (laminaRepository.existsByAlbumIdAndNumero(albumId, numero)){
            throw new ConflictoException("El álbum ya tiene una lámina con el número " + numero + ".");
        }
    }

    /** Copia los datos recibidos a la entidad (sirve para crear y para actualizar). */
    private void copiarDatos(LaminaRequest datos, Lamina lamina){
        lamina.setNumero(datos.numero());
        lamina.setNombre(datos.nombre().strip());
        lamina.setCantidad(datos.cantidad());
    }

    /** Datos de la lámina en una línea, para el historial. */
    private String describir(Lamina lamina){
        return "albumId: " + lamina.getAlbum().getId()
                + "; numero: " + lamina.getNumero()
                + "; nombre: " + lamina.getNombre()
                + "; cantidad: " + lamina.getCantidad();
    }

    /** Campos que cambian, con su valor anterior y el nuevo (ej: "cantidad: 1 -> 2"). */
    private List<String> compararDatos(Lamina lamina, LaminaRequest datos){
        List<String> cambios = new ArrayList<>();
        agregarCambio(cambios, "numero", lamina.getNumero(), datos.numero());
        agregarCambio(cambios, "nombre", lamina.getNombre(), datos.nombre().strip());
        agregarCambio(cambios, "cantidad", lamina.getCantidad(), datos.cantidad());
        return cambios;
    }

    private void agregarCambio(List<String> cambios, String campo, Object anterior, Object nuevo){
        if (!Objects.equals(anterior, nuevo)){
            cambios.add(campo + ": " + anterior + " -> " + nuevo);
        }
    }
}
