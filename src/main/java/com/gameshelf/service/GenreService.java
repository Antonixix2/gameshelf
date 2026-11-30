package com.gameshelf.service;

import com.gameshelf.model.Genre;

import java.util.List;

/** Lógica de negocio de los géneros (panel de administración y filtros del catálogo). */
public interface GenreService {

    List<Genre> findAll();
}
