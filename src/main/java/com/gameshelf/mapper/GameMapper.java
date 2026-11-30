package com.gameshelf.mapper;

import com.gameshelf.dto.GameForm;
import com.gameshelf.model.Game;
import com.gameshelf.model.Genre;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Conversor entre la entidad Game y el formulario GameForm.
 * Responsabilidad: copiar datos entre ambos para que las vistas nunca trabajen con entidades.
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

    /** Copia los campos simples del formulario a la entidad (los géneros los resuelve el servicio). */
    public void copyToEntity(GameForm form, Game game) {
        game.setTitulo(form.getTitulo());
        game.setDescripcion(form.getDescripcion());
        game.setDesarrollador(form.getDesarrollador());
        game.setFechaLanzamiento(form.getFechaLanzamiento());
        game.setPlataforma(form.getPlataforma());
        game.setPortadaUrl(form.getPortadaUrl());
    }
}
