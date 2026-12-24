package cl.ipss.gestion_album.dto;

import java.util.List;

/** Números de las láminas que faltan para completar un álbum. */
public record FaltantesResponse (Long albumId, int totalFaltantes, List<Integer> numeros) {

}
