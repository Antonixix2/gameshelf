package com.gameshelf.controller;

import com.gameshelf.dto.GameForm;
import com.gameshelf.service.GameService;
import com.gameshelf.service.GenreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controlador del panel de administración (pantallas 8, 9 y 10 del diseño). Requiere ROLE_ADMIN.
 * Responsabilidad: listados y formularios de gestión de juegos y géneros.
 * Pendiente (tareas 3.8 y 3.9): guardar, editar y borrar.
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final GameService gameService;
    private final GenreService genreService;

    @GetMapping("/games")
    public String games(Model model) {
        model.addAttribute("games", gameService.findAll());
        return "admin/games-admin";
    }

    @GetMapping("/games/new")
    public String newGame(Model model) {
        model.addAttribute("gameForm", new GameForm());
        model.addAttribute("genres", genreService.findAll());
        return "admin/game-form";
    }

    @GetMapping("/genres")
    public String genres(Model model) {
        model.addAttribute("genres", genreService.findAll());
        return "admin/genres-admin";
    }
}
