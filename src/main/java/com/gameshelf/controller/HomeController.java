package com.gameshelf.controller;

import com.gameshelf.service.GameService;
import com.gameshelf.service.GenreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador de la página de inicio (pantalla 1 del diseño).
 * Responsabilidad: atender GET / y pasar a la vista los juegos destacados y los géneros.
 */
@Controller
@RequiredArgsConstructor
public class HomeController {

    private final GameService gameService;
    private final GenreService genreService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("games", gameService.findAll().stream().limit(4).toList());
        model.addAttribute("genres", genreService.findAll());
        return "index";
    }
}
