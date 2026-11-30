package com.gameshelf.service;

import com.gameshelf.model.GameStatus;
import com.gameshelf.model.LibraryEntry;

import java.util.List;

/**
 * Lógica de negocio de la biblioteca personal.
 * Responsabilidad: añadir y quitar juegos, cambiar su estado y marcar favoritos,
 * comprobando que un juego no se repite en la biblioteca de un usuario.
 */
public interface LibraryService {

    List<LibraryEntry> findByUsername(String username);

    List<LibraryEntry> findFavoritesByUsername(String username);

    LibraryEntry addGame(String username, Long gameId);

    void changeStatus(String username, Long entryId, GameStatus estado);

    void toggleFavorite(String username, Long entryId);

    void remove(String username, Long entryId);
}
