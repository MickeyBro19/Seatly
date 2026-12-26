package com.mickey.MovieApplication.service;

import com.mickey.MovieApplication.dto.*;
import com.mickey.MovieApplication.entity.*;
import com.mickey.MovieApplication.entity.enums.BookingStatus;
import com.mickey.MovieApplication.repository.BookingRepository;
import com.mickey.MovieApplication.repository.ShowRepository;
import com.mickey.MovieApplication.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private static final long HOLD_MINUTES = 10;

    private final BookingRepository bookingRepository;
    private final ShowRepository showRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Authenticated user not found")
                );
    }

    private boolean isAdmin(User user) {
        return user.getRole().name().equals("ADMIN");
    }

    private BookingResponse toMapper(Booking booking) {
        Show show = booking.getShow();
        Movie movie = show.getMovie();
        Theatre theatre = show.getTheatre();

        MovieResponse movieResponse = new MovieResponse(
                movie.getId(), movie.getTitle(), movie.getDescription(),
                movie.getGenre(), movie.getLanguage(), movie.getDuration(),
                movie.getReleaseDate()
        );

        TheatreResponse theatreResponse = new TheatreResponse(
                theatre.getId(), theatre.getTheatreName(), theatre.getLocation(),
                theatre.getCapacity(), theatre.getScreenType()
        );

        ShowResponse showResponse = new ShowResponse(
                show.getId(), show.getShowtime(), show.getPrice(),
                movieResponse, theatreResponse
        );

        return new BookingResponse(
                booking.getId(), booking.getNumberOfSeats(),
                booking.getTotalPrice(), booking.getBookingTime(),
                List.copyOf(booking.getSeatNumbers()),
                booking.getBookingStatus(), booking.getUser().getId(),
                showResponse
        );
    }

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        User user = getCurrentUser();

        List<String> requestedSeats = request.seatNumbers().stream()
                .map(seat -> seat.trim().toUpperCase(Locale.ROOT))
                .toList();

        if (requestedSeats.stream().anyMatch(String::isBlank)) {
            throw new IllegalArgumentException("Seat numbers cannot be blank");
        }

        if (new HashSet<>(requestedSeats).size() != requestedSeats.size()) {
            throw new IllegalArgumentException("Duplicate seats selected");
        }

        Show show = showRepository.findByIdForUpdate(request.showId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Show not found")
                );

        LocalDateTime now = LocalDateTime.now();

        if (show.getShowtime().isBefore(now)) {
            throw new IllegalArgumentException(
                    "Cannot book tickets for a past show"
            );
        }

        List<Booking> activeBookings = bookingRepository.findActiveBookings(
                show.getId(),
                BookingStatus.CONFIRMED,
                BookingStatus.PENDING,
                now.minusMinutes(HOLD_MINUTES)
        );

        int bookedCount = activeBookings.stream()
                .mapToInt(Booking::getNumberOfSeats)
                .sum();

        if (bookedCount + requestedSeats.size()
                > show.getTheatre().getCapacity()) {
            throw new IllegalStateException(
                    "Not enough seats available in the theatre"
            );
        }

        Set<String> occupiedSeats = activeBookings.stream()
                .flatMap(booking -> booking.getSeatNumbers().stream())
                .map(seat -> seat.toUpperCase(Locale.ROOT))
                .collect(Collectors.toSet());

        List<String> conflictingSeats = requestedSeats.stream()
                .filter(occupiedSeats::contains)
                .toList();

        if (!conflictingSeats.isEmpty()) {
            throw new IllegalStateException(
                    "Seats already booked: " + conflictingSeats
            );
        }

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setShow(show);
        booking.setSeatNumbers(requestedSeats);
        booking.setNumberOfSeats(requestedSeats.size());
        booking.setTotalPrice(
                show.getPrice().multiply(
                        BigDecimal.valueOf(requestedSeats.size())
                )
        );
        booking.setBookingTime(now);
        booking.setBookingStatus(BookingStatus.PENDING);

        return toMapper(bookingRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getMyBookings() {
        User user = getCurrentUser();
        return bookingRepository.findByUserId(user.getId())
                .stream().map(this::toMapper).toList();
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getBookings(Long userId, Long showId) {
        User currentUser = getCurrentUser();

        if (!isAdmin(currentUser)) {
            throw new AccessDeniedException(
                    "Only administrators can view all bookings"
            );
        }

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

        return bookings.stream().map(this::toMapper).toList();
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsByStatus(BookingStatus status) {
        return bookingRepository.findByBookingStatus(status)
                .stream().map(this::toMapper).toList();
    }

    private BookingResponse processPaymentResult(
            Booking booking,
            boolean paymentSuccessful
    ) {
        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending bookings can be processed"
            );
        }

        if (paymentSuccessful) {
            booking.setBookingStatus(BookingStatus.CONFIRMED);
        } else {
            booking.setBookingStatus(BookingStatus.EXPIRED);
        }

        return toMapper(booking);
    }

    @Transactional
    public BookingResponse confirmBooking(Long id) {
        Booking booking = bookingRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Booking not found")
                );

        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending bookings can be confirmed"
            );
        }

        LocalDateTime expirationTime =
                booking.getBookingTime().plusMinutes(HOLD_MINUTES);

        if (!LocalDateTime.now().isBefore(expirationTime)) {
            return processPaymentResult(booking, false);
        }

        return processPaymentResult(booking, true);
    }

    @Transactional
    public BookingResponse cancelBooking(Long id) {
        User currentUser = getCurrentUser();

        Booking booking;

        if (isAdmin(currentUser)) {
            booking = bookingRepository.findByIdForUpdate(id)
                    .orElseThrow(() ->
                            new EntityNotFoundException("Booking not found")
                    );
        } else {
            booking = bookingRepository.findByIdAndUserIdForUpdate(
                    id, currentUser.getId()
            ).orElseThrow(() ->
                    new AccessDeniedException(
                            "You cannot cancel this booking"
                    )
            );
        }

        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new IllegalArgumentException("Booking is already cancelled");
        }

        if (booking.getBookingStatus() == BookingStatus.EXPIRED) {
            throw new IllegalStateException(
                    "An expired booking cannot be cancelled"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        if (booking.getShow().getShowtime().isBefore(now)) {
            throw new IllegalArgumentException("Cannot cancel a past show");
        }

        LocalDateTime cancellationDeadline =
                booking.getShow().getShowtime().minusHours(2);

        if (!now.isBefore(cancellationDeadline)) {
            throw new IllegalArgumentException(
                    "Cannot cancel within 2 hours of showtime"
            );
        }

        booking.setBookingStatus(BookingStatus.CANCELLED);
        return toMapper(booking);
    }
}
