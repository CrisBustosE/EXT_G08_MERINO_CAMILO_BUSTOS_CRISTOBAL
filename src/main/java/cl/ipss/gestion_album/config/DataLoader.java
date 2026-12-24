package cl.ipss.gestion_album.config;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import cl.ipss.gestion_album.model.Album;
import cl.ipss.gestion_album.model.Lamina;
import cl.ipss.gestion_album.model.TipoLaminas;
import cl.ipss.gestion_album.repository.AlbumRepository;
import cl.ipss.gestion_album.repository.LaminaRepository;

/**
 * Carga datos de prueba al levantar la aplicación.
 * Solo inserta si no hay álbumes, así no se duplican datos en cada reinicio.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final AlbumRepository albumRepository;
    private final LaminaRepository laminaRepository;

    public DataLoader(AlbumRepository albumRepository, LaminaRepository laminaRepository) {
        this.albumRepository = albumRepository;
        this.laminaRepository = laminaRepository;
    }

    /**
     * Se ejecuta una vez al iniciar la aplicación.
     * Todo corre en una sola transacción: si falla un insert, no queda nada a medias.
     */
    @Override
    @Transactional
    public void run(String... args) {
        if (albumRepository.count() > 0) {
            log.info("DataLoader: la base ya tiene datos, no se cargan datos de prueba.");
            return;
        }

        // Álbum incompleto. Faltantes: 3 (cantidad 0), 7, 9 y 10. Repetidas: 2 (sobran 2) y 5 (sobra 1)
        Album fauna = albumRepository.save(
                album("Fauna de Chile", LocalDate.of(2026, 3, 2), TipoLaminas.AUTOADHESIVA, 10));
        laminaRepository.saveAll(List.of(
                lamina(fauna, 1, "Huemul", 1),
                lamina(fauna, 2, "Cóndor", 3),
                lamina(fauna, 3, "Puma", 0),
                lamina(fauna, 4, "Pudú", 1),
                lamina(fauna, 5, "Zorro culpeo", 2),
                lamina(fauna, 6, "Guanaco", 1),
                lamina(fauna, 8, "Pingüino de Humboldt", 1)));

        // Álbum completo: no tiene faltantes ni repetidas
        Album sistemaSolar = albumRepository.save(
                album("Sistema Solar", LocalDate.of(2025, 8, 15), TipoLaminas.HOLOGRAFICA, 4));
        laminaRepository.saveAll(List.of(
                lamina(sistemaSolar, 1, "Mercurio", 1),
                lamina(sistemaSolar, 2, "Venus", 1),
                lamina(sistemaSolar, 3, "Tierra", 1),
                lamina(sistemaSolar, 4, "Marte", 1)));

        log.info("DataLoader: se cargaron 2 álbumes y 11 láminas de prueba.");
    }

    // ---------- Métodos auxiliares (evitan repetir los setters) ----------

    private Album album(String nombre, LocalDate fechaLanzamiento, TipoLaminas tipoLaminas, int totalLaminas) {
        Album a = new Album();
        a.setNombre(nombre);
        a.setFechaLanzamiento(fechaLanzamiento);
        a.setTipoLaminas(tipoLaminas);
        a.setTotalLaminas(totalLaminas);
        return a;
    }

    private Lamina lamina(Album album, int numero, String nombre, int cantidad) {
        Lamina l = new Lamina();
        l.setAlbum(album);
        l.setNumero(numero);
        l.setNombre(nombre);
        l.setCantidad(cantidad);
        return l;
    }
}
