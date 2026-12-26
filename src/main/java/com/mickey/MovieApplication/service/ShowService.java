package com.mickey.MovieApplication.service;

import com.mickey.MovieApplication.dto.MovieResponse;
import com.mickey.MovieApplication.dto.ShowRequest;
import com.mickey.MovieApplication.dto.ShowResponse;
import com.mickey.MovieApplication.dto.TheatreResponse;
import com.mickey.MovieApplication.entity.Movie;
import com.mickey.MovieApplication.entity.Show;
import com.mickey.MovieApplication.entity.Theatre;
import com.mickey.MovieApplication.repository.BookingRepository;
import com.mickey.MovieApplication.repository.MovieRepository;
import com.mickey.MovieApplication.repository.ShowRepository;
import com.mickey.MovieApplication.repository.TheatreRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ShowService {

    private final ShowRepository showRepository;
    private final MovieRepository movieRepository;
    private final TheatreRepository theatreRepository;
    private final BookingRepository bookingRepository;

    private ShowResponse toMapper(Show show) {
        Movie movie = show.getMovie();
        MovieResponse movieResponse = new MovieResponse(
                movie.getId(), movie.getTitle(), movie.getDescription(),
                movie.getGenre(), movie.getLanguage(), movie.getDuration(),
                movie.getReleaseDate()
        );

        Theatre theatre = show.getTheatre();
        TheatreResponse theatreResponse = new TheatreResponse(
                theatre.getId(), theatre.getTheatreName(),
                theatre.getLocation(), theatre.getCapacity(),
                theatre.getScreenType()
        );

        return new ShowResponse(
                show.getId(), show.getShowtime(), show.getPrice(),
                movieResponse, theatreResponse
        );
    }

    private ShowResponse mapAndSave(ShowRequest request, Show show) {
        Movie movie = movieRepository.findById(request.movieId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Movie not found")
                );

        Theatre theatre = theatreRepository.findById(request.theatreId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Theatre not found")
                );

        show.setShowtime(request.showTime());
        show.setPrice(request.price());
        show.setMovie(movie);
        show.setTheatre(theatre);

        return toMapper(showRepository.save(show));
    }

    @Transactional(readOnly = true)
    public List<ShowResponse> getShows(
            String movieName,
            String theatreName
    ) {
        boolean hasMovie = movieName != null && !movieName.isBlank();
        boolean hasTheatre = theatreName != null && !theatreName.isBlank();

        List<Show> shows;

        if (hasMovie && hasTheatre) {
            shows = showRepository
                    .findByMovieTitleContainingIgnoreCaseAndTheatreTheatreNameContainingIgnoreCase(
                            movieName.trim(), theatreName.trim()
                    );
        } else if (hasMovie) {
            shows = showRepository
                    .findByMovieTitleContainingIgnoreCase(movieName.trim());
        } else if (hasTheatre) {
            shows = showRepository
                    .findByTheatreTheatreNameContainingIgnoreCase(theatreName.trim());
        } else {
            shows = showRepository.findAll();
        }

        return shows.stream().map(this::toMapper).toList();
    }

    @Transactional
    public ShowResponse createShow(ShowRequest request) {
        if (showRepository.existsByTheatreIdAndShowtime(
                request.theatreId(), request.showTime()
        )) {
            throw new IllegalStateException(
                    "A show is already scheduled in this theatre at this time"
            );
        }

        return mapAndSave(request, new Show());
    }

    @Transactional
    public ShowResponse updateShow(Long id, ShowRequest request) {
        Show show = showRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Show not found")
                );

        if (bookingRepository.existsByShowId(id)) {
            boolean movieChanged =
                    !show.getMovie().getId().equals(request.movieId());

            boolean theatreChanged =
                    !show.getTheatre().getId().equals(request.theatreId());

            boolean showtimeChanged =
                    !show.getShowtime().equals(request.showTime());

            boolean priceChanged =
                    show.getPrice().compareTo(request.price()) != 0;

            if (movieChanged || theatreChanged || showtimeChanged || priceChanged) {
                throw new IllegalStateException(
                        "Cannot modify a show after bookings have been created"
                );
            }
        }

        boolean scheduleExists =
                showRepository.existsByTheatreIdAndShowtimeAndIdNot(
                        request.theatreId(), request.showTime(), id
                );

        if (scheduleExists) {
            throw new IllegalStateException(
                    "A show is already scheduled in this theatre at this time"
            );
        }

        return mapAndSave(request, show);
    }

    @Transactional
    public void deleteShow(Long id) {
        if (!showRepository.existsById(id)) {
            throw new EntityNotFoundException("Show not found");
        }

        if (bookingRepository.existsByShowId(id)) {
            throw new IllegalStateException(
                    "Cannot delete a show that already has bookings"
            );
        }

        showRepository.deleteById(id);
    }
}
