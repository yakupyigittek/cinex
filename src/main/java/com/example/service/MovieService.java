package com.example.service;

import com.example.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MovieService {
    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public List<String> getAllMovies() {
        return movieRepository.getAllMovies();
    }

    public Optional<String> getMovieImage(String movieName) {
        return movieRepository.getMovieImage(movieName);
    }

    public void saveMovie(String movieName, String image) {
        movieRepository.saveMovie(movieName, image);
    }

    public boolean movieExists(String movieName) {
        return movieRepository.exists(movieName);
    }
}
