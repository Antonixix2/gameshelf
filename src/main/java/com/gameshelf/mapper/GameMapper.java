package com.gameshelf.mapper;

import com.gameshelf.dto.GameForm;
import com.gameshelf.dto.GameResponse;
import com.gameshelf.model.Game;
import com.gameshelf.model.Genre;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.stream.Collectors;

/**
 * Conversor entre la entidad Game, el formulario GameForm y la respuesta JSON GameResponse.
 * Responsabilidad: copiar datos entre ellos para que las vistas y la API nunca trabajen con entidades.
 */
@Component
public class GameMapper {

    public GameForm toForm(Game game) {
        GameForm form = new GameForm();
        form.setId(game.getId());
        form.setTitulo(game.getTitulo());
        form.setDescripcion(game.getDescripcion());
        form.setDesarrollador(game.getDesarrollador());
        form.setFechaLanzamiento(game.getFechaLanzamiento());
        form.setPlataforma(game.getPlataforma());
        form.setPortadaUrl(game.getPortadaUrl());
        form.setGeneroIds(game.getGeneros().stream().map(Genre::getId).collect(Collectors.toSet()));
        return form;
    }

    /** Debe llamarse dentro de una transacción: lee la colección perezosa de géneros. */
    public GameResponse toResponse(Game game) {
        return new GameResponse(
                game.getId(),
                game.getTitulo(),
                game.getDescripcion(),
                game.getDesarrollador(),
                game.getFechaLanzamiento(),
                game.getPlataforma(),
                game.getPortadaUrl(),
                game.getGeneros().stream()
                        .sorted(Comparator.comparing(Genre::getNombre))
                        .map(g -> new GameResponse.GenreResponse(g.getId(), g.getNombre()))
                        .toList());
    }

    /**
     * Copia los campos simples del formulario a la entidad (los géneros los resuelve el servicio).
     * Quita espacios sobrantes y guarda null en lugar de cadenas vacías.
     */
    public void copyToEntity(GameForm form, Game game) {
        game.setTitulo(limpiar(form.getTitulo()));
        game.setDescripcion(limpiar(form.getDescripcion()));
        game.setDesarrollador(limpiar(form.getDesarrollador()));
        game.setFechaLanzamiento(form.getFechaLanzamiento());
        game.setPlataforma(limpiar(form.getPlataforma()));
        game.setPortadaUrl(limpiar(form.getPortadaUrl()));
    }

    private static String limpiar(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }
}
