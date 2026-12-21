package com.example.service.movie;

public class ConcreteDateTimeFactory implements DateTimeFactory {
 @Override
 public com.example.model.DateTimeRequest createRequest() {
     return new com.example.model.DateTimeRequest();
 }

 @Override
 public com.example.model.DateTimeResponse createResponse(String date, String time) {
     return new com.example.model.DateTimeResponse(date, time);
 }
}
