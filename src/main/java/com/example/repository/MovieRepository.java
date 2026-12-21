package com.example.repository;

import java.util.List;
import java.util.Optional;

public interface MovieRepository {
    List<String> getAllMovies();
    Optional<String> getMovieImage(String movieName);
    void saveMovie(String movieName, String image);
    boolean exists(String movieName);
}
