package com.outsera.challenge.controller;


import com.outsera.challenge.domain.Movie;
import com.outsera.challenge.dto.MovieRequest;
import com.outsera.challenge.dto.MovieResponse;
import com.outsera.challenge.service.MovieService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping
    public ResponseEntity<List<MovieResponse>> findAll() {
        List<MovieResponse> movies = movieService.findAll().stream()
                .map(MovieResponse::from)
                .toList();
        return ResponseEntity.ok(movies);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> findById(@PathVariable Long id) {
        Movie movie = movieService.findById(id);
        return ResponseEntity.ok(MovieResponse.from(movie));
    }

    @PostMapping
    public ResponseEntity<MovieResponse> create(@Valid @RequestBody MovieRequest request) {
        Movie created = movieService.create(request);
        return ResponseEntity
                .created(URI.create("/api/v1/movies/" + created.getId()))
                .body(MovieResponse.from(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MovieResponse> update(@PathVariable Long id, @RequestBody MovieRequest request) {
        Movie updated = movieService.update(id, request);
        return ResponseEntity.ok(MovieResponse.from(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        movieService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<MovieResponse> patch(@PathVariable Long id, @RequestBody MovieRequest request) {
        Movie patched = movieService.patch(id, request);
        return ResponseEntity.ok(MovieResponse.from(patched));
    }
}