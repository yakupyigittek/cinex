package com.example.repository.impl;

import com.example.repository.MovieRepository;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryMovieRepository implements MovieRepository {
    private final Map<String, String> movies = new ConcurrentHashMap<>();

    public InMemoryMovieRepository() {
        // Initialize with default movies
        movies.put("Deadpool & Wolverine", "/images/Deadpool_Wolverine 1.png");
        movies.put("Kung Fu Panda 4", "/images/Kung_Fu_Panda_4 1.png");
        movies.put("Ters Yüz 2", "/images/Ters_Yüz_2 1.png");
        movies.put("Maymunlar Cehennemi Yeni Krallık", "/images/Maymunlar_Cehennemi_Yeni_Krallık 1.png");
        movies.put("Joker İkili Delilik", "/images/Joker_İkili_Delilik_film_afişi 1.png");
        movies.put("Çılgın Hırsız 4", "/images/Çılgın_Hırsız_4_afiş 1.png");
    }

    @Override
    public List<String> getAllMovies() {
        return new ArrayList<>(movies.keySet());
    }

    @Override
    public Optional<String> getMovieImage(String movieName) {
        return Optional.ofNullable(movies.get(movieName));
    }

    @Override
    public void saveMovie(String movieName, String image) {
        movies.put(movieName, image);
    }

    @Override
    public boolean exists(String movieName) {
        return movies.containsKey(movieName);
    }
}
