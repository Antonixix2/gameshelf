package com.gameshelf.controller;

import com.gameshelf.dto.GameForm;
import com.gameshelf.service.GenreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;

/**
 * Controlador del panel de administración (pantallas 8, 9 y 10 del diseño). Requiere ROLE_ADMIN.
 * Responsabilidad: servir las páginas de gestión.
 * La pantalla de juegos es una sola página: el listado y el formulario (en una ventana modal)
 * hablan con la API REST GameAdminRestController mediante JavaScript (admin-games.js), sin recargar.
 * Pendiente (tarea 3.9): crear, editar y borrar géneros.
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final GenreService genreService;

    @GetMapping("/games")
    public String games(Model model) {
        // Los géneros se pintan como casillas del formulario y como opciones del filtro
        model.addAttribute("genres", genreService.findAll());
        // Límites de la fecha de lanzamiento, los mismos que valida GameForm
        model.addAttribute("fechaMin", LocalDate.of(GameForm.ANIO_MINIMO, 1, 1));
        model.addAttribute("fechaMax", LocalDate.now().plusYears(GameForm.ANIOS_FUTURO));
        return "admin/games-admin";
    }

    @GetMapping("/genres")
    public String genres(Model model) {
        model.addAttribute("genres", genreService.findAll());
        return "admin/genres-admin";
    }
}
