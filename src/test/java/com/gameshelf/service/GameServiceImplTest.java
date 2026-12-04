package com.gameshelf.service;

import com.gameshelf.dto.GameForm;
import com.gameshelf.exception.DuplicateGameException;
import com.gameshelf.exception.GameNotFoundException;
import com.gameshelf.exception.InvalidGenreException;
import com.gameshelf.mapper.GameMapper;
import com.gameshelf.model.Game;
import com.gameshelf.model.Genre;
import com.gameshelf.repository.GameRepository;
import com.gameshelf.repository.GenreRepository;
import com.gameshelf.repository.LibraryEntryRepository;
import com.gameshelf.repository.ReviewRepository;
import com.gameshelf.service.impl.GameServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Pruebas unitarias del servicio de juegos con Mockito (sin base de datos). */
@ExtendWith(MockitoExtension.class)
class GameServiceImplTest {

    @Mock
    private GameRepository gameRepository;
    @Mock
    private GenreRepository genreRepository;
    @Mock
    private LibraryEntryRepository libraryEntryRepository;
    @Mock
    private ReviewRepository reviewRepository;
    @Spy
    private GameMapper gameMapper = new GameMapper();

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

    @Test
    void createGuardaElJuegoConSusGenerosYQuitaEspacios() {
        Genre rpg = genre(1L, "RPG");
        when(genreRepository.findAllById(Set.of(1L))).thenReturn(List.of(rpg));
        when(gameRepository.save(any(Game.class))).thenAnswer(inv -> {
            Game g = inv.getArgument(0);
            g.setId(10L);
            return g;
        });

        var creado = gameService.create(form("  Elden Ring  ", "PC", Set.of(1L)));

        assertThat(creado.id()).isEqualTo(10L);
        assertThat(creado.titulo()).isEqualTo("Elden Ring");
        assertThat(creado.generos()).extracting("nombre").containsExactly("RPG");
    }

    @Test
    void createRechazaTituloRepetidoEnLaMismaPlataforma() {
        when(gameRepository.existsByTituloIgnoreCaseAndPlataformaIgnoreCase("Hades", "PC")).thenReturn(true);

        assertThatThrownBy(() -> gameService.create(form("Hades", "PC", Set.of(1L))))
                .isInstanceOf(DuplicateGameException.class);
        verify(gameRepository, never()).save(any());
    }

    @Test
    void createRechazaGeneroInexistente() {
        when(genreRepository.findAllById(Set.of(1L, 99L))).thenReturn(List.of(genre(1L, "RPG")));

        assertThatThrownBy(() -> gameService.create(form("Hades", "PC", Set.of(1L, 99L))))
                .isInstanceOf(InvalidGenreException.class);
    }

    @Test
    void updateModificaLosDatosDelJuegoExistente() {
        Game existente = new Game();
        existente.setId(5L);
        existente.setTitulo("Viejo");
        when(gameRepository.findById(5L)).thenReturn(Optional.of(existente));
        when(genreRepository.findAllById(Set.of(2L))).thenReturn(List.of(genre(2L, "Acción")));

        var actualizado = gameService.update(5L, form("Nuevo", "PS5", Set.of(2L)));

        assertThat(actualizado.titulo()).isEqualTo("Nuevo");
        assertThat(existente.getPlataforma()).isEqualTo("PS5");
    }

    @Test
    void updatePermiteMantenerSuPropioTitulo() {
        Game existente = new Game();
        existente.setId(5L);
        when(gameRepository.findById(5L)).thenReturn(Optional.of(existente));
        when(gameRepository.existsByTituloIgnoreCaseAndPlataformaIgnoreCaseAndIdNot("Hades", "PC", 5L)).thenReturn(false);
        when(genreRepository.findAllById(Set.of(1L))).thenReturn(List.of(genre(1L, "RPG")));

        assertThat(gameService.update(5L, form("Hades", "PC", Set.of(1L))).titulo()).isEqualTo("Hades");
    }

    @Test
    void deleteBorraPrimeroBibliotecasYValoraciones() {
        Game game = new Game();
        game.setId(3L);
        when(gameRepository.findById(3L)).thenReturn(Optional.of(game));

        gameService.delete(3L);

        InOrder orden = inOrder(libraryEntryRepository, reviewRepository, gameRepository);
        orden.verify(libraryEntryRepository).deleteByGameId(3L);
        orden.verify(reviewRepository).deleteByGameId(3L);
        orden.verify(gameRepository).delete(game);
    }

    @Test
    void deleteDeJuegoInexistenteLanzaExcepcion() {
        when(gameRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gameService.delete(42L)).isInstanceOf(GameNotFoundException.class);
        verify(gameRepository, never()).delete(any(Game.class));
    }

    private static Genre genre(Long id, String nombre) {
        Genre g = new Genre();
        g.setId(id);
        g.setNombre(nombre);
        return g;
    }

    private static GameForm form(String titulo, String plataforma, Set<Long> generos) {
        GameForm f = new GameForm();
        f.setTitulo(titulo);
        f.setPlataforma(plataforma);
        f.setDesarrollador("Estudio");
        f.setGeneroIds(generos);
        return f;
    }
}
