package com.outsera.challenge.repository;

import com.outsera.challenge.domain.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    List<Movie> findByWinnerTrue();
    boolean existsByTitleAndYear(String title, Integer year);
}
