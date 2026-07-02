package com.outsera.challenge.dto;

public record MovieResponse(
        Long id,
        Integer year,
        String title,
        String studios,
        String producers,
        Boolean winner
) {
    public static MovieResponse from(com.outsera.challenge.domain.Movie movie) {
        return new MovieResponse(
                movie.getId(),
                movie.getYear(),
                movie.getTitle(),
                movie.getStudios(),
                movie.getProducers(),
                movie.getWinner()
        );
    }
}
