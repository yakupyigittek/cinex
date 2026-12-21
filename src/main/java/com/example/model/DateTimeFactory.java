package com.example.model;

public interface DateTimeFactory {
    DateTimeRequest createRequest();
    DateTimeResponse createResponse(String date, String time);
}