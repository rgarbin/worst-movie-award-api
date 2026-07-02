package com.outsera.challenge.integracao;

import com.outsera.challenge.domain.Movie;
import com.outsera.challenge.repository.MovieRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ProducerIntervalControllerIntegrationTest {

    private static final String ENDPOINT = "/movies/producers/award-intervals";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @BeforeEach
    void testSetUp() {
        movieRepository.deleteAll();
    }

    @AfterEach
    void testTearDown() {
        movieRepository.deleteAll();
    }

    private void persistWinner(int year, String title, String producers) {
        movieRepository.save(new Movie(year, title, "Studio", producers, true));
    }

    private void persistNonWinner(int year, String title, String producers) {
        movieRepository.save(new Movie(year, title, "Studio", producers, false));
    }

    @Test
    @DisplayName("deve retornar min e max vazios quando não há filmes vencedores")
    void testRetornaListasVaziasQuandoNaoHaVencedores() throws Exception {
        mockMvc.perform(get(ENDPOINT))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.min", hasSize(0)))
                .andExpect(jsonPath("$.max", hasSize(0)));
    }

    @Test
    @DisplayName("deve ignorar filmes não vencedores no cálculo")
    void testIgnoraFilmesNaoVencedores() throws Exception {
        persistNonWinner(1990, "Nominated Only", "Someone");
        persistNonWinner(1995, "Nominated Only 2", "Someone");

        mockMvc.perform(get(ENDPOINT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.min", hasSize(0)))
                .andExpect(jsonPath("$.max", hasSize(0)));
    }

    @Test
    @DisplayName("reproduz o exemplo da especificação: Joel Silver (min) e Matthew Vaughn (max)")
    void testReproduzExemploDaEspecificacao() throws Exception {
        // Joel Silver: intervalo mínimo de 1 ano (1990 -> 1991)
        persistWinner(1990, "Movie A", "Joel Silver");
        persistWinner(1991, "Movie B", "Joel Silver");

        // Matthew Vaughn: intervalo máximo de 13 anos (2002 -> 2015)
        persistWinner(2002, "Movie C", "Matthew Vaughn");
        persistWinner(2015, "Movie D", "Matthew Vaughn");

        mockMvc.perform(get(ENDPOINT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.min", hasSize(1)))
                .andExpect(jsonPath("$.min[0].producer", is("Joel Silver")))
                .andExpect(jsonPath("$.min[0].interval", is(1)))
                .andExpect(jsonPath("$.min[0].previousWin", is(1990)))
                .andExpect(jsonPath("$.min[0].followingWin", is(1991)))
                .andExpect(jsonPath("$.max", hasSize(1)))
                .andExpect(jsonPath("$.max[0].producer", is("Matthew Vaughn")))
                .andExpect(jsonPath("$.max[0].interval", is(13)))
                .andExpect(jsonPath("$.max[0].previousWin", is(2002)))
                .andExpect(jsonPath("$.max[0].followingWin", is(2015)));
    }

    @Test
    @DisplayName("deve retornar múltiplos produtores empatados no min e no max")
    void testRetornaEmpatesNoMinENoMax() throws Exception {
        // dois produtores com intervalo mínimo de 1 ano
        persistWinner(1980, "Movie A", "Producer A");
        persistWinner(1981, "Movie B", "Producer A");
        persistWinner(1985, "Movie C", "Producer B");
        persistWinner(1986, "Movie D", "Producer B");

        // dois produtores com intervalo máximo de 20 anos
        persistWinner(1990, "Movie E", "Producer C");
        persistWinner(2010, "Movie F", "Producer C");
        persistWinner(1995, "Movie G", "Producer D");
        persistWinner(2015, "Movie H", "Producer D");

        mockMvc.perform(get(ENDPOINT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.min", hasSize(2)))
                .andExpect(jsonPath("$.min[*].producer", containsInAnyOrder("Producer A", "Producer B")))
                .andExpect(jsonPath("$.min[*].interval", everyItem(is(1))))
                .andExpect(jsonPath("$.max", hasSize(2)))
                .andExpect(jsonPath("$.max[*].producer", containsInAnyOrder("Producer C", "Producer D")))
                .andExpect(jsonPath("$.max[*].interval", everyItem(is(20))));
    }

    @Test
    @DisplayName("deve ignorar produtores com apenas uma vitória")
    void testIgnoraProdutorComUmaVitoria() throws Exception {
        persistWinner(2000, "Solo Winner Movie", "Solo Producer");
        persistWinner(1990, "Movie A", "Recurring Producer");
        persistWinner(1993, "Movie B", "Recurring Producer");

        mockMvc.perform(get(ENDPOINT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.min[0].producer", is("Recurring Producer")))
                .andExpect(jsonPath("$.min[*].producer", not(hasItem("Solo Producer"))))
                .andExpect(jsonPath("$.max[*].producer", not(hasItem("Solo Producer"))));
    }

    @Test
    @DisplayName("deve separar corretamente produtores múltiplos no mesmo filme (vírgula e 'and')")
    void testSeparaProdutoresMultiplosNoMesmoFilme() throws Exception {
        persistWinner(2000, "Movie A", "Producer X, Producer Y and Producer Z");
        persistWinner(2003, "Movie B", "Producer Y");

        mockMvc.perform(get(ENDPOINT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.max[0].producer", is("Producer Y")))
                .andExpect(jsonPath("$.max[0].interval", is(3)))
                .andExpect(jsonPath("$.max[0].previousWin", is(2000)))
                .andExpect(jsonPath("$.max[0].followingWin", is(2003)));
    }

    @Test
    @DisplayName("produtor com 3+ vitórias gera múltiplos intervalos, e min/max consideram todos eles")
    void testProdutorComTresVitoriasGeraMultiplosIntervalos() throws Exception {
        // intervalos: 1985->1990 (5), 1990->2000 (10)
        persistWinner(1985, "Movie A", "Serial Winner");
        persistWinner(1990, "Movie B", "Serial Winner");
        persistWinner(2000, "Movie C", "Serial Winner");

        mockMvc.perform(get(ENDPOINT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.min[0].producer", is("Serial Winner")))
                .andExpect(jsonPath("$.min[0].interval", is(5)))
                .andExpect(jsonPath("$.max[0].producer", is("Serial Winner")))
                .andExpect(jsonPath("$.max[0].interval", is(10)));
    }
}