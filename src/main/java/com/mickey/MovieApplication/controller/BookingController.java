package com.mickey.MovieApplication.controller;

import com.mickey.MovieApplication.dto.BookingRequest;
import com.mickey.MovieApplication.dto.BookingResponse;
import com.mickey.MovieApplication.entity.enums.BookingStatus;
import com.mickey.MovieApplication.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/booking")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @GetMapping
    public ResponseEntity<List<BookingResponse>> getBookings(@RequestParam(required = false) Long userId, @RequestParam(required = false) Long showId) {
        return ResponseEntity.ok(bookingService.getBookings(userId, showId));
    }

    @GetMapping("/{status}")
    public ResponseEntity<List<BookingResponse>> getBookingByStatus(@PathVariable BookingStatus status) {
        return ResponseEntity.ok(bookingService.getBookingsByStatus(status));
    }

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(@RequestBody BookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createBooking(request));
    }

    @PatchMapping("/{id}/confirm")
    public ResponseEntity<BookingResponse> confirmBooking(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.confirmBooking(id));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.cancelBooking(id));
    }

}
