package com.gameshelf.service.impl;

import com.gameshelf.exception.GameNotFoundException;
import com.gameshelf.model.Game;
import com.gameshelf.repository.GameRepository;
import com.gameshelf.service.GameService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Implementación de GameService. Usa GameRepository para leer de la base de datos. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GameServiceImpl implements GameService {

    private final GameRepository gameRepository;

    @Override
    public List<Game> findAll() {
        return gameRepository.findAll();
    }

    @Override
    public List<Game> search(String texto) {
        if (texto == null || texto.isBlank()) {
            return findAll();
        }
        return gameRepository.findByTituloContainingIgnoreCase(texto.trim());
    }

    @Override
    public Game findById(Long id) {
        return gameRepository.findById(id).orElseThrow(() -> new GameNotFoundException(id));
    }

    // Pendiente (tarea 3.3 de la planificación): filtros por género y plataforma, orden y paginación.
}
