package com.system.design.moviebooking.controller;

import com.system.design.moviebooking.model.Booking;
import com.system.design.moviebooking.model.Show;
import com.system.design.moviebooking.model.User;
import com.system.design.moviebooking.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<Booking> createBooking(@RequestBody BookingRequest request) {
        Booking booking = bookingService.createBooking(request.getUser(), request.getShow(), request.getSeatIds());
        return ResponseEntity.ok(booking);
    }

    @PostMapping("/{bookingId}/confirm")
    public ResponseEntity<Void> confirmBooking(@PathVariable String bookingId, @RequestParam String userId) {
        bookingService.confirmBooking(bookingId, userId);
        return ResponseEntity.ok().build();
    }

    public static class BookingRequest {
        private User user;
        private Show show;
        private List<String> seatIds;

        public User getUser() { return user; }
        public void setUser(User user) { this.user = user; }
        public Show getShow() { return show; }
        public void setShow(Show show) { this.show = show; }
        public List<String> getSeatIds() { return seatIds; }
        public void setSeatIds(List<String> seatIds) { this.seatIds = seatIds; }
    }
}
