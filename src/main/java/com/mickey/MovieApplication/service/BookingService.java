package com.mickey.MovieApplication.service;

import com.mickey.MovieApplication.dto.*;
import com.mickey.MovieApplication.entity.*;
import com.mickey.MovieApplication.entity.enums.BookingStatus;
import com.mickey.MovieApplication.repository.BookingRepository;
import com.mickey.MovieApplication.repository.ShowRepository;
import com.mickey.MovieApplication.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ShowRepository showRepository;
    private final UserRepository userRepository;

    private BookingResponse toMapper(Booking booking) {
        Show show = booking.getShow();
        Movie movie = show.getMovie();
        Theatre theatre = show.getTheatre();

        MovieResponse movieResponse = new MovieResponse(movie.getId(), movie.getTitle(), movie.getDescription(), movie.getGenre(), movie.getLanguage(), movie.getDuration(), movie.getReleaseDate());
        TheatreResponse theatreResponse = new TheatreResponse(theatre.getId(), theatre.getTheatreName(), theatre.getLocation(), theatre.getCapacity(), theatre.getScreenType());
        ShowResponse showResponse = new ShowResponse(show.getId(), show.getShowtime(), show.getPrice(), movieResponse, theatreResponse);
        return new BookingResponse(booking.getId(), booking.getNumberOfSeats(), booking.getTotalPrice(), booking.getBookingTime(), booking.getSeatNumbers().stream().toList(), booking.getBookingStatus(), booking.getUser().getId(), showResponse);
    }

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        if (request.seatNumbers() == null || request.seatNumbers().isEmpty()) {
            throw new RuntimeException("Please select at least one seat");
        }
        List<String> requestedSeats = request.seatNumbers().stream().map(s -> s.trim().toUpperCase()).toList();

        if (new HashSet<>(requestedSeats).size() != requestedSeats.size()) {
            throw new RuntimeException("Duplicate seats selected");
        }
        Show show = showRepository.findById(request.showId()).orElseThrow(() -> new RuntimeException("Show not found"));
        User user = userRepository.findById(request.userId()).orElseThrow(() -> new RuntimeException("User not found"));

        if (show.getShowtime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Cannot book tickets for a past show");
        }
        // Block seats that are either CONFIRMED or PENDING payment
        List<Booking> activeBookings = bookingRepository.findByShowId(show.getId()).stream().filter(b -> b.getBookingStatus() != BookingStatus.CANCELLED).toList();
        int bookedCount = activeBookings.stream().mapToInt(Booking :: getNumberOfSeats).sum();
        if (bookedCount + requestedSeats.size() >= show.getTheatre().getCapacity()) {
            throw new RuntimeException("Not enough seats available in the theatre");
        }
        Set<String> occupiedSeats = activeBookings.stream().flatMap(b -> b.getSeatNumbers().stream()).map(String :: toUpperCase).collect(Collectors.toSet());
        List<String> conflictingSeats = requestedSeats.stream().filter(occupiedSeats :: contains).toList();
        if (! conflictingSeats.isEmpty()) {
            throw new RuntimeException("Seats already booked: " + conflictingSeats);
        }
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setShow(show);
        booking.setSeatNumbers(requestedSeats);
        booking.setNumberOfSeats(requestedSeats.size());
        booking.setTotalPrice(show.getPrice() * requestedSeats.size());
        booking.setBookingTime(LocalDateTime.now());
        booking.setBookingStatus(BookingStatus.PENDING);
        return toMapper(bookingRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getBookings(Long userId, Long showId) {
        List<Booking> bookings;
        if (userId != null && showId != null) {
            bookings = bookingRepository.findByUserIdAndShowId(userId, showId);
        } else if (userId != null) {
            bookings = bookingRepository.findByUserId(userId);
        } else if (showId != null) {
            bookings = bookingRepository.findByShowId(showId);
        } else {
            bookings = bookingRepository.findAll();
        }
        return bookings.stream().map(this :: toMapper).toList();
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsByStatus(BookingStatus status) {
        return bookingRepository.findByBookingStatus(status).stream().map(this :: toMapper).toList();
    }

    @Transactional
    public BookingResponse confirmBooking(Long id) {
        Booking booking = bookingRepository.findById(id).orElseThrow(() -> new RuntimeException("Booking not found"));
        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new RuntimeException("Cannot confirm a cancelled booking");
        }
        if (booking.getBookingStatus() == BookingStatus.CONFIRMED) {
            throw new RuntimeException("Booking is already confirmed");
        }
        booking.setBookingStatus(BookingStatus.CONFIRMED);
        return toMapper(bookingRepository.save(booking));
    }

    @Transactional
    public BookingResponse cancelBooking(Long id) {
        Booking booking = bookingRepository.findById(id).orElseThrow(() -> new RuntimeException("Booking not found"));
        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new RuntimeException("Booking is already cancelled");
        }
        if (booking.getShow().getShowtime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Cannot cancel a past show");
        }
        LocalDateTime cancellationDeadline = booking.getShow().getShowtime().minusHours(2);
        if (LocalDateTime.now().isAfter(cancellationDeadline)) {
            throw new RuntimeException("Cannot cancel within 2 hours of showtime or after the show has started");
        }
        booking.setBookingStatus(BookingStatus.CANCELLED);
        return toMapper(bookingRepository.save(booking));
    }
}