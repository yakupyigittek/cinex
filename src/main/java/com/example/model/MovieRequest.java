package com.example.model;

public class MovieRequest {
    private String movie;
    private String image;
    private static volatile MovieRequest instance;
    private static final Object lock = new Object();

    private MovieRequest() {}

    // Thread-safe Singleton Pattern with Double-Checked Locking
    public static MovieRequest getInstance() {
        if (instance == null) {
            synchronized (lock) {
                if (instance == null) {
                    instance = new MovieRequest();
                }
            }
        }
        return instance;
    }

    private MovieRequest(String movie, String image) {
        this.movie = movie;
        this.image = image;
    }

    public static MovieRequest createMovieRequestInstance(String movie, String image) {
        if (instance == null) {
            synchronized (lock) {
                if (instance == null) {
                    instance = new MovieRequest(movie, image);
                } else {
                    instance.setMovie(movie);
                    instance.setImage(image);
                }
            }
        } else {
            synchronized (lock) {
                instance.setMovie(movie);
                instance.setImage(image);
            }
        }
        return instance;
    }

    public String getMovie() {
        return movie;
    }

    public void setMovie(String movie) {
        this.movie = movie;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    @Override
    public String toString() {
        return "MovieRequest{" +
               "movie='" + movie + '\'' +
               ", image='" + image + '\'' +
               '}';
    }
}