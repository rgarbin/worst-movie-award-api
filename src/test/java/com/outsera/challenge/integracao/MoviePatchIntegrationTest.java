package com.outsera.challenge.integracao;

import com.outsera.challenge.domain.Movie;
import com.outsera.challenge.dto.MovieRequest;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MoviePatchIntegrationTest extends AbstractMovieIntegrationTest {

    @Test
    @DisplayName("PATCH /api/v1/movies/{id} deve atualizar apenas o campo enviado, mantendo os demais")
    void testPatchAtualizaApenasCampoEnviado() throws Exception {
        Movie saved = persistMovie(1995, "Showgirls", "MGM", "Charles Evans", false);

        MovieRequest patchRequest = new MovieRequest(null, null, null, null, true);

        mockMvc.perform(patch("/api/v1/movies/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patchRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(saved.getId().intValue())))
                .andExpect(jsonPath("$.winner", is(true)))
                .andExpect(jsonPath("$.title", is("Showgirls")))
                .andExpect(jsonPath("$.studios", is("MGM")))
                .andExpect(jsonPath("$.producers", is("Charles Evans")))
                .andExpect(jsonPath("$.year", is(1995)));

        Movie updated = movieRepository.findById(saved.getId()).orElseThrow();
        Assertions.assertThat(updated.getWinner()).isTrue();
        Assertions.assertThat(updated.getTitle()).isEqualTo("Showgirls");
        Assertions.assertThat(updated.getStudios()).isEqualTo("MGM");
        Assertions.assertThat(updated.getProducers()).isEqualTo("Charles Evans");
        Assertions.assertThat(updated.getYear()).isEqualTo(1995);
    }

    @Test
    @DisplayName("PATCH /api/v1/movies/{id} deve atualizar múltiplos campos enviados, mantendo os demais intactos")
    void testPatchAtualizaMultiplosCamposEnviados() throws Exception {
        Movie saved = persistMovie(1990, "Original Title", "Original Studio", "Original Producer", false);

        MovieRequest patchRequest = new MovieRequest(null, "New Title", null, "New Producer", null);

        mockMvc.perform(patch("/api/v1/movies/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patchRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("New Title")))
                .andExpect(jsonPath("$.producers", is("New Producer")))
                .andExpect(jsonPath("$.studios", is("Original Studio")))
                .andExpect(jsonPath("$.year", is(1990)))
                .andExpect(jsonPath("$.winner", is(false)));

        Movie updated = movieRepository.findById(saved.getId()).orElseThrow();
        Assertions.assertThat(updated.getTitle()).isEqualTo("New Title");
        Assertions.assertThat(updated.getProducers()).isEqualTo("New Producer");
        Assertions.assertThat(updated.getStudios()).isEqualTo("Original Studio");
    }

    @Test
    @DisplayName("PATCH /api/v1/movies/{id} sem nenhum campo não deve alterar o filme")
    void testPatchSemCamposNaoAlteraFilme() throws Exception {
        Movie saved = persistMovie(2000, "Unchanged Movie", "Unchanged Studio", "Unchanged Producer", true);

        MovieRequest emptyPatch = new MovieRequest(null, null, null, null, null);

        mockMvc.perform(patch("/api/v1/movies/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emptyPatch)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Unchanged Movie")))
                .andExpect(jsonPath("$.studios", is("Unchanged Studio")))
                .andExpect(jsonPath("$.producers", is("Unchanged Producer")))
                .andExpect(jsonPath("$.year", is(2000)))
                .andExpect(jsonPath("$.winner", is(true)));
    }

    @Test
    @DisplayName("PATCH /api/v1/movies/{id} deve retornar 404 quando o filme não existir")
    void testPatchRetorna404QuandoNaoExiste() throws Exception {
        MovieRequest patchRequest = new MovieRequest(null, "Any Title", null, null, null);

        mockMvc.perform(patch("/api/v1/movies/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patchRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", containsString("999")));
    }

    @Test
    @DisplayName("PATCH /api/v1/movies/{id} deve permitir atualizar o campo year isoladamente")
    void testPatchAtualizaApenasYear() throws Exception {
        Movie saved = persistMovie(1980, "Movie Title", "Studio X", "Producer Y", false);

        MovieRequest patchRequest = new MovieRequest(1985, null, null, null, null);

        mockMvc.perform(patch("/api/v1/movies/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patchRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.year", is(1985)))
                .andExpect(jsonPath("$.title", is("Movie Title")));
    }
}