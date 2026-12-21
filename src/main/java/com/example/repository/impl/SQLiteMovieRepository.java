package com.example.repository.impl;

import com.example.model.entity.Movie;
import com.example.repository.MovieJpaRepository;
import com.example.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@Primary
public class SQLiteMovieRepository implements MovieRepository {
    
    @Autowired
    private MovieJpaRepository movieJpaRepository;

    @Override
    public List<String> getAllMovies() {
        return movieJpaRepository.findAll()
                .stream()
                .map(Movie::getName)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<String> getMovieImage(String movieName) {
        return movieJpaRepository.findByName(movieName)
                .map(Movie::getImagePath);
    }

    @Override
    public void saveMovie(String movieName, String image) {
        Optional<Movie> existingMovie = movieJpaRepository.findByName(movieName);
        if (existingMovie.isPresent()) {
            Movie movie = existingMovie.get();
            movie.setImagePath(image);
            movieJpaRepository.save(movie);
        } else {
            Movie newMovie = new Movie(movieName, image);
            movieJpaRepository.save(newMovie);
        }
    }

    @Override
    public boolean exists(String movieName) {
        return movieJpaRepository.existsByName(movieName);
    }
}
