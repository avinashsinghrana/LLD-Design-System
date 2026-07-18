package com.system.design.moviebooking.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(name = "bookings")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Booking {
    @Id
    private String id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "show_id")
    private Show show;
    
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "booking_seats",
        joinColumns = @JoinColumn(name = "booking_id"),
        inverseJoinColumns = @JoinColumn(name = "show_seat_id")
    )
    private List<ShowSeat> bookedSeats;
    
    @Enumerated(EnumType.STRING)
    private BookingStatus status;
    
    private double totalAmount;

    public void confirmBooking() {
        if (this.status != BookingStatus.CREATED) {
            throw new IllegalStateException("Booking must be in CREATED state to be confirmed.");
        }
        this.status = BookingStatus.CONFIRMED;
        for (ShowSeat seat : bookedSeats) {
            seat.book();
        }
    }

    public void expireBooking() {
        if (this.status != BookingStatus.CREATED) {
            throw new IllegalStateException("Only CREATED bookings can be expired.");
        }
        this.status = BookingStatus.EXPIRED;
    }
}
