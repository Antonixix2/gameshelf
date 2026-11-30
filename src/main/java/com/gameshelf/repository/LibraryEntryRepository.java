package com.gameshelf.repository;

import com.gameshelf.model.LibraryEntry;
import com.gameshelf.model.Game;
import com.gameshelf.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio de LibraryEntry (capa de persistencia).
 * Responsabilidad: Acceso a la tabla library_entries: biblioteca y favoritos de cada usuario.
 * Spring Data JPA genera la implementación a partir del nombre de los métodos.
 */
public interface LibraryEntryRepository extends JpaRepository<LibraryEntry, Long> {

List<LibraryEntry> findByUserOrderByFechaAnadidoDesc(User user);

List<LibraryEntry> findByUserAndFavoritoTrue(User user);

boolean existsByUserAndGame(User user, Game game);
}
