package com.example.cinex;

import com.example.model.entity.Movie;
import com.example.repository.MovieJpaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private MovieJpaRepository movieJpaRepository;

    @Override
    public void run(String... args) throws Exception {
        // Initialize movies if database is empty
        if (movieJpaRepository.count() == 0) {
            System.out.println("Initializing database with default movies...");
            
            movieJpaRepository.save(new Movie("Deadpool & Wolverine", "/images/Deadpool_Wolverine 1.png"));
            movieJpaRepository.save(new Movie("Kung Fu Panda 4", "/images/Kung_Fu_Panda_4 1.png"));
            movieJpaRepository.save(new Movie("Ters Yüz 2", "/images/Ters_Yüz_2 1.png"));
            movieJpaRepository.save(new Movie("Maymunlar Cehennemi Yeni Krallık", "/images/Maymunlar_Cehennemi_Yeni_Krallık 1.png"));
            movieJpaRepository.save(new Movie("Joker İkili Delilik", "/images/Joker_İkili_Delilik_film_afişi 1.png"));
            movieJpaRepository.save(new Movie("Çılgın Hırsız 4", "/images/Çılgın_Hırsız_4_afiş 1.png"));
            
            System.out.println("Database initialized with " + movieJpaRepository.count() + " movies.");
        } else {
            System.out.println("Database already contains " + movieJpaRepository.count() + " movies.");
        }
    }
}
