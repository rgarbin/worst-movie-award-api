package com.outsera.challenge.integracao;

import com.outsera.challenge.domain.Movie;
import com.outsera.challenge.repository.MovieRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
abstract class AbstractMovieIntegrationTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected MovieRepository movieRepository;

    @Autowired
    protected ObjectMapper objectMapper;

    @BeforeEach
    void testSetUp() {
        movieRepository.deleteAll();
    }

    @AfterEach
    void testTearDown() {
        movieRepository.deleteAll();
    }

    protected Movie persistMovie(int year, String title, String studios, String producers, boolean winner) {
        return movieRepository.save(new Movie(year, title, studios, producers, winner));
    }

    protected void assertMovieCountInDatabase(int expectedCount) {
        assertThat(movieRepository.findAll()).hasSize(expectedCount);
    }
}