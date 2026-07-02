package com.outsera.challenge.service;

import com.outsera.challenge.domain.Movie;
import com.outsera.challenge.dto.ProducerInterval;
import com.outsera.challenge.dto.ProducerIntervalResponse;
import com.outsera.challenge.repository.MovieRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProducerIntervalServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private ProducerIntervalService service;

    private Movie createMovie(int year, String producers) {
        return new Movie(year, "Some Title", "Some Studio", producers, true);
    }

    @Test
    @DisplayName("deve retornar min e max vazios quando não há filmes vencedores")
    void testDeveRetornarListasVaziasQuandoNaoHaVencedores() {
        when(movieRepository.findByWinnerTrue()).thenReturn(List.of());

        ProducerIntervalResponse response = service.calculate();

        assertThat(response.min()).isEmpty();
        assertThat(response.max()).isEmpty();
    }

    @Test
    @DisplayName("produtor com apenas 1 vitória não deve gerar intervalo")
    void testProdutorComUmaVitoriaNaoGeraIntervalo() {
        when(movieRepository.findByWinnerTrue())
                .thenReturn(List.of(createMovie(2000, "Solo Producer")));

        ProducerIntervalResponse response = service.calculate();

        assertThat(response.min()).isEmpty();
        assertThat(response.max()).isEmpty();
    }

    @Test
    @DisplayName("produtor com 2 vitórias gera exatamente 1 intervalo correto")
    void testProdutorComDuasVitoriasGeraUmIntervalo() {
        when(movieRepository.findByWinnerTrue()).thenReturn(List.of(
                createMovie(1990, "Joel Silver"),
                createMovie(1991, "Joel Silver")
        ));

        ProducerIntervalResponse response = service.calculate();

        assertThat(response.min()).hasSize(1);
        ProducerInterval interval = response.min().get(0);
        assertThat(interval.producer()).isEqualTo("Joel Silver");
        assertThat(interval.interval()).isEqualTo(1);
        assertThat(interval.previousWin()).isEqualTo(1990);
        assertThat(interval.followingWin()).isEqualTo(1991);
    }

    @Test
    @DisplayName("produtor com 3 vitórias gera 2 intervalos consecutivos")
    void testProdutorComTresVitoriasGeraDoisIntervalos() {
        when(movieRepository.findByWinnerTrue()).thenReturn(List.of(
                createMovie(1985, "Serial Winner"),
                createMovie(1990, "Serial Winner"),
                createMovie(2000, "Serial Winner")
        ));

        List<ProducerInterval> max = service.calculate().max();

        assertThat(max).hasSize(1);
        assertThat(max.get(0).interval()).isEqualTo(10);
        assertThat(max.get(0).previousWin()).isEqualTo(1990);
        assertThat(max.get(0).followingWin()).isEqualTo(2000);
    }

    @Test
    @DisplayName("anos fora de ordem no CSV devem ser ordenados antes do cálculo")
    void testAnosDesordenadosSaoOrdenadosAntesDoCalculo() {
        when(movieRepository.findByWinnerTrue()).thenReturn(List.of(
                createMovie(1995, "Out Of Order"),
                createMovie(1990, "Out Of Order")
        ));

        ProducerInterval interval = service.calculate().min().get(0);

        assertThat(interval.previousWin()).isEqualTo(1990);
        assertThat(interval.followingWin()).isEqualTo(1995);
        assertThat(interval.interval()).isEqualTo(5);
    }

    @Test
    @DisplayName("produtores separados por vírgula devem ser contabilizados individualmente")
    void testSeparaProdutoresPorVirgula() {
        when(movieRepository.findByWinnerTrue()).thenReturn(List.of(
                createMovie(1990, "Producer A, Producer B"),
                createMovie(1995, "Producer A")
        ));

        ProducerIntervalResponse response = service.calculate();

        assertThat(response.min())
                .extracting(ProducerInterval::producer)
                .containsExactly("Producer A");
    }

    @Test
    @DisplayName("produtores separados por 'and' devem ser contabilizados individualmente")
    void testSeparaProdutoresPorAnd() {
        when(movieRepository.findByWinnerTrue()).thenReturn(List.of(
                createMovie(2000, "Producer X and Producer Y"),
                createMovie(2010, "Producer Y")
        ));

        ProducerIntervalResponse response = service.calculate();

        assertThat(response.max())
                .extracting(ProducerInterval::producer)
                .containsExactly("Producer Y");
    }

    @Test
    @DisplayName("combinação de vírgula e 'and' no mesmo campo deve separar os 3 nomes")
    void testSeparaProdutoresComVirgulaEAndCombinados() {
        when(movieRepository.findByWinnerTrue()).thenReturn(List.of(
                createMovie(2001, "Producer A, Producer B and Producer C"),
                createMovie(2003, "Producer B")
        ));

        ProducerIntervalResponse response = service.calculate();

        assertThat(response.max())
                .extracting(ProducerInterval::producer)
                .containsExactly("Producer B");
    }

    @Test
    @DisplayName("deve retornar múltiplos produtores quando houver empate no menor intervalo")
    void testRetornaTodosOsEmpatadosNoMin() {
        when(movieRepository.findByWinnerTrue()).thenReturn(List.of(
                createMovie(1990, "Producer A"),
                createMovie(1991, "Producer A"),
                createMovie(2000, "Producer B"),
                createMovie(2001, "Producer B")
        ));

        ProducerIntervalResponse response = service.calculate();

        assertThat(response.min())
                .extracting(ProducerInterval::producer)
                .containsExactlyInAnyOrder("Producer A", "Producer B");
    }

    @Test
    @DisplayName("deve retornar múltiplos produtores quando houver empate no maior intervalo")
    void testRetornaTodosOsEmpatadosNoMax() {
        when(movieRepository.findByWinnerTrue()).thenReturn(List.of(
                createMovie(1980, "Producer A"),
                createMovie(1990, "Producer A"),
                createMovie(1985, "Producer B"),
                createMovie(1995, "Producer B")
        ));

        ProducerIntervalResponse response = service.calculate();

        assertThat(response.max())
                .extracting(ProducerInterval::producer)
                .containsExactlyInAnyOrder("Producer A", "Producer B");
    }

    @Test
    @DisplayName("mesmo produtor ganhando duas vezes no mesmo ano gera intervalo 0")
    void testMesmoAnoGeraIntervaloZero() {
        when(movieRepository.findByWinnerTrue()).thenReturn(List.of(
                createMovie(1990, "Producer A"),
                createMovie(1990, "Producer A")
        ));

        ProducerIntervalResponse response = service.calculate();

        assertThat(response.min().get(0).interval()).isEqualTo(0);
    }

    @Test
    @DisplayName("cenário complexo: múltiplos produtores, splits combinados, anos desordenados, empates em min e max, e intervalo zero coexistindo")
    void testCenarioComplexoComMultiplosProdutoresESeparadoresEEmpates() {
        when(movieRepository.findByWinnerTrue()).thenReturn(List.of(
                // Producer A: 3 vitórias, anos fora de ordem -> intervalos 5 (1985->1990) e 10 (1990->2000)
                createMovie(2000, "Producer A"),
                createMovie(1985, "Producer A"),
                createMovie(1990, "Producer A"),

                // Producer B: split combinado (vírgula + "and") + outro filme -> intervalo 3 (2010->2013)
                createMovie(2010, "Producer B, Producer C and Producer D"),
                createMovie(2013, "Producer B"),

                // Producer C: mesmo filme de 2010 acima + outro em 2013 -> intervalo 3 (2010->2013)
                createMovie(2013, "Producer C"),

                // Producer E e F: vitórias no mesmo ano -> intervalo 0 para E (MIN absoluto);
                // F tem só 1 vitória, não gera intervalo
                createMovie(1999, "Producer E"),
                createMovie(1999, "Producer E and Producer F"),

                // Producer G: intervalo máximo de 20 anos (MAX absoluto)
                createMovie(1970, "Producer G"),
                createMovie(1990, "Producer G"),

                // Producer H: solo, 1 vitória só -> nunca deve aparecer em min nem max
                createMovie(2020, "Producer H")
        ));

        ProducerIntervalResponse response = service.calculate();

        // MIN esperado: intervalo 0, apenas Producer E (Producer F tem só 1 vitória, não conta)
        assertThat(response.min())
                .hasSize(1)
                .extracting(ProducerInterval::producer)
                .containsExactly("Producer E");
        assertThat(response.min().get(0).interval()).isEqualTo(0);
        assertThat(response.min().get(0).previousWin()).isEqualTo(1999);
        assertThat(response.min().get(0).followingWin()).isEqualTo(1999);

        // MAX esperado: intervalo 20, apenas Producer G
        assertThat(response.max())
                .hasSize(1)
                .extracting(ProducerInterval::producer)
                .containsExactly("Producer G");
        assertThat(response.max().get(0).interval()).isEqualTo(20);
        assertThat(response.max().get(0).previousWin()).isEqualTo(1970);
        assertThat(response.max().get(0).followingWin()).isEqualTo(1990);

        // Producer H (solo) e Producer F (1 vitória) não podem aparecer no resultado
        List<String> allProducersInResult = Stream.concat(
                response.min().stream().map(ProducerInterval::producer),
                response.max().stream().map(ProducerInterval::producer)
        ).toList();
        assertThat(allProducersInResult).doesNotContain("Producer H", "Producer F");

        // Producer A gerou intervalos 5 e 10 -- nenhum dos dois é o min (0) nem o max (20) global
        assertThat(allProducersInResult).doesNotContain("Producer A");

        // Producer B e C geraram intervalo 3 -- também não é nem min nem max global
        assertThat(allProducersInResult).doesNotContain("Producer B", "Producer C");
    }
}