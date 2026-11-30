package com.gameshelf.config;

import com.gameshelf.model.Genre;
import com.gameshelf.model.Role;
import com.gameshelf.model.User;
import com.gameshelf.repository.GenreRepository;
import com.gameshelf.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Carga de datos iniciales (solo en el perfil dev).
 * Responsabilidad: crear un usuario administrador y algunos géneros la primera vez que
 * se arranca la aplicación, para poder probar las pantallas sin introducir datos a mano.
 */
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final GenreRepository genreRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@gameshelf.local");
            admin.setPassword(passwordEncoder.encode("admin1234"));
            admin.setRole(Role.ADMIN);
            admin.setFechaRegistro(LocalDateTime.now());
            userRepository.save(admin);
        }
        if (genreRepository.count() == 0) {
            for (String nombre : List.of("Acción", "Aventura", "RPG", "Estrategia", "Simulación", "Carreras")) {
                Genre genre = new Genre();
                genre.setNombre(nombre);
                genreRepository.save(genre);
            }
        }
    }
}
