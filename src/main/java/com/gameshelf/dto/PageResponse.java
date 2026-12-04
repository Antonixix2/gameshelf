package com.gameshelf.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Página de resultados en formato JSON estable (contenido + datos de paginación).
 * Se usa en lugar de serializar directamente Page de Spring, cuyo formato JSON no está garantizado.
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages) {

    public static <T> PageResponse<T> of(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
