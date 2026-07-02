package com.outsera.challenge.integracao;


import com.outsera.challenge.domain.Movie;
import com.outsera.challenge.dto.MovieRequest;
import com.outsera.challenge.repository.MovieRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MovieControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void testSetUp() {
        movieRepository.deleteAll();
    }

    @AfterEach
    void testTearDown() {
        movieRepository.deleteAll();
    }

    private Movie persistMovie(int year, String title, String studios, String producers, boolean winner) {
        return movieRepository.save(new Movie(year, title, studios, producers, winner));
    }

    // ---------- GET all ----------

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

    // ---------- GET by id ----------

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

    // ---------- POST ----------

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

    // ---------- PUT ----------

    @Test
    @DisplayName("PUT /api/v1/movies/{id} deve atualizar um filme existente")
    void testUpdateAtualizaFilmeExistente() throws Exception {
        Movie saved = persistMovie(1995, "Showgirls", "MGM", "Charles Evans", false);

        MovieRequest updateRequest = new MovieRequest(
                1995, "Showgirls", "MGM", "Charles Evans", true);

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

    // ---------- DELETE ----------

    @Test
    @DisplayName("DELETE /api/v1/movies/{id} deve remover o filme e retornar 204")
    void testDeleteRemoveFilmeERetorna204() throws Exception {
        Movie saved = persistMovie(1997, "The Postman", "Warner Bros.", "Kevin Costner", true);

        mockMvc.perform(delete("/api/v1/movies/{id}", saved.getId()))
                .andExpect(status().isNoContent());

        org.assertj.core.api.Assertions.assertThat(movieRepository.findById(saved.getId())).isEmpty();
    }

    @Test
    @DisplayName("DELETE /api/v1/movies/{id} deve retornar 404 quando o filme não existir")
    void testDeleteRetorna404QuandoNaoExiste() throws Exception {
        mockMvc.perform(delete("/api/v1/movies/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    // ---------- Fluxo completo ----------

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
        org.assertj.core.api.Assertions.assertThat(updated.getWinner()).isTrue();
        org.assertj.core.api.Assertions.assertThat(updated.getTitle()).isEqualTo("Showgirls");
        org.assertj.core.api.Assertions.assertThat(updated.getStudios()).isEqualTo("MGM");
        org.assertj.core.api.Assertions.assertThat(updated.getProducers()).isEqualTo("Charles Evans");
        org.assertj.core.api.Assertions.assertThat(updated.getYear()).isEqualTo(1995);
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
        org.assertj.core.api.Assertions.assertThat(updated.getTitle()).isEqualTo("New Title");
        org.assertj.core.api.Assertions.assertThat(updated.getProducers()).isEqualTo("New Producer");
        org.assertj.core.api.Assertions.assertThat(updated.getStudios()).isEqualTo("Original Studio");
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
        MovieRequest original = new MovieRequest(
                1990, "The Blob", "Tri-Star", "Jack H. Harris", true);
        MovieRequest remake = new MovieRequest(
                2015, "The Blob", "Some Studio", "Someone Else", false);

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
        MovieRequest movie1 = new MovieRequest(
                1995, "Movie One", "Same Studio", "Same Producer", true);
        MovieRequest movie2 = new MovieRequest(
                1995, "Movie Two", "Same Studio", "Same Producer", false);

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

    private void assertMovieCountInDatabase(int expectedCount) {
        org.assertj.core.api.Assertions.assertThat(movieRepository.findAll()).hasSize(expectedCount);
    }
}