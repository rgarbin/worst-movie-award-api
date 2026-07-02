package com.outsera.challenge.integracao;

import com.outsera.challenge.dto.MovieRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MoviePostIntegrationTest extends AbstractMovieIntegrationTest {

    @Test
    @DisplayName("POST /api/v1/movies deve criar um filme e retornar 201 com Location")
    void testCreateRetorna201EPersisteFilme() throws Exception {
        MovieRequest request = new MovieRequest(
                2000, "Battlefield Earth", "Warner Bros.", "Jonathan D. Krane, John Travolta", true);

        mockMvc.perform(post("/api/v1/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/movies/")))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.title", is("Battlefield Earth")))
                .andExpect(jsonPath("$.year", is(2000)))
                .andExpect(jsonPath("$.winner", is(true)));

        assertMovieCountInDatabase(1);
    }

    @Test
    @DisplayName("POST /api/v1/movies deve retornar 400 quando title for null")
    void testCreateRetorna400QuandoTitleForNull() throws Exception {
        String requestBody = """
                {
                    "year": 2000,
                    "title": null,
                    "studios": "Warner Bros.",
                    "producers": "Jonathan D. Krane",
                    "winner": true
                }
                """;

        mockMvc.perform(post("/api/v1/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors.title", is("title is required")));

        assertMovieCountInDatabase(0);
    }

    @Test
    @DisplayName("POST /api/v1/movies deve retornar 409 ao tentar inserir o mesmo filme (title + year) duas vezes")
    void testCreateRetorna409QuandoFilmeDuplicado() throws Exception {
        MovieRequest request = new MovieRequest(
                2000, "Battlefield Earth", "Warner Bros.", "Jonathan D. Krane", true);

        mockMvc.perform(post("/api/v1/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.message", containsString("Battlefield Earth")))
                .andExpect(jsonPath("$.message", containsString("2000")));

        assertMovieCountInDatabase(1);
    }

    @Test
    @DisplayName("POST /api/v1/movies permite o mesmo title em anos diferentes (remake)")
    void testCreatePermiteMesmoTitleEmAnosDiferentes() throws Exception {
        MovieRequest original = new MovieRequest(1990, "The Blob", "Tri-Star", "Jack H. Harris", true);
        MovieRequest remake = new MovieRequest(2015, "The Blob", "Some Studio", "Someone Else", false);

        mockMvc.perform(post("/api/v1/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(original)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(remake)))
                .andExpect(status().isCreated());

        assertMovieCountInDatabase(2);
    }

    @Test
    @DisplayName("POST /api/v1/movies permite o mesmo producer/studios em filmes diferentes (title ou year distintos)")
    void testCreatePermiteMesmoProducerEmFilmesDiferentes() throws Exception {
        MovieRequest movie1 = new MovieRequest(1995, "Movie One", "Same Studio", "Same Producer", true);
        MovieRequest movie2 = new MovieRequest(1995, "Movie Two", "Same Studio", "Same Producer", false);

        mockMvc.perform(post("/api/v1/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(movie1)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(movie2)))
                .andExpect(status().isCreated());

        assertMovieCountInDatabase(2);
    }
}