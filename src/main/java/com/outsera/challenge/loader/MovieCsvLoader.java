package com.outsera.challenge.loader;

import com.outsera.challenge.domain.Movie;
import com.outsera.challenge.repository.MovieRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class MovieCsvLoader implements ApplicationRunner {

    private static final int EXPECTED_COLUMNS = 5;
    private static final int MIN_VALID_YEAR = 1900;
    private static final int MAX_VALID_YEAR = 2100;
    private static final Logger log = LoggerFactory.getLogger(MovieCsvLoader.class);

    private final MovieRepository movieRepository;
    private final String csvFileName;

    public MovieCsvLoader(MovieRepository movieRepository,
                          @Value("${app.movie-csv-file:movielist.csv}") String csvFileName) {
        this.movieRepository = movieRepository;
        this.csvFileName = csvFileName;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        var resource = new ClassPathResource(csvFileName);
        List<Movie> movies = new ArrayList<>();
        int skipped = 0;

        try (var reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            reader.readLine();

            String line;
            while ((line = reader.readLine()) != null) {
                Optional<Movie> movie = parseLine(line);
                if (movie.isPresent()) {
                    movies.add(movie.get());
                } else {
                    skipped++;
                    log.warn("Skipped malformed CSV line: {}", line);
                }
            }
        }

        movieRepository.saveAll(movies);

        log.info("CSV load finished: {} movies loaded, {} lines skipped", movies.size(), skipped);
    }

    private Optional<Movie> parseLine(String line) {
        if (line == null || line.isBlank()) {
            return Optional.empty();
        }

        var columns = line.split(";", -1);

        if (columns.length < EXPECTED_COLUMNS) {
            return Optional.empty();
        }

        try {
            Integer year = Integer.parseInt(columns[0].trim());
            String title = columns[1].trim();
            String studios = columns[2].trim();
            String producers = columns[3].trim();
            Boolean winner = "yes".equalsIgnoreCase(columns[4].trim());

            if (year < MIN_VALID_YEAR || year > MAX_VALID_YEAR) {
                return Optional.empty();
            }
            if (title.isEmpty()) {
                return Optional.empty();
            }
            if (producers.isEmpty()) {
                return Optional.empty();
            }

            return Optional.of(new Movie(year, title, studios, producers, winner));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}