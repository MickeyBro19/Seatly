package com.mickey.MovieApplication.controller;

import com.mickey.MovieApplication.dto.ShowRequest;
import com.mickey.MovieApplication.dto.ShowResponse;
import com.mickey.MovieApplication.service.ShowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shows")
@RequiredArgsConstructor
public class ShowController {

    private final ShowService showService;

    @GetMapping
    public ResponseEntity<List<ShowResponse>> getShows(
            @RequestParam(required = false) String movieName,
            @RequestParam(required = false) String theatreName) {
        return ResponseEntity.ok(showService.getShows(movieName, theatreName));
    }

    @PostMapping
    public ResponseEntity<ShowResponse> createShow(@RequestBody ShowRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                             .body(showService.createShow(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ShowResponse> updateShow(
            @PathVariable Long id,
            @RequestBody ShowRequest request) {
        return ResponseEntity.ok(showService.updateShow(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteShow(@PathVariable Long id) {
        showService.deleteShow(id);
        return ResponseEntity.noContent().build();
    }
}