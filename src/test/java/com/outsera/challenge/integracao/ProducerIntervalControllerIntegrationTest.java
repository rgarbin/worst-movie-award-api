package com.outsera.challenge.integracao;

import com.outsera.challenge.repository.MovieRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_CLASS)
class ProducerIntervalControllerIntegrationTest {

    private static final String ENDPOINT = "/api/v1/movies/producers/award-intervals";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Test
    @DisplayName("CSV oficial deve ter sido carregado no startup e persistido no banco")
    void testCsvOficialFoiCarregadoNoStartup() {
        assertThat(movieRepository.count())
                .as("Esperado que o CSV oficial (movielist.csv) tenha sido carregado no startup")
                .isGreaterThan(0);
    }

    @Test
    @DisplayName("GET /award-intervals deve retornar exatamente o resultado esperado do CSV oficial (min=Joel Silver, max=Matthew Vaughn)")
    void testAwardIntervalsRetornaResultadoExatoDoArquivoOficial() throws Exception {
        mockMvc.perform(get(ENDPOINT))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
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
    @DisplayName("GET /award-intervals deve retornar min=Joel Silver com intervalo 1 (1990 -> 1991)")
    void testAwardIntervalsRetornaMinCorretoDoArquivoOficial() throws Exception {
        mockMvc.perform(get(ENDPOINT))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.min", hasSize(1)))
                .andExpect(jsonPath("$.min[0].producer", is("Joel Silver")))
                .andExpect(jsonPath("$.min[0].interval", is(1)))
                .andExpect(jsonPath("$.min[0].previousWin", is(1990)))
                .andExpect(jsonPath("$.min[0].followingWin", is(1991)));
    }

    @Test
    @DisplayName("GET /award-intervals deve retornar max=Matthew Vaughn com intervalo 13 (2002 -> 2015)")
    void testAwardIntervalsRetornaMaxCorretoDoArquivoOficial() throws Exception {
        mockMvc.perform(get(ENDPOINT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.max", hasSize(1)))
                .andExpect(jsonPath("$.max[0].producer", is("Matthew Vaughn")))
                .andExpect(jsonPath("$.max[0].interval", is(13)))
                .andExpect(jsonPath("$.max[0].previousWin", is(2002)))
                .andExpect(jsonPath("$.max[0].followingWin", is(2015)));
    }

    @Test
    @DisplayName("GET /award-intervals nunca deve retornar producer com string vazia ou espaços em branco")
    void testAwardIntervalsNuncaRetornaProducerVazio() throws Exception {
        mockMvc.perform(get(ENDPOINT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.min[*].producer", everyItem(not(emptyString()))))
                .andExpect(jsonPath("$.max[*].producer", everyItem(not(emptyString()))));
    }

    @Test
    @DisplayName("GET /award-intervals deve garantir que followingWin é sempre maior ou igual a previousWin")
    void testAwardIntervalsMantemOrdemCronologicaDosAnos() throws Exception {
        mockMvc.perform(get(ENDPOINT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.min[0].followingWin", greaterThanOrEqualTo(1990)))
                .andExpect(jsonPath("$.min[0].previousWin", lessThanOrEqualTo(1991)))
                .andExpect(jsonPath("$.max[0].followingWin", greaterThan(2002)));
    }
}