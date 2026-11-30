package com.gameshelf.service;

import com.gameshelf.exception.GameNotFoundException;
import com.gameshelf.model.Game;
import com.gameshelf.repository.GameRepository;
import com.gameshelf.service.impl.GameServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Pruebas unitarias del servicio de juegos con Mockito (sin base de datos). */
@ExtendWith(MockitoExtension.class)
class GameServiceImplTest {

    @Mock
    private GameRepository gameRepository;

    @InjectMocks
    private GameServiceImpl gameService;

    @Test
    void searchConTextoVacioDevuelveTodos() {
        when(gameRepository.findAll()).thenReturn(List.of(new Game(), new Game()));

        assertThat(gameService.search("  ")).hasSize(2);
        verify(gameRepository).findAll();
    }

    @Test
    void findByIdLanzaExcepcionSiNoExiste() {
        when(gameRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gameService.findById(99L))
                .isInstanceOf(GameNotFoundException.class);
    }
}
