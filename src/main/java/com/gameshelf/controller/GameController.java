package com.gameshelf.controller;

import com.gameshelf.dto.ReviewForm;
import com.gameshelf.service.GameService;
import com.gameshelf.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controlador del catálogo (pantallas 4 y 5 del diseño).
 * Responsabilidad: recibir las peticiones de /games, pedir los datos al servicio
 * y elegir la vista. No contiene lógica de negocio.
 */
@Controller
@RequestMapping("/games")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;
    private final ReviewService reviewService;

    @GetMapping
    public String list(@RequestParam(name = "q", required = false) String q, Model model) {
        model.addAttribute("games", gameService.search(q));
        model.addAttribute("q", q);
        return "games/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("game", gameService.findById(id));
        model.addAttribute("reviews", reviewService.findByGame(id));
        model.addAttribute("average", reviewService.averageRating(id));
        model.addAttribute("reviewForm", new ReviewForm());
        return "games/detail";
    }
}
