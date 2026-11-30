package com.gameshelf.exception;

/** Se lanza cuando se pide un juego que no existe. Se traduce en la página 404. */
public class GameNotFoundException extends RuntimeException {

    public GameNotFoundException(Long id) {
        super("No existe ningún juego con id " + id + ".");
    }
}
