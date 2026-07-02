package com.outsera.challenge.integracao;

import com.outsera.challenge.dto.MovieRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MovieCrudFlowIntegrationTest extends AbstractMovieIntegrationTest {

    @Test
    @DisplayName("fluxo completo: create -> get -> update -> delete -> get 404")
    void testFluxoCompletoDoCrud() throws Exception {
        MovieRequest createRequest = new MovieRequest(
                2005, "Son of the Mask", "New Line Cinema", "Erica Huggins", true);

        String response = mockMvc.perform(post("/api/v1/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(response).get("id").asLong();

        mockMvc.perform(get("/api/v1/movies/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Son of the Mask")));

        MovieRequest updateRequest = new MovieRequest(
                2005, "Son of the Mask", "New Line Cinema", "Erica Huggins", false);

        mockMvc.perform(put("/api/v1/movies/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.winner", is(false)));

        mockMvc.perform(delete("/api/v1/movies/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/movies/{id}", id))
                .andExpect(status().isNotFound());
    }
}