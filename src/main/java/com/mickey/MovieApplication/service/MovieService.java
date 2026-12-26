package com.mickey.MovieApplication.service;

import com.mickey.MovieApplication.dto.MovieRequest;
import com.mickey.MovieApplication.dto.MovieResponse;
import com.mickey.MovieApplication.entity.Movie;
import com.mickey.MovieApplication.repository.MovieRepository;
import com.mickey.MovieApplication.repository.ShowRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;
    private final ShowRepository showRepository;

    private MovieResponse toMapper(Movie movie) {
        return new MovieResponse(
                movie.getId(), movie.getTitle(), movie.getDescription(),
                movie.getGenre(), movie.getLanguage(), movie.getDuration(),
                movie.getReleaseDate()
        );
    }

    private MovieResponse mapAndSave(MovieRequest request, Movie movie) {
        movie.setTitle(request.title().trim());
        movie.setDescription(request.description());
        movie.setGenre(request.genre());
        movie.setLanguage(request.language().trim());
        movie.setDuration(request.duration());
        movie.setReleaseDate(request.releaseDate());

        return toMapper(movieRepository.save(movie));
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll().stream()
                .map(this::toMapper).toList();
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> searchMovies(String query) {
        if (query == null || query.isBlank()) {
            return getAllMovies();
        }

        String keyword = query.trim().toLowerCase(Locale.ROOT);

        return movieRepository.findAll().stream()
                .filter(movie ->
                        (movie.getTitle() != null
                                && movie.getTitle().toLowerCase(Locale.ROOT)
                                .contains(keyword))
                        || (movie.getLanguage() != null
                                && movie.getLanguage().toLowerCase(Locale.ROOT)
                                .contains(keyword))
                        || (movie.getGenre() != null
                                && movie.getGenre().stream().anyMatch(
                                        genre -> genre.name().toLowerCase(Locale.ROOT)
                                                .contains(keyword)
                                ))
                )
                .map(this::toMapper).toList();
    }

    @Transactional
    public MovieResponse createMovie(MovieRequest request) {
        if (movieRepository.existsByTitleIgnoreCase(request.title().trim())) {
            throw new IllegalStateException("Movie already exists");
        }

        return mapAndSave(request, new Movie());
    }

    @Transactional
    public MovieResponse updateMovie(Long id, MovieRequest request) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Movie not found")
                );

        movieRepository.findByTitleIgnoreCase(request.title().trim())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalStateException(
                            "Another movie with the same title already exists"
                    );
                });

        return mapAndSave(request, movie);
    }

    @Transactional
    public void deleteMovie(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Movie not found")
                );

        if (showRepository.existsByMovieId(id)) {
            throw new IllegalStateException(
                    "Cannot delete a movie that has scheduled shows"
            );
        }

        movieRepository.delete(movie);
    }
}
