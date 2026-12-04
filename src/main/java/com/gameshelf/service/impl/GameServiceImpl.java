package com.gameshelf.service.impl;

import com.gameshelf.dto.GameForm;
import com.gameshelf.dto.GameResponse;
import com.gameshelf.dto.GameSearchCriteria;
import com.gameshelf.exception.DuplicateGameException;
import com.gameshelf.exception.GameNotFoundException;
import com.gameshelf.exception.InvalidGenreException;
import com.gameshelf.mapper.GameMapper;
import com.gameshelf.model.Game;
import com.gameshelf.model.Genre;
import com.gameshelf.repository.GameRepository;
import com.gameshelf.repository.GameSpecifications;
import com.gameshelf.repository.GenreRepository;
import com.gameshelf.repository.LibraryEntryRepository;
import com.gameshelf.repository.ReviewRepository;
import com.gameshelf.service.GameService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

/** Implementación de GameService. Usa GameRepository para leer y escribir en la base de datos. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GameServiceImpl implements GameService {

    /** Columnas por las que se permite ordenar (evita ordenar por cualquier cosa que llegue en la URL). */
    static final Set<String> CAMPOS_ORDENABLES =
            Set.of("id", "titulo", "desarrollador", "plataforma", "fechaLanzamiento");
    static final int TAMANO_MAXIMO_PAGINA = 50;

    private final GameRepository gameRepository;
    private final GenreRepository genreRepository;
    private final LibraryEntryRepository libraryEntryRepository;
    private final ReviewRepository reviewRepository;
    private final GameMapper gameMapper;

    @Override
    public List<Game> findAll() {
        return gameRepository.findAll();
    }

    @Override
    public List<Game> search(String texto) {
        if (texto == null || texto.isBlank()) {
            return findAll();
        }
        return gameRepository.findByTituloContainingIgnoreCase(texto.trim());
    }

    @Override
    public Game findById(Long id) {
        return gameRepository.findById(id).orElseThrow(() -> new GameNotFoundException(id));
    }

    // ------------------------------------------------------------------
    // Panel de administración (CRUD)
    // ------------------------------------------------------------------

    @Override
    public Page<GameResponse> search(GameSearchCriteria c) {
        List<Specification<Game>> filtros = Stream.of(
                        GameSpecifications.textoContiene(c.texto()),
                        GameSpecifications.tieneGenero(c.genreId()),
                        GameSpecifications.plataformaEs(c.plataforma()))
                .filter(Objects::nonNull)
                .toList();

        return gameRepository.findAll(Specification.allOf(filtros), toPageable(c))
                .map(gameMapper::toResponse);
    }

    @Override
    public GameResponse findResponseById(Long id) {
        return gameMapper.toResponse(findById(id));
    }

    @Override
    public List<String> findPlataformas() {
        return gameRepository.findDistinctPlataformas();
    }

    @Override
    @Transactional
    public GameResponse create(GameForm form) {
        String titulo = form.getTitulo().trim();
        String plataforma = form.getPlataforma().trim();
        if (gameRepository.existsByTituloIgnoreCaseAndPlataformaIgnoreCase(titulo, plataforma)) {
            throw new DuplicateGameException(titulo, plataforma);
        }
        Game game = new Game();
        gameMapper.copyToEntity(form, game);
        game.setGeneros(resolverGeneros(form.getGeneroIds()));
        return gameMapper.toResponse(gameRepository.save(game));
    }

    @Override
    @Transactional
    public GameResponse update(Long id, GameForm form) {
        Game game = findById(id);
        String titulo = form.getTitulo().trim();
        String plataforma = form.getPlataforma().trim();
        if (gameRepository.existsByTituloIgnoreCaseAndPlataformaIgnoreCaseAndIdNot(titulo, plataforma, id)) {
            throw new DuplicateGameException(titulo, plataforma);
        }
        gameMapper.copyToEntity(form, game);
        game.setGeneros(resolverGeneros(form.getGeneroIds()));
        return gameMapper.toResponse(game);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Game game = findById(id);
        // Primero las filas que apuntan al juego; si no, la clave ajena impediría borrarlo.
        libraryEntryRepository.deleteByGameId(id);
        reviewRepository.deleteByGameId(id);
        gameRepository.delete(game);
    }

    private Set<Genre> resolverGeneros(Set<Long> ids) {
        List<Genre> generos = genreRepository.findAllById(ids);
        if (generos.size() != ids.size()) {
            throw new InvalidGenreException();
        }
        return new HashSet<>(generos);
    }

    private Pageable toPageable(GameSearchCriteria c) {
        String campo = CAMPOS_ORDENABLES.contains(c.sort()) ? c.sort() : "titulo";
        Sort.Direction direccion = c.asc() ? Sort.Direction.ASC : Sort.Direction.DESC;
        // Desempate por id para que el orden entre páginas sea siempre el mismo
        Sort orden = Sort.by(direccion, campo).and(Sort.by("id"));
        int pagina = Math.max(c.page(), 0);
        int tamano = Math.min(Math.max(c.size(), 1), TAMANO_MAXIMO_PAGINA);
        return PageRequest.of(pagina, tamano, orden);
    }
}
