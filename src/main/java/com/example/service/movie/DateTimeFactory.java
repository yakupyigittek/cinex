package com.example.service.movie;

public interface DateTimeFactory {
    com.example.model.DateTimeRequest createRequest();
    com.example.model.DateTimeResponse createResponse(String date, String time);
}
