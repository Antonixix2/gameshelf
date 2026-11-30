package com.gameshelf.service.impl;

import com.gameshelf.model.GameStatus;
import com.gameshelf.model.LibraryEntry;
import com.gameshelf.model.User;
import com.gameshelf.repository.LibraryEntryRepository;
import com.gameshelf.service.LibraryService;
import com.gameshelf.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Implementación de LibraryService. Las operaciones de escritura se programan en la tarea 3.5. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LibraryServiceImpl implements LibraryService {

    private final LibraryEntryRepository libraryEntryRepository;
    private final UserService userService;

    @Override
    public List<LibraryEntry> findByUsername(String username) {
        User user = userService.findByUsername(username);
        return libraryEntryRepository.findByUserOrderByFechaAnadidoDesc(user);
    }

    @Override
    public List<LibraryEntry> findFavoritesByUsername(String username) {
        User user = userService.findByUsername(username);
        return libraryEntryRepository.findByUserAndFavoritoTrue(user);
    }

    @Override
    @Transactional
    public LibraryEntry addGame(String username, Long gameId) {
        throw new UnsupportedOperationException("Pendiente: tarea 3.5 de la planificación.");
    }

    @Override
    @Transactional
    public void changeStatus(String username, Long entryId, GameStatus estado) {
        throw new UnsupportedOperationException("Pendiente: tarea 3.5 de la planificación.");
    }

    @Override
    @Transactional
    public void toggleFavorite(String username, Long entryId) {
        throw new UnsupportedOperationException("Pendiente: tarea 3.6 de la planificación.");
    }

    @Override
    @Transactional
    public void remove(String username, Long entryId) {
        throw new UnsupportedOperationException("Pendiente: tarea 3.5 de la planificación.");
    }
}
