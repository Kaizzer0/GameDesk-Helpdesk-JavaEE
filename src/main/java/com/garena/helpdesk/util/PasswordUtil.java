package com.garena.helpdesk.util;

import org.mindrot.jbcrypt.BCrypt;

/** Bam va kiem tra mat khau bang BCrypt (them dependency jbcrypt trong pom.xml). */
public final class PasswordUtil {

    private PasswordUtil() {}

    public static String hash(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(10));
    }

    public static boolean matches(String rawPassword, String hashedPassword) {
        return BCrypt.checkpw(rawPassword, hashedPassword);
    }
}
