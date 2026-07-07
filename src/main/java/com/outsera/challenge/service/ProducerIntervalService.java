package com.outsera.challenge.service;

import com.outsera.challenge.dto.MinMaxCollector;
import com.outsera.challenge.dto.ProducerInterval;
import com.outsera.challenge.dto.ProducerIntervalResponse;
import com.outsera.challenge.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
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
        return movieRepository.findByWinnerTrue().stream()
                .flatMap(movie -> Arrays.stream(movie.getProducers().split(PRODUCERS_SEPARATOR_REGEX))
                        .map(String::trim)
                        .filter(name -> !name.isEmpty())
                        .map(producer -> Map.entry(producer, movie.getYear())))
                .collect(Collectors.groupingBy(Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toList())))
                .entrySet().stream()
                .filter(entry -> entry.getValue().size() >= 2)
                .flatMap(entry -> toIntervals(entry.getKey(), entry.getValue().stream().sorted().toList()))
                .collect(new MinMaxCollector());
    }

    private Stream<ProducerInterval> toIntervals(String producer, List<Integer> years) {
        return IntStream.range(1, years.size())
                .mapToObj(i -> new ProducerInterval(producer, years.get(i) - years.get(i - 1), years.get(i - 1), years.get(i)));
    }
}