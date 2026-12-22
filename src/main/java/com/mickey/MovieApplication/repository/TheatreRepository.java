package com.mickey.MovieApplication.repository;

import com.mickey.MovieApplication.entity.Theatre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TheatreRepository extends JpaRepository<Theatre, Long> {
    boolean existsByTheatreNameIgnoreCaseAndLocationIgnoreCase(String theatreName, String location);
    List<Theatre> findByLocationIgnoreCase(String location);
}