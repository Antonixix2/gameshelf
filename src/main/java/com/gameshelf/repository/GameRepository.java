package com.gameshelf.repository;

import com.gameshelf.model.Game;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio de Game (capa de persistencia).
 * Responsabilidad: Acceso a la tabla games: listados, búsqueda por título y filtro por género.
 * Spring Data JPA genera la implementación a partir del nombre de los métodos.
 */
public interface GameRepository extends JpaRepository<Game, Long> {

List<Game> findByTituloContainingIgnoreCase(String titulo);

List<Game> findByGenerosId(Long genreId);
}
