package com.gameshelf.controller.api;

import com.gameshelf.dto.GameForm;
import com.gameshelf.dto.GameResponse;
import com.gameshelf.dto.GameSearchCriteria;
import com.gameshelf.dto.PageResponse;
import com.gameshelf.service.GameService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * API REST del CRUD de juegos (panel de administración). Requiere ROLE_ADMIN (ver SecurityConfig).
 * Responsabilidad: recibir las peticiones AJAX de admin/games-admin.html y devolver JSON.
 *
 * GET    /api/admin/games              listado con búsqueda, filtros, orden y paginación
 * GET    /api/admin/games/{id}         un juego (para cargar el formulario de edición)
 * GET    /api/admin/games/plataformas  plataformas existentes (para el filtro)
 * POST   /api/admin/games              crear            → 201 Created
 * PUT    /api/admin/games/{id}         modificar        → 200 OK
 * DELETE /api/admin/games/{id}         eliminar         → 204 No Content
 * Los errores los traduce a JSON ApiExceptionHandler.
 */
@RestController
@RequestMapping("/api/admin/games")
@RequiredArgsConstructor
public class GameAdminRestController {

    private final GameService gameService;

    @GetMapping
    public PageResponse<GameResponse> list(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "genreId", required = false) Long genreId,
            @RequestParam(name = "plataforma", required = false) String plataforma,
            @RequestParam(name = "sort", defaultValue = "titulo") String sort,
            @RequestParam(name = "dir", defaultValue = "asc") String dir,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        GameSearchCriteria criteria = new GameSearchCriteria(
                q, genreId, plataforma, sort, !"desc".equalsIgnoreCase(dir), page, size);
        return PageResponse.of(gameService.search(criteria));
    }

    @GetMapping("/{id}")
    public GameResponse get(@PathVariable Long id) {
        return gameService.findResponseById(id);
    }

    @GetMapping("/plataformas")
    public List<String> plataformas() {
        return gameService.findPlataformas();
    }

    @PostMapping
    public ResponseEntity<GameResponse> create(@Valid @RequestBody GameForm form) {
        GameResponse creado = gameService.create(form);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(location).body(creado);
    }

    @PutMapping("/{id}")
    public GameResponse update(@PathVariable Long id, @Valid @RequestBody GameForm form) {
        return gameService.update(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        gameService.delete(id);
    }
}
