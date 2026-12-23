package com.mickey.MovieApplication.service;

import com.mickey.MovieApplication.dto.MovieRequest;
import com.mickey.MovieApplication.dto.MovieResponse;
import com.mickey.MovieApplication.entity.Movie;
import com.mickey.MovieApplication.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MovieService {
    private final MovieRepository movieRepository;

    private MovieResponse toMapper(Movie movie) {
        return new MovieResponse(movie.getId(), movie.getTitle(), movie.getDescription(), movie.getGenre(), movie.getLanguage(), movie.getDuration(), movie.getReleaseDate());
    }

    @NonNull
    private MovieResponse mapAndSave(MovieRequest movieRequest, Movie movie) {
        movie.setTitle(movieRequest.title());
        movie.setDescription(movieRequest.description());
        movie.setGenre(movieRequest.genre());
        movie.setLanguage(movieRequest.language());
        movie.setDuration(movieRequest.duration());
        movie.setReleaseDate(movieRequest.releaseDate());
        return toMapper(movieRepository.save(movie));
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll().stream().map(this :: toMapper).toList();
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> searchMovies(String query) {
        if (query == null || query.isBlank()) {
            return getAllMovies();
        }
        String keyword = query.trim().toLowerCase();
        return movieRepository.findAll().stream()
                              .filter(m ->
                                              (m.getTitle() != null && m.getTitle().toLowerCase().contains(keyword)) ||
                                                      (m.getLanguage() != null && m.getLanguage().toLowerCase().contains(keyword)) ||
                                                      (m.getGenre() != null && m.getGenre().stream().anyMatch(g -> g.name().toLowerCase().contains(keyword))))
                              .map(this :: toMapper).toList();
    }

    @Transactional
    public MovieResponse createMovie(MovieRequest movieRequest) {
        if (movieRepository.existsByTitleIgnoreCase(movieRequest.title())) {
            throw new RuntimeException("Movie Already Exists");
        }
        Movie movie = new Movie();
        return mapAndSave(movieRequest, movie);
    }

    @Transactional
    public MovieResponse updateMovie(Long id, MovieRequest movieRequest) {
        Movie movie = movieRepository.findById(id).orElseThrow(() -> new RuntimeException("Movie don't exist"));
        movieRepository.findByTitleIgnoreCase(movieRequest.title()).filter(m -> ! m.getId().equals(id)).ifPresent(m -> {
            throw new RuntimeException("Another Movie with same name Already Exists");
        });
        return mapAndSave(movieRequest, movie);
    }

    @Transactional
    public void deleteMovie(Long id) {
        movieRepository.delete(movieRepository.findById(id).orElseThrow(() -> new RuntimeException("Movie don't exist")));
    }
}
