package com.outsera.challenge.loader;

import com.outsera.challenge.domain.Movie;
import com.outsera.challenge.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Component
public class MovieCsvLoader implements ApplicationRunner {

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

        try (var reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            reader.readLine(); // pula header

            String line;
            while ((line = reader.readLine()) != null) {
                parseLine(line).ifPresent(movieRepository::save);
            }
        }
    }

    private java.util.Optional<Movie> parseLine(String line) {
        try {
            var columns = line.split(";", -1);
            var movie = new Movie(
                    Integer.parseInt(columns[0].trim()),
                    columns[1].trim(),
                    columns[2].trim(),
                    columns[3].trim(),
                    "yes".equalsIgnoreCase(columns[4].trim())
            );
            return java.util.Optional.of(movie);
        } catch (Exception e) {
            return java.util.Optional.empty();
        }
    }
}