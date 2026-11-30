package com.gameshelf.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Entidad Juego (Modelo).
 * Responsabilidad: datos de un videojuego del catálogo. Tabla games.
 * Relación N:M con Genre a través de la tabla game_genre.
 */
@Entity
@Table(name = "games")
@Getter
@Setter
@NoArgsConstructor
public class Game {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(length = 2000)
    private String descripcion;

    @Column(length = 100)
    private String desarrollador;

    private LocalDate fechaLanzamiento;

    @Column(length = 100)
    private String plataforma;

    private String portadaUrl;

    @ManyToMany
    @JoinTable(name = "game_genre",
            joinColumns = @JoinColumn(name = "game_id"),
            inverseJoinColumns = @JoinColumn(name = "genre_id"))
    private Set<Genre> generos = new HashSet<>();
}
