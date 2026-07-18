package com.system.design.moviebooking.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(name = "cinemas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cinema {
    @Id
    private String id;
    private String name;
    private String location;

    @OneToMany(mappedBy = "cinema", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CinemaHall> cinemaHalls = new ArrayList<>();

    public Cinema(String id, String name, String location) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.cinemaHalls = new ArrayList<>();
    }

    public void addCinemaHall(CinemaHall hall) {
        hall.setCinema(this);
        this.cinemaHalls.add(hall);
    }
}
