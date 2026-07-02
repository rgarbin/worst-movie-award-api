package com.outsera.challenge.service;


import com.outsera.challenge.domain.Movie;
import com.outsera.challenge.dto.MovieRequest;
import com.outsera.challenge.exception.DuplicateMovieException;
import com.outsera.challenge.exception.MovieNotFoundException;
import com.outsera.challenge.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public List<Movie> findAll() {
        return movieRepository.findAll();
    }

    public Movie findById(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
    }

    public Movie create(MovieRequest request) {
        if (movieRepository.existsByTitleAndYear(request.title(), request.year())) {
            throw new DuplicateMovieException(request.year(), request.title());
        }

        Movie movie = new Movie(
                request.year(),
                request.title(),
                request.studios(),
                request.producers(),
                request.winner()
        );
        return movieRepository.save(movie);
    }

    public Movie update(Long id, MovieRequest request) {
        Movie movie = findById(id);
        movie.setYear(request.year());
        movie.setTitle(request.title());
        movie.setStudios(request.studios());
        movie.setProducers(request.producers());
        movie.setWinner(request.winner());
        return movieRepository.save(movie);
    }

    public void delete(Long id) {
        Movie movie = findById(id);
        movieRepository.delete(movie);
    }

    public Movie patch(Long id, MovieRequest request) {
        Movie movie = findById(id);

        if (request.year() != null) {
            movie.setYear(request.year());
        }
        if (request.title() != null) {
            movie.setTitle(request.title());
        }
        if (request.studios() != null) {
            movie.setStudios(request.studios());
        }
        if (request.producers() != null) {
            movie.setProducers(request.producers());
        }
        if (request.winner() != null) {
            movie.setWinner(request.winner());
        }

        return movieRepository.save(movie);
    }
}
