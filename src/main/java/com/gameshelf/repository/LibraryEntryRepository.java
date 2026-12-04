package com.gameshelf.repository;

import com.gameshelf.model.LibraryEntry;
import com.gameshelf.model.Game;
import com.gameshelf.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repositorio de LibraryEntry (capa de persistencia).
 * Responsabilidad: Acceso a la tabla library_entries: biblioteca y favoritos de cada usuario.
 * Spring Data JPA genera la implementación a partir del nombre de los métodos.
 */
public interface LibraryEntryRepository extends JpaRepository<LibraryEntry, Long> {

List<LibraryEntry> findByUserOrderByFechaAnadidoDesc(User user);

List<LibraryEntry> findByUserAndFavoritoTrue(User user);

boolean existsByUserAndGame(User user, Game game);

/** Borra las filas de este juego (se usa antes de eliminar el juego del catálogo). */
@Modifying
@Query("delete from LibraryEntry x where x.game.id = :gameId")
void deleteByGameId(@Param("gameId") Long gameId);
}
