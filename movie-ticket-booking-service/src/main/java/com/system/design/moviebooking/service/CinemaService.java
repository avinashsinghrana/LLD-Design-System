package com.system.design.moviebooking.service;

import com.system.design.moviebooking.exceptions.NotFoundException;
import com.system.design.moviebooking.model.Cinema;
import com.system.design.moviebooking.repository.CinemaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CinemaService {
    private final CinemaRepository cinemaRepository;

    public CinemaService(CinemaRepository cinemaRepository) {
        this.cinemaRepository = cinemaRepository;
    }

    public void addCinema(Cinema cinema) {
        cinemaRepository.save(cinema);
    }

    public Cinema getCinema(String cinemaId) {
        return cinemaRepository.findById(cinemaId)
                .orElseThrow(() -> new NotFoundException("Cinema not found with id: " + cinemaId));
    }
}
