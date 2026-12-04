package com.gameshelf.service;

import com.gameshelf.dto.GameForm;
import com.gameshelf.dto.GameResponse;
import com.gameshelf.dto.GameSearchCriteria;
import com.gameshelf.model.Game;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Lógica de negocio del catálogo de juegos.
 * Responsabilidad: consultar juegos, aplicar las reglas del catálogo y las operaciones CRUD
 * del panel de administración.
 */
public interface GameService {

    List<Game> findAll();

    List<Game> search(String texto);

    Game findById(Long id);

    // --- Panel de administración (CRUD) ---

    /** Listado con búsqueda, filtros, orden y paginación. */
    Page<GameResponse> search(GameSearchCriteria criteria);

    GameResponse findResponseById(Long id);

    /** Plataformas que existen en el catálogo (para el filtro). */
    List<String> findPlataformas();

    GameResponse create(GameForm form);

    GameResponse update(Long id, GameForm form);

    /** Borra el juego junto con sus entradas de biblioteca y sus valoraciones. */
    void delete(Long id);
}
