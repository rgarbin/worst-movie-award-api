package com.outsera.challenge.integracao;

import com.outsera.challenge.domain.Movie;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MovieGetIntegrationTest extends AbstractMovieIntegrationTest {

    @Test
    @DisplayName("GET /api/v1/movies deve retornar lista vazia quando não há filmes")
    void testFindAllRetornaListaVaziaQuandoNaoHaFilmes() throws Exception {
        mockMvc.perform(get("/api/v1/movies"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET /api/v1/movies deve retornar todos os filmes cadastrados")
    void testFindAllRetornaTodosOsFilmes() throws Exception {
        persistMovie(1980, "Can't Stop the Music", "Associated Film Distribution", "Allan Carr", true);
        persistMovie(1990, "Ghosts Can't Do It", "Triumph Releasing", "Sam Firstenberg", false);

        mockMvc.perform(get("/api/v1/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].title", containsInAnyOrder(
                        "Can't Stop the Music", "Ghosts Can't Do It")));
    }

    @Test
    @DisplayName("GET /api/v1/movies/{id} deve retornar o filme quando existir")
    void testFindByIdRetornaFilmeExistente() throws Exception {
        Movie saved = persistMovie(1985, "Rambo: First Blood Part II", "Tri-Star", "Buzz Feitshans", true);

        mockMvc.perform(get("/api/v1/movies/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(saved.getId().intValue())))
                .andExpect(jsonPath("$.title", is("Rambo: First Blood Part II")))
                .andExpect(jsonPath("$.year", is(1985)))
                .andExpect(jsonPath("$.winner", is(true)));
    }

    @Test
    @DisplayName("GET /api/v1/movies/{id} deve retornar 404 quando o filme não existir")
    void testFindByIdRetorna404QuandoNaoExiste() throws Exception {
        mockMvc.perform(get("/api/v1/movies/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", containsString("999")));
    }
}