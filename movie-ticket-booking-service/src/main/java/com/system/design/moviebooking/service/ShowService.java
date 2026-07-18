package com.system.design.moviebooking.service;

import com.system.design.moviebooking.exceptions.NotFoundException;
import com.system.design.moviebooking.model.Show;
import com.system.design.moviebooking.model.ShowSeat;
import com.system.design.moviebooking.repository.ShowRepository;
import com.system.design.moviebooking.repository.ShowSeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ShowService {
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;

    public ShowService(ShowRepository showRepository, ShowSeatRepository showSeatRepository) {
        this.showRepository = showRepository;
        this.showSeatRepository = showSeatRepository;
    }

    public void addShow(Show show, List<ShowSeat> showSeats) {
        showRepository.save(show);
        showSeatRepository.saveAll(showSeats);
    }

    public Show getShow(String showId) {
        return showRepository.findById(showId)
                .orElseThrow(() -> new NotFoundException("Show not found with id: " + showId));
    }

    public List<ShowSeat> getShowSeats(String showId) {
        return showSeatRepository.findByShowId(showId);
    }

    public List<Show> getShowsForMovie(String movieId) {
        return showRepository.findAllByMovieId(movieId);
    }
}
