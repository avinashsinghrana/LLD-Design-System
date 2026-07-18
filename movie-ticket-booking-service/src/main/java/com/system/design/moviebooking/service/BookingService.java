package com.system.design.moviebooking.service;

import com.system.design.moviebooking.exceptions.NotFoundException;
import com.system.design.moviebooking.exceptions.SeatNotAvailableException;
import com.system.design.moviebooking.model.Booking;
import com.system.design.moviebooking.model.BookingStatus;
import com.system.design.moviebooking.model.Show;
import com.system.design.moviebooking.model.ShowSeat;
import com.system.design.moviebooking.model.ShowSeatStatus;
import com.system.design.moviebooking.model.User;
import com.system.design.moviebooking.repository.BookingRepository;
import com.system.design.moviebooking.repository.ShowSeatRepository;
import com.system.design.moviebooking.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookingService {
    private final BookingRepository bookingRepository;
    private final ShowSeatRepository showSeatRepository;
    private final UserRepository userRepository;

    public BookingService(BookingRepository bookingRepository, ShowSeatRepository showSeatRepository, UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.showSeatRepository = showSeatRepository;
        this.userRepository = userRepository;
    }

    public Booking createBooking(User user, Show show, List<String> seatIds) {
        Optional<User> byId = userRepository.findById(user.getId());
        if (byId.isPresent()) {
            user = byId.get();
        } else {
            user.setId(UUID.randomUUID().toString());
            userRepository.save(user);
        }
        // Use Pessimistic Lock to ensure no other thread can book these seats concurrently
        List<ShowSeat> seats = showSeatRepository.findByIdsWithLock(seatIds);
        
        if (seats.size() != seatIds.size()) {
            throw new NotFoundException("One or more seats not found.");
        }

        for (ShowSeat seat : seats) {
            if (seat.getStatus() != ShowSeatStatus.AVAILABLE) {
                throw new SeatNotAvailableException("Seat " + seat.getId() + " is already reserved or booked.");
            }
            seat.lock(); // Set to RESERVED
        }
        
        showSeatRepository.saveAll(seats); // Update status in DB
        
        double totalAmount = seats.stream().mapToDouble(ShowSeat::getPrice).sum();
        
        Booking booking = new Booking();
        booking.setId(UUID.randomUUID().toString());
        booking.setUser(user);
        booking.setShow(show);
        booking.setBookedSeats(seats);
        booking.setStatus(BookingStatus.CREATED);
        booking.setTotalAmount(totalAmount);
        
        return bookingRepository.save(booking);
    }

    public void confirmBooking(String bookingId, String userId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));
        
        if (!booking.getUser().getId().equals(userId)) {
            throw new IllegalStateException("Booking doesn't belong to the user.");
        }
        
        // Double check seat status just in case
        for(ShowSeat seat: booking.getBookedSeats()) {
           if(seat.getStatus() != ShowSeatStatus.RESERVED) {
               throw new IllegalStateException("Seat is not in a reserved state.");
           }
        }
        
        booking.confirmBooking();
        bookingRepository.save(booking);
        showSeatRepository.saveAll(booking.getBookedSeats()); // Ensure seats are saved as BOOKED
    }
}
