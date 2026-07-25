package com.garena.helpdesk.service;

public interface EmailService {
    void sendVerificationEmail(String toEmail, String fullName, String token);
    void sendOtpEmail(String toEmail, String fullName, String otp);
}
