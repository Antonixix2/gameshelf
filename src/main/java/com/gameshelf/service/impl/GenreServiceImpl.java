package com.gameshelf.service.impl;

import com.gameshelf.model.Genre;
import com.gameshelf.repository.GenreRepository;
import com.gameshelf.service.GenreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/** Implementación de GenreService. Pendiente (tarea 3.9): crear, editar y borrar géneros. */
@Service
@RequiredArgsConstructor
public class GenreServiceImpl implements GenreService {

    private final GenreRepository genreRepository;

    @Override
    public List<Genre> findAll() {
        return genreRepository.findAll();
    }
}
