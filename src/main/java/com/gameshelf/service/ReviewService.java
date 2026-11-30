package com.gameshelf.service;

import com.gameshelf.dto.ReviewForm;
import com.gameshelf.model.Review;

import java.util.List;

/**
 * Lógica de negocio de las valoraciones.
 * Responsabilidad: guardar una valoración por usuario y juego y calcular la nota media.
 */
public interface ReviewService {

    List<Review> findByGame(Long gameId);

    Double averageRating(Long gameId);

    Review saveReview(String username, Long gameId, ReviewForm form);
}
