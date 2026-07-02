package com.outsera.challenge.service;

import com.outsera.challenge.domain.Movie;
import com.outsera.challenge.dto.MovieRequest;
import com.outsera.challenge.exception.MovieNotFoundException;
import com.outsera.challenge.repository.MovieRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie createMovie(Long id, int year, String title, String studios, String producers, boolean winner) {
        Movie movie = new Movie(year, title, studios, producers, winner);
        movie.setId(id);
        return movie;
    }

    @Test
    @DisplayName("findAll deve retornar lista vazia quando não há filmes")
    void testFindAllRetornaListaVaziaQuandoNaoHaFilmes() {
        when(movieRepository.findAll()).thenReturn(List.of());

        List<Movie> result = movieService.findAll();

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findAll deve retornar todos os filmes do repositório")
    void testFindAllRetornaTodosOsFilmes() {
        Movie movie1 = createMovie(1L, 1980, "Movie A", "Studio A", "Producer A", true);
        Movie movie2 = createMovie(2L, 1990, "Movie B", "Studio B", "Producer B", false);
        when(movieRepository.findAll()).thenReturn(List.of(movie1, movie2));

        List<Movie> result = movieService.findAll();

        assertThat(result).hasSize(2).containsExactly(movie1, movie2);
    }

    @Test
    @DisplayName("findById deve retornar o filme quando existir")
    void testFindByIdRetornaFilmeExistente() {
        Movie movie = createMovie(1L, 1985, "Rambo", "Tri-Star", "Buzz Feitshans", true);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        Movie result = movieService.findById(1L);

        assertThat(result).isEqualTo(movie);
    }

    @Test
    @DisplayName("findById deve lançar MovieNotFoundException quando o filme não existir")
    void testFindByIdLancaExcecaoQuandoNaoExiste() {
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> movieService.findById(999L))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    @DisplayName("create deve construir o Movie a partir do request e salvar no repositório")
    void testCreateConstroiMovieESalva() {
        MovieRequest request = new MovieRequest(
                2000, "Battlefield Earth", "Warner Bros.", "Jonathan D. Krane", true);
        when(movieRepository.save(any(Movie.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Movie result = movieService.create(request);

        assertThat(result.getYear()).isEqualTo(2000);
        assertThat(result.getTitle()).isEqualTo("Battlefield Earth");
        assertThat(result.getStudios()).isEqualTo("Warner Bros.");
        assertThat(result.getProducers()).isEqualTo("Jonathan D. Krane");
        assertThat(result.getWinner()).isTrue();

        ArgumentCaptor<Movie> captor = ArgumentCaptor.forClass(Movie.class);
        verify(movieRepository).save(captor.capture());
        assertThat(captor.getValue().getTitle()).isEqualTo("Battlefield Earth");
    }

    @Test
    @DisplayName("update deve substituir todos os campos do filme existente")
    void testUpdateSubstituiTodosOsCampos() {
        Movie existing = createMovie(1L, 1995, "Showgirls", "MGM", "Charles Evans", false);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(movieRepository.save(any(Movie.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MovieRequest request = new MovieRequest(
                1996, "Showgirls Redux", "MGM Studios", "New Producer", true);

        Movie result = movieService.update(1L, request);

        assertThat(result.getYear()).isEqualTo(1996);
        assertThat(result.getTitle()).isEqualTo("Showgirls Redux");
        assertThat(result.getStudios()).isEqualTo("MGM Studios");
        assertThat(result.getProducers()).isEqualTo("New Producer");
        assertThat(result.getWinner()).isTrue();
        verify(movieRepository).save(existing);
    }

    @Test
    @DisplayName("update deve lançar MovieNotFoundException quando o filme não existir")
    void testUpdateLancaExcecaoQuandoNaoExiste() {
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());
        MovieRequest request = new MovieRequest(2000, "Ghost", "Studio", "Producer", false);

        assertThatThrownBy(() -> movieService.update(999L, request))
                .isInstanceOf(MovieNotFoundException.class);

        verify(movieRepository, never()).save(any());
    }

    @Test
    @DisplayName("patch deve atualizar apenas o campo enviado, mantendo os demais intactos")
    void testPatchAtualizaApenasCampoEnviado() {
        Movie existing = createMovie(1L, 1995, "Showgirls", "MGM", "Charles Evans", false);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(movieRepository.save(any(Movie.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MovieRequest patchRequest = new MovieRequest(null, null, null, null, true);

        Movie result = movieService.patch(1L, patchRequest);

        assertThat(result.getWinner()).isTrue();
        assertThat(result.getYear()).isEqualTo(1995);
        assertThat(result.getTitle()).isEqualTo("Showgirls");
        assertThat(result.getStudios()).isEqualTo("MGM");
        assertThat(result.getProducers()).isEqualTo("Charles Evans");
    }

    @Test
    @DisplayName("patch com todos os campos null não deve alterar o filme")
    void testPatchSemCamposNaoAlteraFilme() {
        Movie existing = createMovie(1L, 2000, "Unchanged", "Studio X", "Producer Y", true);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(movieRepository.save(any(Movie.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MovieRequest emptyPatch = new MovieRequest(null, null, null, null, null);

        Movie result = movieService.patch(1L, emptyPatch);

        assertThat(result.getYear()).isEqualTo(2000);
        assertThat(result.getTitle()).isEqualTo("Unchanged");
        assertThat(result.getStudios()).isEqualTo("Studio X");
        assertThat(result.getProducers()).isEqualTo("Producer Y");
        assertThat(result.getWinner()).isTrue();
    }

    @Test
    @DisplayName("patch deve atualizar múltiplos campos enviados, mantendo os demais")
    void testPatchAtualizaMultiplosCampos() {
        Movie existing = createMovie(1L, 1990, "Original", "Original Studio", "Original Producer", false);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(movieRepository.save(any(Movie.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MovieRequest patchRequest = new MovieRequest(null, "New Title", null, "New Producer", null);

        Movie result = movieService.patch(1L, patchRequest);

        assertThat(result.getTitle()).isEqualTo("New Title");
        assertThat(result.getProducers()).isEqualTo("New Producer");
        assertThat(result.getStudios()).isEqualTo("Original Studio");
        assertThat(result.getYear()).isEqualTo(1990);
        assertThat(result.getWinner()).isFalse();
    }

    @Test
    @DisplayName("patch deve lançar MovieNotFoundException quando o filme não existir")
    void testPatchLancaExcecaoQuandoNaoExiste() {
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());
        MovieRequest patchRequest = new MovieRequest(null, "Any Title", null, null, null);

        assertThatThrownBy(() -> movieService.patch(999L, patchRequest))
                .isInstanceOf(MovieNotFoundException.class);

        verify(movieRepository, never()).save(any());
    }

    @Test
    @DisplayName("delete deve remover o filme quando existir")
    void testDeleteRemoveFilmeExistente() {
        Movie existing = createMovie(1L, 1997, "The Postman", "Warner Bros.", "Kevin Costner", true);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(existing));

        movieService.delete(1L);

        verify(movieRepository).delete(existing);
    }

    @Test
    @DisplayName("delete deve lançar MovieNotFoundException quando o filme não existir")
    void testDeleteLancaExcecaoQuandoNaoExiste() {
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> movieService.delete(999L))
                .isInstanceOf(MovieNotFoundException.class);

        verify(movieRepository, never()).delete(any());
    }
}