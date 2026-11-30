package com.gameshelf.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Objeto de formulario de valoración (ficha del juego).
 * Responsabilidad: validar la puntuación (1-5) y el comentario opcional.
 */
@Getter
@Setter
@NoArgsConstructor
public class ReviewForm {

    @Min(value = 1, message = "La puntuación mínima es 1.")
    @Max(value = 5, message = "La puntuación máxima es 5.")
    private int puntuacion;

    @Size(max = 500, message = "Máximo 500 caracteres.")
    private String comentario;
}
