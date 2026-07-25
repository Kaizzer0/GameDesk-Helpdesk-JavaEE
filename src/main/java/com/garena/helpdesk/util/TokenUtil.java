package com.garena.helpdesk.util;

import java.security.SecureRandom;
import java.util.UUID;

public final class TokenUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    private TokenUtil() {}

    public static String randomToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /** Sinh OTP 6 chu so cho UC-05 Khoi phuc tai khoan. */
    public static String randomOtp() {
        int otp = 100000 + RANDOM.nextInt(900000);
        return String.valueOf(otp);
    }
}
