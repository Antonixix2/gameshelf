package com.gameshelf.exception;

/** Se lanza cuando el formulario de juego trae un id de género que no existe en la base de datos. */
public class InvalidGenreException extends RuntimeException {

    public InvalidGenreException() {
        super("Alguno de los géneros elegidos ya no existe. Recarga la página.");
    }
}
