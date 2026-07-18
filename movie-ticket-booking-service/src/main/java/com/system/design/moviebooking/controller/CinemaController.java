package com.system.design.moviebooking.controller;

import com.system.design.moviebooking.model.Cinema;
import com.system.design.moviebooking.service.CinemaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cinemas")
public class CinemaController {
    private final CinemaService cinemaService;

    public CinemaController(CinemaService cinemaService) {
        this.cinemaService = cinemaService;
    }

    @PostMapping
    public ResponseEntity<Void> addCinema(@RequestBody Cinema cinema) {
        cinemaService.addCinema(cinema);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cinema> getCinema(@PathVariable String id) {
        return ResponseEntity.ok(cinemaService.getCinema(id));
    }
}
