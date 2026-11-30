package com.gameshelf.repository;

import com.gameshelf.model.Genre;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio de Genre (capa de persistencia).
 * Responsabilidad: Acceso a la tabla genres.
 * Spring Data JPA genera la implementación a partir del nombre de los métodos.
 */
public interface GenreRepository extends JpaRepository<Genre, Long> {

boolean existsByNombreIgnoreCase(String nombre);
}
