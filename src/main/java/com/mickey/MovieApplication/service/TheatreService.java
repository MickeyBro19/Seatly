package com.mickey.MovieApplication.service;

import com.mickey.MovieApplication.dto.TheatreRequest;
import com.mickey.MovieApplication.dto.TheatreResponse;
import com.mickey.MovieApplication.entity.Booking;
import com.mickey.MovieApplication.entity.Show;
import com.mickey.MovieApplication.entity.Theatre;
import com.mickey.MovieApplication.entity.enums.BookingStatus;
import com.mickey.MovieApplication.repository.BookingRepository;
import com.mickey.MovieApplication.repository.ShowRepository;
import com.mickey.MovieApplication.repository.TheatreRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TheatreService {

    private final TheatreRepository theatreRepository;
    private final ShowRepository showRepository;
    private final BookingRepository bookingRepository;

    private TheatreResponse toMapper(Theatre theatre) {
        return new TheatreResponse(
                theatre.getId(), theatre.getTheatreName(),
                theatre.getLocation(), theatre.getCapacity(),
                theatre.getScreenType()
        );
    }

    private TheatreResponse mapAndSave(
            TheatreRequest request,
            Theatre theatre
    ) {
        theatre.setTheatreName(request.theatreName().trim());
        theatre.setLocation(request.location().trim());
        theatre.setCapacity(request.capacity());
        theatre.setScreenType(request.screenType());

        return toMapper(theatreRepository.save(theatre));
    }

    @Transactional(readOnly = true)
    public List<TheatreResponse> getAllTheatres() {
        return theatreRepository.findAll().stream()
                .map(this::toMapper).toList();
    }

    @Transactional(readOnly = true)
    public TheatreResponse getTheatreById(Long id) {
        Theatre theatre = theatreRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Theatre not found")
                );

        return toMapper(theatre);
    }

    @Transactional(readOnly = true)
    public List<TheatreResponse> getTheatresByLocation(String location) {
        return theatreRepository.findByLocationIgnoreCase(location)
                .stream().map(this::toMapper).toList();
    }

    @Transactional
    public TheatreResponse createTheatre(TheatreRequest request) {
        if (theatreRepository
                .existsByTheatreNameIgnoreCaseAndLocationIgnoreCase(
                        request.theatreName().trim(),
                        request.location().trim()
                )) {
            throw new IllegalStateException(
                    "Theatre already exists at this location"
            );
        }

        return mapAndSave(request, new Theatre());
    }

    @Transactional
    public TheatreResponse updateTheatre(Long id, TheatreRequest request) {
        Theatre theatre = theatreRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Theatre not found")
                );

        boolean duplicate =
                theatreRepository
                        .existsByTheatreNameIgnoreCaseAndLocationIgnoreCaseAndIdNot(
                                request.theatreName().trim(),
                                request.location().trim(),
                                id
                        );

        if (duplicate) {
            throw new IllegalStateException(
                    "Another theatre already exists at this location"
            );
        }

        if (request.capacity() < theatre.getCapacity()) {
            validateCapacityReduction(id, request.capacity());
        }

        return mapAndSave(request, theatre);
    }

    private void validateCapacityReduction(
            Long theatreId,
            Integer newCapacity
    ) {
        LocalDateTime pendingSince = LocalDateTime.now().minusMinutes(10);

        List<Show> shows = showRepository.findByTheatreId(theatreId);

        for (Show show : shows) {
            List<Booking> activeBookings =
                    bookingRepository.findActiveBookings(
                            show.getId(),
                            BookingStatus.CONFIRMED,
                            BookingStatus.PENDING,
                            pendingSince
                    );

            int occupiedSeats = activeBookings.stream()
                    .mapToInt(Booking::getNumberOfSeats)
                    .sum();

            if (occupiedSeats > newCapacity) {
                throw new IllegalStateException(
                        "Cannot reduce capacity below active bookings for show "
                                + show.getId()
                );
            }
        }
    }

    @Transactional
    public void deleteTheatre(Long id) {
        if (!theatreRepository.existsById(id)) {
            throw new EntityNotFoundException("Theatre not found");
        }

        if (showRepository.existsByTheatreId(id)) {
            throw new IllegalStateException(
                    "Cannot delete a theatre that has scheduled shows"
            );
        }

        theatreRepository.deleteById(id);
    }
}
