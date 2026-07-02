package com.outsera.challenge.integracao;

import com.outsera.challenge.domain.Movie;
import com.outsera.challenge.dto.MovieRequest;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MoviePutIntegrationTest extends AbstractMovieIntegrationTest {

    @Test
    @DisplayName("PUT /api/v1/movies/{id} deve atualizar um filme existente")
    void testUpdateAtualizaFilmeExistente() throws Exception {
        Movie saved = persistMovie(1995, "Showgirls", "MGM", "Charles Evans", false);

        MovieRequest updateRequest = new MovieRequest(1995, "Showgirls", "MGM", "Charles Evans", true);

        mockMvc.perform(put("/api/v1/movies/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(saved.getId().intValue())))
                .andExpect(jsonPath("$.winner", is(true)));

        Movie updated = movieRepository.findById(saved.getId()).orElseThrow();
        Assertions.assertThat(updated.getWinner()).isTrue();
    }

    @Test
    @DisplayName("PUT /api/v1/movies/{id} deve retornar 404 quando o filme não existir")
    void testUpdateRetorna404QuandoNaoExiste() throws Exception {
        MovieRequest request = new MovieRequest(2000, "Ghost", "Studio", "Producer", false);

        mockMvc.perform(put("/api/v1/movies/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }
}