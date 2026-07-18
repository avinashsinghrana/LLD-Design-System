package com.system.design.moviebooking.controller;

import com.system.design.moviebooking.model.Show;
import com.system.design.moviebooking.model.ShowSeat;
import com.system.design.moviebooking.service.ShowService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shows")
public class ShowController {
    private final ShowService showService;

    public ShowController(ShowService showService) {
        this.showService = showService;
    }

    @PostMapping
    public ResponseEntity<Void> addShow(@RequestBody ShowRequest request) {
        showService.addShow(request.getShow(), request.getShowSeats());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/seats")
    public ResponseEntity<List<ShowSeat>> getShowSeats(@PathVariable String id) {
        return ResponseEntity.ok(showService.getShowSeats(id));
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<Show>> getShowsForMovie(@PathVariable String movieId) {
        return ResponseEntity.ok(showService.getShowsForMovie(movieId));
    }

    // DTO for Add Show Request
    public static class ShowRequest {
        private Show show;
        private List<ShowSeat> showSeats;
        
        public Show getShow() { return show; }
        public void setShow(Show show) { this.show = show; }
        public List<ShowSeat> getShowSeats() { return showSeats; }
        public void setShowSeats(List<ShowSeat> showSeats) { this.showSeats = showSeats; }
    }
}
