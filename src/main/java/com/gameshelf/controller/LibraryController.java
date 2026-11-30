package com.gameshelf.controller;

import com.gameshelf.service.LibraryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;

/**
 * Controlador de la biblioteca personal (pantallas 6 y 7 del diseño). Requiere ROLE_USER.
 * Responsabilidad: mostrar la biblioteca y los favoritos del usuario con sesión iniciada.
 * Pendiente (tareas 3.5 y 3.6): POST /library/add/{gameId}, /library/{id}/status,
 * /library/{id}/favorite y /library/{id}/delete.
 */
@Controller
@RequestMapping("/library")
@RequiredArgsConstructor
public class LibraryController {

    private final LibraryService libraryService;

    @GetMapping
    public String myLibrary(Principal principal, Model model) {
        model.addAttribute("entries", libraryService.findByUsername(principal.getName()));
        return "library/my-library";
    }

    @GetMapping("/favorites")
    public String favorites(Principal principal, Model model) {
        model.addAttribute("entries", libraryService.findFavoritesByUsername(principal.getName()));
        return "library/favorites";
    }
}
