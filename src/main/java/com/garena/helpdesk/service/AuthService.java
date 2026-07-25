package com.garena.helpdesk.service;

import com.garena.helpdesk.entity.User;

public interface AuthService {
    User register(String email, String rawPassword, String fullName);
    void verifyEmail(String token);
    User login(String email, String rawPassword);
    void forgotPassword(String email);
    String verifyOtp(String email, String otp);
    void resetPassword(String resetToken, String newPassword);
}
