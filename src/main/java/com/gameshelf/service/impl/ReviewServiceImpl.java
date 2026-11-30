package com.gameshelf.service.impl;

import com.gameshelf.dto.ReviewForm;
import com.gameshelf.model.Review;
import com.gameshelf.repository.ReviewRepository;
import com.gameshelf.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Implementación de ReviewService. Guardar valoraciones se programa en la tarea 3.7. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;

    @Override
    public List<Review> findByGame(Long gameId) {
        return reviewRepository.findByGameIdOrderByFechaDesc(gameId);
    }

    @Override
    public Double averageRating(Long gameId) {
        return reviewRepository.averageRating(gameId);
    }

    @Override
    @Transactional
    public Review saveReview(String username, Long gameId, ReviewForm form) {
        throw new UnsupportedOperationException("Pendiente: tarea 3.7 de la planificación.");
    }
}
