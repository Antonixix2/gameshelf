package com.gameshelf.dto;

/**
 * Criterios de búsqueda, filtro, orden y paginación del listado de juegos del panel de administración.
 *
 * @param texto      busca en título y desarrollador (vacío = sin filtro)
 * @param genreId    solo juegos de ese género (null = todos)
 * @param plataforma solo juegos de esa plataforma (vacío = todas)
 * @param sort       campo por el que ordenar
 * @param asc        true = ascendente, false = descendente
 * @param page       número de página, empezando en 0
 * @param size       registros por página
 */
public record GameSearchCriteria(
        String texto,
        Long genreId,
        String plataforma,
        String sort,
        boolean asc,
        int page,
        int size) {
}
