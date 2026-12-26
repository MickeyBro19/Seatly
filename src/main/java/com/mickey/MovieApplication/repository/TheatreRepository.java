package com.mickey.MovieApplication.repository;

import com.mickey.MovieApplication.entity.Theatre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TheatreRepository extends JpaRepository<Theatre, Long> {

    boolean existsByTheatreNameIgnoreCaseAndLocationIgnoreCase(
            String theatreName,
            String location
    );

    boolean existsByTheatreNameIgnoreCaseAndLocationIgnoreCaseAndIdNot(
            String theatreName,
            String location,
            Long id
    );

    List<Theatre> findByLocationIgnoreCase(String location);
}
