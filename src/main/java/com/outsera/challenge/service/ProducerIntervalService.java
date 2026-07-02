package com.outsera.challenge.service;

import com.outsera.challenge.domain.Movie;
import com.outsera.challenge.dto.ProducerInterval;
import com.outsera.challenge.dto.ProducerIntervalResponse;
import com.outsera.challenge.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@Service
public class ProducerIntervalService {

    private static final String PRODUCERS_SEPARATOR_REGEX = ",|\\sand\\s";

    private final MovieRepository movieRepository;

    public ProducerIntervalService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public ProducerIntervalResponse calculate() {
        List<Movie> winningMovies = movieRepository.findByWinnerTrue();

        Map<String, List<Integer>> winYearsByProducer = groupWinYearsByProducer(winningMovies);
        List<ProducerInterval> intervals = buildIntervals(winYearsByProducer);

        return buildResponse(intervals);
    }

    private Map<String, List<Integer>> groupWinYearsByProducer(List<Movie> winningMovies) {
        return winningMovies.stream()
                .flatMap(movie -> splitProducers(movie.getProducers()).stream()
                        .map(producer -> Map.entry(producer, movie.getYear())))
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toList())
                ));
    }

    private List<String> splitProducers(String rawProducers) {
        return Arrays.stream(rawProducers.split(PRODUCERS_SEPARATOR_REGEX))
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .toList();
    }

    private List<ProducerInterval> buildIntervals(Map<String, List<Integer>> winYearsByProducer) {
        return winYearsByProducer.entrySet().stream()
                .flatMap(this::buildIntervalsForProducer)
                .toList();
    }

    private Stream<ProducerInterval> buildIntervalsForProducer(Map.Entry<String, List<Integer>> entry) {
        String producer = entry.getKey();
        List<Integer> years = entry.getValue().stream().sorted().toList();

        return IntStream.range(1, years.size())
                .mapToObj(i -> new ProducerInterval(
                        producer,
                        years.get(i) - years.get(i - 1),
                        years.get(i - 1),
                        years.get(i)
                ));
    }

    private ProducerIntervalResponse buildResponse(List<ProducerInterval> intervals) {
        if (intervals.isEmpty()) {
            return new ProducerIntervalResponse(List.of(), List.of());
        }

        int minInterval = intervals.stream().mapToInt(ProducerInterval::interval).min().orElseThrow();
        int maxInterval = intervals.stream().mapToInt(ProducerInterval::interval).max().orElseThrow();

        List<ProducerInterval> min = intervals.stream()
                .filter(interval -> interval.interval() == minInterval)
                .toList();

        List<ProducerInterval> max = intervals.stream()
                .filter(interval -> interval.interval() == maxInterval)
                .toList();

        return new ProducerIntervalResponse(min, max);
    }
}