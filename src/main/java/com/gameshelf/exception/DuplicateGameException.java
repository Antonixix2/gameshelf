package com.gameshelf.exception;

/**
 * Se lanza al guardar un juego cuyo título ya existe en la misma plataforma.
 * La API la traduce en un error 409 asociado al campo título.
 */
public class DuplicateGameException extends RuntimeException {

    public DuplicateGameException(String titulo, String plataforma) {
        super("Ya existe el juego «" + titulo + "» para " + plataforma + ".");
    }
}
