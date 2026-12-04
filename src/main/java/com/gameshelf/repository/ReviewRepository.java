package com.gameshelf.repository;

import com.gameshelf.model.Review;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

/**
 * Repositorio de Review (capa de persistencia).
 * Responsabilidad: Acceso a la tabla reviews: reseñas de un juego y nota media.
 * Spring Data JPA genera la implementación a partir del nombre de los métodos.
 */
public interface ReviewRepository extends JpaRepository<Review, Long> {

List<Review> findByGameIdOrderByFechaDesc(Long gameId);

@Query("select avg(r.puntuacion) from Review r where r.game.id = :gameId")
Double averageRating(@Param("gameId") Long gameId);

/** Borra las filas de este juego (se usa antes de eliminar el juego del catálogo). */
@Modifying
@Query("delete from Review x where x.game.id = :gameId")
void deleteByGameId(@Param("gameId") Long gameId);
}
