package cl.ipss.gestion_album.dto;

import java.util.List;

/** Láminas repetidas de un álbum y cuántas copias sobran de cada una. */
public record RepetidasResponse (Long albumId, int totalRepetidas, List<Repetida> laminas) {
    
    /** Una lámina repetida: repeticiones = cantidad - 1. */
    public record Repetida (Integer numero, String nombre, int repeticiones){

    }
}
