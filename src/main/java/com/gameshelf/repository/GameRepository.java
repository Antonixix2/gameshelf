package com.gameshelf.repository;

import com.gameshelf.model.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Repositorio de Game (capa de persistencia).
 * Responsabilidad: acceso a la tabla games: listados, búsqueda por título y filtro por género.
 * Spring Data JPA genera la implementación a partir del nombre de los métodos.
 * JpaSpecificationExecutor permite combinar filtros opcionales con paginación (ver GameSpecifications).
 */
public interface GameRepository extends JpaRepository<Game, Long>, JpaSpecificationExecutor<Game> {

    List<Game> findByTituloContainingIgnoreCase(String titulo);

    List<Game> findByGenerosId(Long genreId);

    boolean existsByTituloIgnoreCaseAndPlataformaIgnoreCase(String titulo, String plataforma);

    boolean existsByTituloIgnoreCaseAndPlataformaIgnoreCaseAndIdNot(String titulo, String plataforma, Long id);

    /** Plataformas distintas que hay en el catálogo, para el filtro de la pantalla de gestión. */
    @Query("select distinct g.plataforma from Game g where g.plataforma is not null order by g.plataforma")
    List<String> findDistinctPlataformas();
}
