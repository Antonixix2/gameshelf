package com.gameshelf.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * Datos de un juego que devuelve la API REST del panel de administración.
 * Responsabilidad: enviar al navegador solo lo que la pantalla necesita, sin exponer la entidad JPA.
 */
public record GameResponse(
        Long id,
        String titulo,
        String descripcion,
        String desarrollador,
        LocalDate fechaLanzamiento,
        String plataforma,
        String portadaUrl,
        List<GenreResponse> generos) {

    /** Género resumido (id y nombre) dentro de un GameResponse. */
    public record GenreResponse(Long id, String nombre) {
    }
}
