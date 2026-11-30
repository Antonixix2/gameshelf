package com.gameshelf.service;

import com.gameshelf.model.Game;

import java.util.List;

/**
 * Lógica de negocio del catálogo de juegos.
 * Responsabilidad: consultar juegos y aplicar las reglas del catálogo.
 */
public interface GameService {

    List<Game> findAll();

    List<Game> search(String texto);

    Game findById(Long id);
}
