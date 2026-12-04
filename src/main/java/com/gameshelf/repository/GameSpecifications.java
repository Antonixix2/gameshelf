package com.gameshelf.repository;

import com.gameshelf.model.Game;
import com.gameshelf.model.Genre;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;

/**
 * Filtros reutilizables para consultar juegos (Specification de Spring Data JPA).
 * Responsabilidad: construir la cláusula WHERE solo con los filtros que el usuario ha rellenado.
 * Cada método devuelve null si el filtro está vacío, y Spring lo ignora al combinarlos.
 */
public final class GameSpecifications {

    private GameSpecifications() {
    }

    /** Título o desarrollador contienen el texto (sin distinguir mayúsculas). */
    public static Specification<Game> textoContiene(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String patron = "%" + texto.trim().toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("titulo")), patron),
                cb.like(cb.lower(root.get("desarrollador")), patron));
    }

    /** El juego pertenece al género indicado. */
    public static Specification<Game> tieneGenero(Long genreId) {
        if (genreId == null) {
            return null;
        }
        return (root, query, cb) -> {
            // distinct: un juego con varios géneros no debe salir repetido
            query.distinct(true);
            Join<Game, Genre> generos = root.join("generos");
            return cb.equal(generos.get("id"), genreId);
        };
    }

    /** La plataforma coincide exactamente (sin distinguir mayúsculas). */
    public static Specification<Game> plataformaEs(String plataforma) {
        if (plataforma == null || plataforma.isBlank()) {
            return null;
        }
        return (root, query, cb) -> cb.equal(cb.lower(root.get("plataforma")), plataforma.trim().toLowerCase());
    }
}
