package com.gameshelf.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Objeto de formulario de alta y edición de juegos (panel de administración).
 * Responsabilidad: validar los datos de admin/game-form.html antes de convertirlos en Game.
 */
@Getter
@Setter
@NoArgsConstructor
public class GameForm {

    private Long id;

    @NotBlank(message = "El título es obligatorio.")
    @Size(max = 150)
    private String titulo;

    @Size(max = 2000)
    private String descripcion;

    private String desarrollador;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaLanzamiento;

    private String plataforma;

    private String portadaUrl;

    @NotEmpty(message = "Elige al menos un género.")
    private Set<Long> generoIds = new HashSet<>();
}
