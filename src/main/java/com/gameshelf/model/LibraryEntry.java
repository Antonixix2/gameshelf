package com.gameshelf.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Entidad Entrada de biblioteca (Modelo).
 * Responsabilidad: relacionar un usuario con un juego de su biblioteca, con su estado
 * (pendiente, jugando, completado) y si es favorito. Un juego solo puede estar una vez
 * en la biblioteca de cada usuario. Tabla library_entries.
 */
@Entity
@Table(name = "library_entries",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "game_id"}))
@Getter
@Setter
@NoArgsConstructor
public class LibraryEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "game_id")
    private Game game;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private GameStatus estado = GameStatus.PENDIENTE;

    private boolean favorito;

    private LocalDateTime fechaAnadido;
}
