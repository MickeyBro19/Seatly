package com.mickey.MovieApplication.repository;

import com.mickey.MovieApplication.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    Optional<Movie> findByTitleIgnoreCase(String title);

    boolean existsByTitleIgnoreCase(String title);
}
