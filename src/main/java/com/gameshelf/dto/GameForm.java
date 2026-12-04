package com.gameshelf.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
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
 * Responsabilidad: validar los datos que llegan de la pantalla de gestión antes de convertirlos en Game.
 * Las mismas reglas se repiten en el HTML (required, maxlength...) para avisar antes de enviar,
 * pero la validación que cuenta es esta, la del servidor.
 */
@Getter
@Setter
@NoArgsConstructor
public class GameForm {

    /** Año del primer videojuego comercial: ninguna fecha de lanzamiento puede ser anterior. */
    public static final int ANIO_MINIMO = 1970;
    /** Se admiten juegos anunciados con hasta 5 años de antelación. */
    public static final int ANIOS_FUTURO = 5;

    private Long id;

    @NotBlank(message = "El título es obligatorio.")
    @Size(min = 2, max = 150, message = "El título debe tener entre 2 y 150 caracteres.")
    private String titulo;

    @Size(max = 2000, message = "La descripción no puede superar los 2000 caracteres.")
    private String descripcion;

    @NotBlank(message = "El desarrollador es obligatorio.")
    @Size(min = 2, max = 100, message = "El desarrollador debe tener entre 2 y 100 caracteres.")
    private String desarrollador;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaLanzamiento;

    @NotBlank(message = "La plataforma es obligatoria.")
    @Size(max = 100, message = "La plataforma no puede superar los 100 caracteres.")
    private String plataforma;

    @Size(max = 255, message = "La URL de la portada no puede superar los 255 caracteres.")
    @Pattern(regexp = "^$|^https?://\\S+\\.(jpg|jpeg|png|webp|gif)(\\?\\S*)?$",
            flags = Pattern.Flag.CASE_INSENSITIVE,
            message = "La portada debe ser una URL http(s) que termine en .jpg, .png, .webp o .gif.")
    private String portadaUrl;

    @NotEmpty(message = "Elige al menos un género.")
    private Set<Long> generoIds = new HashSet<>();

    /**
     * Regla que afecta a la fecha: si se indica, debe estar entre 1970 y 5 años en el futuro.
     * Bean Validation la publica con el nombre "fechaLanzamientoValida"; el manejador de errores
     * de la API la traduce al campo fechaLanzamiento.
     */
    @JsonIgnore
    @AssertTrue(message = "La fecha de lanzamiento debe estar entre 1970 y los próximos 5 años.")
    public boolean isFechaLanzamientoValida() {
        if (fechaLanzamiento == null) {
            return true;
        }
        LocalDate minima = LocalDate.of(ANIO_MINIMO, 1, 1);
        LocalDate maxima = LocalDate.now().plusYears(ANIOS_FUTURO);
        return !fechaLanzamiento.isBefore(minima) && !fechaLanzamiento.isAfter(maxima);
    }
}
