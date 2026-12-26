package com.mickey.MovieApplication.repository;

import com.mickey.MovieApplication.entity.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    Optional<Movie> findByTitleIgnoreCase(String title);

    boolean existsByTitleIgnoreCase(String title);

    @Query("""
        SELECT m
        FROM Movie m
        WHERE LOWER(m.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(m.language) LIKE LOWER(CONCAT('%', :keyword, '%'))
    """)
    Page<Movie> searchByTitleOrLanguage(
            @Param("keyword") String keyword,
            Pageable pageable
    );
}
