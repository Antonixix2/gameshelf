package com.gameshelf.controller.api;

import com.gameshelf.model.Game;
import com.gameshelf.model.Genre;
import com.gameshelf.repository.GameRepository;
import com.gameshelf.repository.GenreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integración de la API REST del CRUD de juegos.
 * Arrancan la aplicación completa (seguridad, validación, JPA) sobre H2 en memoria.
 * Cada prueba se deshace al terminar (@Transactional).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class GameAdminRestControllerTest {

    private static final String API = "/api/admin/games";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private GameRepository gameRepository;
    @Autowired
    private GenreRepository genreRepository;

    private Genre rpg;
    private Genre accion;

    @BeforeEach
    void datos() {
        rpg = genre("RPG");
        accion = genre("Acción");
        game("Elden Ring", "FromSoftware", "PC", rpg, LocalDate.of(2022, 2, 25));
        game("Hades", "Supergiant Games", "Switch", accion, LocalDate.of(2020, 9, 17));
        game("Baldur's Gate 3", "Larian Studios", "PC", rpg, LocalDate.of(2023, 8, 3));
    }

    // ---------- Seguridad ----------

    @Test
    void sinSesionDevuelve401() throws Exception {
        mvc.perform(get(API)).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void unUsuarioNormalNoPuedeEntrar() throws Exception {
        mvc.perform(get(API)).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void sinTokenCsrfNoSePuedeModificar() throws Exception {
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(json("Nuevo", "PC", rpg.getId())))
                .andExpect(status().isForbidden());
    }

    // ---------- READ ----------

    @Test
    @WithMockUser(roles = "ADMIN")
    void listaOrdenadaYPaginada() throws Exception {
        mvc.perform(get(API).param("sort", "titulo").param("dir", "asc").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].titulo").value("Baldur's Gate 3"))
                .andExpect(jsonPath("$.content[1].titulo").value("Elden Ring"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void buscaPorTextoGeneroYPlataforma() throws Exception {
        mvc.perform(get(API).param("q", "larian"))
                .andExpect(jsonPath("$.content[*].titulo", contains("Baldur's Gate 3")));
        mvc.perform(get(API).param("genreId", rpg.getId().toString()).param("plataforma", "pc"))
                .andExpect(jsonPath("$.totalElements").value(2));
        mvc.perform(get(API).param("genreId", accion.getId().toString()))
                .andExpect(jsonPath("$.content[*].titulo", contains("Hades")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void ordenarPorUnCampoNoPermitidoUsaElTitulo() throws Exception {
        mvc.perform(get(API).param("sort", "password"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].titulo").value("Baldur's Gate 3"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void devuelveLasPlataformasSinRepetir() throws Exception {
        mvc.perform(get(API + "/plataformas"))
                .andExpect(jsonPath("$", contains("PC", "Switch")));
    }

    // ---------- CREATE ----------

    @Test
    @WithMockUser(roles = "ADMIN")
    void creaUnJuegoYDevuelve201() throws Exception {
        mvc.perform(post(API).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(json("Hollow Knight", "PC", rpg.getId())))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString(API + "/")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.generos[0].nombre").value("RPG"));

        assertThat(gameRepository.count()).isEqualTo(4);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void validaCamposObligatoriosYFormatos() throws Exception {
        String malo = """
                {"titulo":"A","plataforma":"","desarrollador":"",
                 "fechaLanzamiento":"1950-01-01","portadaUrl":"no-es-una-url","generoIds":[]}
                """;
        mvc.perform(post(API).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(malo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.titulo").exists())
                .andExpect(jsonPath("$.errors.plataforma").exists())
                .andExpect(jsonPath("$.errors.desarrollador").exists())
                .andExpect(jsonPath("$.errors.fechaLanzamiento").exists())
                .andExpect(jsonPath("$.errors.portadaUrl").exists())
                .andExpect(jsonPath("$.errors.generoIds").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void fechaConFormatoIncorrectoDa400() throws Exception {
        String malo = """
                {"titulo":"Juego","plataforma":"PC","desarrollador":"Estudio",
                 "fechaLanzamiento":"31/12/2020","generoIds":[%d]}
                """.formatted(rpg.getId());
        mvc.perform(post(API).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(malo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("fecha")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void noPermiteDuplicarTituloEnLaMismaPlataforma() throws Exception {
        mvc.perform(post(API).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(json("elden ring", "pc", rpg.getId())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors.titulo").exists());
    }

    // ---------- UPDATE ----------

    @Test
    @WithMockUser(roles = "ADMIN")
    void modificaUnJuego() throws Exception {
        Long id = gameRepository.findByTituloContainingIgnoreCase("Hades").get(0).getId();

        mvc.perform(put(API + "/" + id).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(json("Hades II", "PC", accion.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Hades II"))
                .andExpect(jsonPath("$.plataforma").value("PC"));

        mvc.perform(get(API + "/" + id)).andExpect(jsonPath("$.titulo").value("Hades II"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void modificarUnJuegoQueNoExisteDa404() throws Exception {
        mvc.perform(put(API + "/999999").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(json("Lo que sea", "PC", rpg.getId())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }

    // ---------- DELETE ----------

    @Test
    @WithMockUser(roles = "ADMIN")
    void eliminaUnJuego() throws Exception {
        Long id = gameRepository.findByTituloContainingIgnoreCase("Hades").get(0).getId();

        mvc.perform(delete(API + "/" + id).with(csrf())).andExpect(status().isNoContent());

        assertThat(gameRepository.existsById(id)).isFalse();
        mvc.perform(get(API + "/" + id)).andExpect(status().isNotFound());
    }

    // ---------- Utilidades ----------

    private Genre genre(String nombre) {
        Genre g = new Genre();
        g.setNombre(nombre);
        return genreRepository.save(g);
    }

    private void game(String titulo, String dev, String plataforma, Genre genero, LocalDate fecha) {
        Game g = new Game();
        g.setTitulo(titulo);
        g.setDesarrollador(dev);
        g.setPlataforma(plataforma);
        g.setFechaLanzamiento(fecha);
        g.setGeneros(new java.util.HashSet<>(Set.of(genero)));
        gameRepository.save(g);
    }

    private static String json(String titulo, String plataforma, Long genreId) {
        return """
                {"titulo":"%s","plataforma":"%s","desarrollador":"Estudio",
                 "fechaLanzamiento":"2021-05-01","generoIds":[%d]}
                """.formatted(titulo, plataforma, genreId);
    }
}
