package com.garena.helpdesk.service;

public interface RatingService {
    void submitRating(Long ticketId, Long userId, int score, String comment);
    double getStaffAverage(Long staffId);
}
