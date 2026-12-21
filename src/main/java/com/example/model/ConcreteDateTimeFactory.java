package com.example.model;

public class ConcreteDateTimeFactory implements DateTimeFactory {
 @Override
 public DateTimeRequest createRequest() {
     return new DateTimeRequest();
 }

 @Override
 public DateTimeResponse createResponse(String date, String time) {
     return new DateTimeResponse(date, time);
 }
}