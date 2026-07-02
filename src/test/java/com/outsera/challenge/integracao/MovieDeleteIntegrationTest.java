package com.outsera.challenge.integracao;

import com.outsera.challenge.domain.Movie;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MovieDeleteIntegrationTest extends AbstractMovieIntegrationTest {

    @Test
    @DisplayName("DELETE /api/v1/movies/{id} deve remover o filme e retornar 204")
    void testDeleteRemoveFilmeERetorna204() throws Exception {
        Movie saved = persistMovie(1997, "The Postman", "Warner Bros.", "Kevin Costner", true);

        mockMvc.perform(delete("/api/v1/movies/{id}", saved.getId()))
                .andExpect(status().isNoContent());

        Assertions.assertThat(movieRepository.findById(saved.getId())).isEmpty();
    }

    @Test
    @DisplayName("DELETE /api/v1/movies/{id} deve retornar 404 quando o filme não existir")
    void testDeleteRetorna404QuandoNaoExiste() throws Exception {
        mockMvc.perform(delete("/api/v1/movies/{id}", 999L))
                .andExpect(status().isNotFound());
    }
}